<template>
  <div class="high-throw-detection">
    <!-- 顶部导航栏 -->
    <div class="nav-header">
      <div class="nav-container">
        <div class="nav-brand">
          <h1>高空抛物检测系统</h1>
        </div>
        <div class="system-status">
          <div class="status-indicator">
            <div class="status-dot" :class="{ warning: !isConnected }" />
            {{ isConnected ? '连接正常' : '连接断开' }}
          </div>
          <div class="status-indicator">
            <select v-model="selectedCamera" class="model-select" @change="handleCameraChange">
              <option value="">请选择摄像头</option>
              <option value="environment">后置摄像头</option>
              <option value="user">前置摄像头</option>
              <option value="network">网络摄像头</option>
            </select>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <!-- 网络摄像头配置面板 -->
      <div v-if="selectedCamera === 'network'" class="network-config-panel">
        <div class="config-container">
          <h3>网络摄像头配置</h3>
          <div class="config-row">
            <label for="cameraCode">摄像头编码:</label>
            <input
              id="cameraCode"
              v-model="cameraIndexCode"
              type="text"
              placeholder="请输入摄像头索引编码"
              class="config-input"
            />
            <button
              class="config-button"
              :disabled="!cameraIndexCode || isDetecting"
              @click="connectNetworkCamera"
            >
              {{ isDetecting ? '连接中' : '连接摄像头' }}
            </button>
          </div>
        </div>
      </div>

      <div class="content-grid">
        <!-- 左侧原始视频 -->
        <div class="left-panel">
          <h2>原始视频</h2>
          <div class="camera-feed">
            <video
              v-if="selectedCamera !== 'network'"
              ref="video"
              autoplay
              muted
              width="640"
              height="480"
            />
            <img
              v-else-if="originalFrameUrl"
              :src="originalFrameUrl"
              alt="原始视频流"
              class="network-frame"
            />
            <div v-else class="placeholder">{{
              selectedCamera === 'network' ? '等待网络摄像头连接...' : '等待摄像头初始化...'
            }}</div>
          </div>
        </div>

        <!-- 右侧标注视频 -->
        <div class="right-panel">
          <h2>检测结果</h2>
          <div class="camera-feed">
            <canvas v-if="selectedCamera !== 'network'" ref="canvas" width="640" height="480" />
            <img
              v-else-if="processedFrameUrl"
              :src="processedFrameUrl"
              alt="检测结果"
              class="network-frame"
            />
            <div v-else class="placeholder">等待检测结果...</div>
          </div>
          <button class="detect-button" @click="toggleDetection">
            {{ isDetecting ? '停止检测' : '开始检测' }}
          </button>
          <!-- 上传视频检测 -->
          <div class="upload-section">
            <h3>上传视频检测</h3>
            <input type="file" accept="video/*" @change="handleVideoUpload" />
            <button
              class="upload-button"
              :disabled="!selectedFile"
              @click="uploadVideoForDetection"
            >
              上传并检测
            </button>
          </div>

          <!-- 事件日志区域 -->
          <div class="event-log-container">
            <h3>事件日志</h3>
            <textarea
              v-model="eventLogText"
              class="event-log"
              readonly
              placeholder="检测到抛物事件时将显示在此处..."
            />
            <div class="log-controls">
              <button class="clear-button" @click="clearEventLogs">清空日志</button>
              <span class="log-count">{{ eventLogs.length }} 条记录</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { ref, onMounted, onBeforeUnmount, computed } from 'vue';
  import axios from 'axios';

  // 摄像头相关
  const selectedCamera = ref('');
  const video = ref(null);
  const canvas = ref(null);
  const ctx = ref(null);

  // 网络摄像头相关
  const cameraIndexCode = ref('1b6383a80d3140b3a290f4b317d61d87'); // 默认摄像头编码
  const originalFrameUrl = ref('');
  const processedFrameUrl = ref('');

  // 检测状态
  const isDetecting = ref(false);
  const isConnected = ref(false);
  const trackTrajectories = ref({});

  // WebSocket连接
  const socket = ref(null);
  const frameInterval = ref(null);
  const reconnectAttempts = ref(0);
  const MAX_RETRIES = 5;

  // 事件日志
  const eventLogs = ref([]);
  const eventLogText = computed(() => {
    return eventLogs.value.join('\n');
  });

  // 计算是否可以开始检测
  const canStartDetection = computed(() => {
    if (selectedCamera.value === 'network') {
      return cameraIndexCode.value && !isDetecting.value;
    } else {
      return selectedCamera.value && !isDetecting.value;
    }
  });

  // 格式化时间
  const formatTime = (date) => {
    const padZero = (num) => num.toString().padStart(2, '0');
    return (
      `${date.getFullYear()}-${padZero(date.getMonth() + 1)}-${padZero(date.getDate())} ` +
      `${padZero(date.getHours())}:${padZero(date.getMinutes())}:${padZero(date.getSeconds())}`
    );
  };

  // 清空事件日志
  const clearEventLogs = () => {
    eventLogs.value = [];
  }; // 需要确保已安装 axios

  const selectedFile = ref(null);

  // 处理文件选择
  const handleVideoUpload = (event) => {
    const file = event.target.files[0];
    if (file) {
      selectedFile.value = file;
    }
  };

  // 上传视频到后端进行检测
  const uploadVideoForDetection = async () => {
    if (!selectedFile.value) {
      alert('请先选择一个视频文件');
      return;
    }

    const formData = new FormData();
    formData.append('video', selectedFile.value);
    formData.append('method', 'yolo'); // 可选字段

    try {
      const response = await axios.post('http://121.5.16.33:2580/detect', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });

      const result = response.data.event;
      //console.log(result)
      if (result) {
        alert('⚠️ 检测到高空坠物事件！');
      } else {
        alert('✅ 视频未检测到坠物。');
      }
    } catch (error) {
      console.error('检测失败:', error);
      alert('视频检测失败，请检查后端连接或接口。');
    }
  };

  // 处理摄像头变更
  const handleCameraChange = async () => {
    stopDetection();
    if (selectedCamera.value !== 'network') {
      await initCamera();
    }
    // 清理网络摄像头相关状态
    originalFrameUrl.value = '';
    processedFrameUrl.value = '';
  };

  // 初始化本地摄像头
  const initCamera = async () => {
    try {
      const constraints = {
        video: {
          width: { ideal: 640 },
          height: { ideal: 480 },
          facingMode: selectedCamera.value || 'environment',
        },
      };

      const stream = await navigator.mediaDevices.getUserMedia(constraints);
      if (video.value) {
        video.value.srcObject = stream;
      }
    } catch (err) {
      console.error('摄像头初始化失败:', err);
      alert('摄像头初始化失败，请检查摄像头权限');
    }
  };

  // 连接网络摄像头
  const connectNetworkCamera = () => {
    if (!cameraIndexCode.value) {
      alert('请输入摄像头索引编码');
      return;
    }
    startDetection();
  };

  // 初始化WebSocket连接
  const initSocket = () => {
    if (socket.value && [WebSocket.OPEN, WebSocket.CONNECTING].includes(socket.value.readyState)) {
      return;
    }

    socket.value = new WebSocket('ws://121.5.16.33:2580');

    socket.value.onopen = () => {
      console.log('WebSocket连接已建立');
      isConnected.value = true;
      reconnectAttempts.value = 0;

      // 根据摄像头类型发送不同的初始化消息
      if (selectedCamera.value === 'network') {
        // 发送网络摄像头请求
        const message = {
          mode: 'web',
          camera_index_code: cameraIndexCode.value,
        };
        socket.value.send(JSON.stringify(message));
      }
    };

    socket.value.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data);

        if (data.type === 'web_stream') {
          // 网络摄像头模式
          handleWebStreamData(data);
        } else if (data.type === 'local_detection') {
          // 本地模式
          handleLocalDetectionData(data.detection_result);
        } else if (data.alerts) {
          // 兼容原格式
          handleLocalDetectionData(data);
        } else if (data.error) {
          console.error('服务器返回错误:', data.error);
          alert(`服务器错误: ${data.error}`);
        }
      } catch (e) {
        console.error('解析服务器返回数据失败:', e);
      }
    };

    socket.value.onerror = (err) => {
      console.error('WebSocket错误:', err);
      isConnected.value = false;
    };

    socket.value.onclose = (event) => {
      console.log('WebSocket连接关闭', event.code);
      isConnected.value = false;

      // 自动重连逻辑
      if (reconnectAttempts.value < MAX_RETRIES && isDetecting.value) {
        reconnectAttempts.value++;
        const delay = Math.min(3000, reconnectAttempts.value * 1000);
        console.log(`将在${delay}ms后尝试重连 (${reconnectAttempts.value}/${MAX_RETRIES})`);

        setTimeout(() => {
          if (isDetecting.value) {
            initSocket();
          }
        }, delay);
      }
    };
  };

  // 处理网络摄像头流数据
  const handleWebStreamData = (data) => {
    // 更新原始帧和处理后的帧
    originalFrameUrl.value = data.original_frame;
    processedFrameUrl.value = data.processed_frame;

    // 处理检测结果
    if (data.detection_result && data.detection_result.alerts) {
      checkForAlerts(data.detection_result.alerts);
    }
  };

  // 处理本地检测数据
  const handleLocalDetectionData = (detectionResult) => {
    if (detectionResult.alerts) {
      drawDetectionResults(detectionResult.alerts);
      checkForAlerts(detectionResult.alerts);
    }
  };

  // 检查警告事件
  const checkForAlerts = (alerts) => {
    alerts.forEach((item) => {
      if (item.alert) {
        const timestamp = new Date();
        const logEntry = `[${formatTime(timestamp)}] 检测到抛物事件：物体ID ${item.track_id} (坐标: ${item.cy})`;

        // 添加到日志数组
        eventLogs.value.push(logEntry);

        // 限制日志条数（保留最近50条）
        if (eventLogs.value.length > 50) {
          eventLogs.value.shift();
        }
      }
    });
  };

  // 绘制检测结果（本地摄像头模式）
  const drawDetectionResults = (alerts) => {
    if (!ctx.value || !video.value) return;

    // 绘制当前视频帧
    ctx.value.clearRect(0, 0, canvas.value.width, canvas.value.height);
    ctx.value.drawImage(video.value, 0, 0, canvas.value.width, canvas.value.height);

    alerts.forEach((item) => {
      const { track_id, bbox, cy, alert } = item;
      const [x1, y1, x2, y2] = bbox;

      // 绘制检测框
      ctx.value.strokeStyle = alert ? 'red' : 'lime';
      ctx.value.lineWidth = 2;
      ctx.value.strokeRect(x1, y1, x2 - x1, y2 - y1);

      // 绘制ID和警告标识
      ctx.value.fillStyle = alert ? 'red' : 'yellow';
      ctx.value.font = '16px Arial';
      const label = alert ? `ID: ${track_id} [警告]` : `ID: ${track_id}`;
      ctx.value.fillText(label, x1, y1 - 5);

      // 保存轨迹点
      if (!trackTrajectories.value[track_id]) {
        trackTrajectories.value[track_id] = [];
      }
      trackTrajectories.value[track_id].push({ x: (x1 + x2) / 2, y: cy });

      // 限制轨迹长度
      if (trackTrajectories.value[track_id].length > 30) {
        trackTrajectories.value[track_id].shift();
      }

      // 绘制轨迹线
      const traj = trackTrajectories.value[track_id];
      if (traj.length > 1) {
        ctx.value.beginPath();
        ctx.value.moveTo(traj[0].x, traj[0].y);
        for (let i = 1; i < traj.length; i++) {
          ctx.value.lineTo(traj[i].x, traj[i].y);
        }
        ctx.value.strokeStyle = alert ? 'red' : 'cyan';
        ctx.value.lineWidth = 1;
        ctx.value.stroke();
      }
    });
  };

  // 发送帧到服务器（本地模式）
  const sendFrame = () => {
    if (!socket.value || socket.value.readyState !== WebSocket.OPEN) return;
    if (selectedCamera.value === 'network') return; // 网络模式不需要发送帧

    // 获取当前帧的dataURL
    ctx.value.drawImage(video.value, 0, 0, canvas.value.width, canvas.value.height);
    const dataURL = canvas.value.toDataURL('image/jpeg');

    // 发送local模式消息
    const message = {
      mode: 'local',
      frame_data: dataURL,
    };

    socket.value.send(JSON.stringify(message));
  };

  // 切换检测状态
  const toggleDetection = () => {
    if (isDetecting.value) {
      stopDetection();
    } else {
      startDetection();
    }
  };

  // 开始检测
  const startDetection = () => {
    if (selectedCamera.value === 'network') {
      // 网络摄像头模式
      if (!cameraIndexCode.value) {
        alert('请输入摄像头索引编码');
        return;
      }
      startNetworkDetection();
    } else {
      // 本地摄像头模式
      if (!video.value || !canvas.value) {
        alert('请先选择本地摄像头');
        return;
      }
      startLocalDetection();
    }
  };

  // 开始网络摄像头检测
  const startNetworkDetection = () => {
    // 初始化WebSocket
    initSocket();
    isDetecting.value = true;

    // 清理之前的帧URL
    originalFrameUrl.value = '';
    processedFrameUrl.value = '';
  };

  // 开始本地摄像头检测
  const startLocalDetection = () => {
    // 初始化Canvas上下文
    ctx.value = canvas.value.getContext('2d');

    // 初始化WebSocket
    initSocket();

    // 设置帧发送间隔 (每100ms发送一帧)
    frameInterval.value = setInterval(sendFrame, 100);

    isDetecting.value = true;
  };

  // 停止检测
  const stopDetection = () => {
    if (frameInterval.value) {
      clearInterval(frameInterval.value);
      frameInterval.value = null;
    }

    if (socket.value) {
      socket.value.close();
      socket.value = null;
    }

    // 清除Canvas
    if (ctx.value) {
      ctx.value.clearRect(0, 0, canvas.value.width, canvas.value.height);
    }

    // 清理网络摄像头状态
    originalFrameUrl.value = '';
    processedFrameUrl.value = '';

    isDetecting.value = false;
    trackTrajectories.value = {};
    isConnected.value = false;
    reconnectAttempts.value = 0;
  };

  // 组件挂载时初始化
  onMounted(async () => {
    // 检查URL查询参数，如果有camera参数则自动选择摄像头并开始检测
    const urlParams = new URLSearchParams(window.location.search);
    const cameraParam = urlParams.get('camera');
    if (cameraParam) {
      selectedCamera.value = cameraParam;
      // 延迟一下确保页面渲染完成，然后初始化摄像头
      setTimeout(async () => {
        await initCamera();
        // 延迟一点再开始检测，确保摄像头已初始化完成
        setTimeout(() => {
          startDetection();
        }, 1000);
      }, 500);
    }
  });

  // 组件卸载前清理资源
  onBeforeUnmount(() => {
    stopDetection();

    // 关闭视频流
    if (video.value && video.value.srcObject) {
      const tracks = video.value.srcObject.getTracks();
      tracks.forEach((track) => track.stop());
    }
  });
</script>

<style scoped>
  /* 响应式布局 */
  @media (max-width: 1200px) {
    .content-grid {
      grid-template-columns: 1fr;
    }

    .nav-container {
      flex-direction: column;
      height: auto;
      padding: 10px 20px;
      gap: 10px;
    }
  }

  .high-throw-detection {
    min-height: 100vh;
    background-color: #f5f7fa;
  }

  .nav-header {
    position: sticky;
    z-index: 1000;
    top: 0;
    background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
    box-shadow: 0 2px 12px rgb(0 0 0 / 10%);
  }

  .nav-container {
    display: flex;
    align-items: center;
    justify-content: space-between;
    max-width: 1400px;
    height: 60px;
    margin: 0 auto;
    padding: 0 20px;
  }

  .system-status {
    display: flex;
    gap: 15px;
  }

  .status-indicator {
    display: flex;
    align-items: center;
    padding: 4px 8px;
    border-radius: 12px;
    background: rgb(255 255 255 / 10%);
    color: white;
    font-size: 12px;
    gap: 5px;
  }

  .status-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #4caf50;
  }

  .status-dot.warning {
    background: #ff9800;
  }

  .nav-brand h1 {
    margin: 0;
    color: white;
    font-size: 20px;
  }

  /* 网络摄像头配置面板 */
  .network-config-panel {
    max-width: 1400px;
    margin: 20px auto 0;
    padding: 0 20px;
  }

  .config-container {
    padding: 20px;
    border-radius: 8px;
    background: white;
    box-shadow: 0 2px 8px rgb(0 0 0 / 10%);
  }

  .config-container h3 {
    margin: 0 0 15px;
    color: #333;
    font-size: 18px;
  }

  .config-row {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .config-row label {
    min-width: 100px;
    color: #606266;
    font-size: 14px;
  }

  .config-input {
    flex: 1;
    padding: 8px 12px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    outline: none;
    font-size: 14px;
  }

  .config-input:focus {
    border-color: #409eff;
  }

  .config-button {
    padding: 8px 16px;
    transition: background-color 0.3s;
    border: none;
    border-radius: 4px;
    background: #409eff;
    color: white;
    font-size: 14px;
    cursor: pointer;
  }

  .config-button:hover:not(:disabled) {
    background: #66b1ff;
  }

  .config-button:disabled {
    background: #c0c4cc;
    cursor: not-allowed;
  }

  .main-content {
    max-width: 1400px;
    margin: 20px auto;
    padding: 0 20px;
  }

  .content-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
  }

  .left-panel,
  .right-panel {
    width: 100%;
  }

  .left-panel h2,
  .right-panel h2 {
    margin: 0 0 15px;
    color: #333;
    font-size: 18px;
  }

  .camera-feed {
    display: flex;
    position: relative;
    align-items: center;
    justify-content: center;
    height: 480px;
    margin-bottom: 20px;
    overflow: hidden;
    border-radius: 8px;
    background: #000;
  }

  .camera-feed video,
  .camera-feed canvas {
    width: 100%;
    height: 100%;
    object-fit: contain;
    background-color: #000;
  }

  .network-frame {
    width: 100%;
    height: 100%;
    object-fit: contain;
  }

  .placeholder {
    color: #999;
    font-size: 16px;
    text-align: center;
  }

  .detect-button {
    display: block;
    width: 50%;
    margin: 0 auto;
    padding: 12px;
    transition: background-color 0.3s;
    border: none;
    border-radius: 6px;
    background: #409eff;
    color: white;
    font-size: 16px;
    cursor: pointer;
  }

  .detect-button:hover:not(:disabled) {
    background: #66b1ff;
  }

  .detect-button:disabled {
    background: #c0c4cc;
    cursor: not-allowed;
  }

  .model-select {
    margin-left: 10px;
    padding: 5px 10px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    outline: none;
    background-color: #fff;
    color: #606266;
    font-size: 14px;
  }

  .model-select:hover {
    border-color: #c0c4cc;
  }

  .model-select:focus {
    border-color: #409eff;
  }

  /* 事件日志区域样式 */
  .event-log-container {
    margin-top: 20px;
    padding: 15px;
    border-radius: 8px;
    background-color: #1e1e1e;
  }

  .event-log-container h3 {
    margin: 0 0 10px;
    color: #fff;
    font-size: 16px;
  }

  .event-log {
    box-sizing: border-box;
    width: 100%;
    height: 150px;
    padding: 10px;
    overflow-y: auto;
    border: 1px solid #333;
    border-radius: 4px;
    background-color: #000;
    color: #4caf50;
    font-family: 'Courier New', monospace;
    font-size: 12px;
    white-space: pre;
    resize: none;
  }

  .log-controls {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 10px;
  }

  .clear-button {
    padding: 6px 12px;
    transition: background-color 0.3s;
    border: 1px solid #666;
    border-radius: 4px;
    background: #333;
    color: white;
    font-size: 12px;
    cursor: pointer;
  }

  .clear-button:hover {
    background: #555;
  }

  .log-count {
    color: #999;
    font-size: 12px;
  }

  .upload-section {
    margin-top: 20px;
    padding: 15px;
    border-radius: 8px;
    background-color: #fff;
    box-shadow: 0 2px 8px rgb(0 0 0 / 10%);
  }

  .upload-section h3 {
    margin: 0 0 10px;
    color: #333;
    font-size: 16px;
  }

  .upload-section input[type='file'] {
    display: block;
    margin-bottom: 10px;
  }

  .upload-button {
    padding: 8px 16px;
    transition: background-color 0.3s;
    border: none;
    border-radius: 4px;
    background: #409eff;
    color: white;
    font-size: 14px;
    cursor: pointer;
  }

  .upload-button:hover {
    background: #66b1ff;
  }

  .upload-button:disabled {
    background: #c0c4cc;
    cursor: not-allowed;
  }
</style>
