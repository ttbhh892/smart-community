<template>
  <div class="expandable-container">
    <!-- 展开按钮 -->
    <el-button v-if="!isExpanded" class="expand-btn" circle @click="toggleExpand" />

    <!-- 展开后的区域 -->
    <div v-if="isExpanded" class="expand-container">
      <!-- 消息列表，保持可滚动 -->
      <div ref="messageList" class="message-list">
        <div
          v-for="(msg, index) in messages"
          :key="index"
          class="message-bubble"
          :class="{ sent: msg.sent, received: !msg.sent }"
        >
          {{ msg.content }}
        </div>
      </div>

      <!-- 输入框和发送按钮并排 -->
      <div class="input-container">
        <!-- 输入框 -->
        <el-input
          v-model="message"
          placeholder="输入消息"
          class="message-input"
          :disabled="isSending"
          @focus="isFocused = true"
          @blur="isFocused = false"
        />

        <!-- 发送按钮 -->
        <el-button type="primary" :disabled="isSending || !message.trim()" @click="sendMessage"
          >发送</el-button
        >
      </div>

      <!-- 收起按钮 -->
      <el-button class="collapse-btn" circle @click="toggleExpand" />

      <!-- 视频检索确认按钮 -->
      <div v-if="showVideoConfirm" class="video-confirm-buttons">
        <el-button size="small" type="primary" @click="confirmVideoSearch">确认检索</el-button>
        <el-button size="small" @click="cancelVideoSearch">取消</el-button>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
  import { defineComponent, ref } from 'vue';
  import { useRouter } from 'vue-router';
  import { ElButton, ElInput, ElMessage } from 'element-plus';
  import axios from 'axios';

  // 意图识别服务的基础URL http://121.5.16.33:8005
  const INTENT_SERVICE_URL = 'http://121.5.16.33:8005';

  export default defineComponent({
    name: 'ExpandableInput',
    components: {
      ElButton,
      ElInput,
    },
    setup() {
      const router = useRouter();
      const isExpanded = ref(false); // 控制展开/收起状态
      const message = ref(''); // 输入框内容
      const isFocused = ref(false); // 判断输入框是否被聚焦
      const isSending = ref(false); // 控制是否正在发送消息
      const messages = ref<Array<{ content: string; sent: boolean }>>([]); // 消息列表
      const pendingVideoQuery = ref(''); // 待跳转的视频查询参数
      const showVideoConfirm = ref(false); // 是否显示视频检索确认按钮

      // 从localStorage加载聊天历史
      const loadMessages = () => {
        const saved = localStorage.getItem('chatMessages');
        if (saved) {
          try {
            messages.value = JSON.parse(saved);
          } catch (e) {
            console.error('加载聊天历史失败:', e);
          }
        }
      };

      // 保存聊天历史到localStorage
      const saveMessages = () => {
        localStorage.setItem('chatMessages', JSON.stringify(messages.value));
      };

      // 切换展开和收起状态
      const toggleExpand = () => {
        isExpanded.value = !isExpanded.value;
      };

      // 意图识别函数
      const recognizeIntent = async (msgText: string) => {
        try {
          const response = await axios.post(`${INTENT_SERVICE_URL}/api/intent/recognize`, {
            message: msgText,
          });
          if (response.data && response.data.code === 200) {
            return response.data.data;
          }
        } catch (error) {
          console.error('意图识别失败:', error);
        }
        return null;
      };

      // 根据意图执行相应操作
      const handleIntentAction = async (intentData: any) => {
        const { intent, action, params, response } = intentData;
        //console.log(intentData)
        // 显示给用户的回复
        messages.value.push({ content: response, sent: false });

        // 根据意图执行跳转
        if (intent === 'video_search' && action === 'navigate_to_video') {
          const query = params.query || '';
          // 保存待跳转的查询参数
          pendingVideoQuery.value = query;
          showVideoConfirm.value = true;
          // 显示提示消息
          messages.value.push({
            content: `是否跳转到视频检索页面，搜索"${query}"的视频？`,
            sent: false,
          });
        }

        // 保修列表意图 - 跳转到保修信息页面
        if (intent === 'repair_list' && action === 'navigate_to_repair_list') {
          ElMessage.success(`正在为您跳转到保修信息页面`);
          setTimeout(async () => {
            await router.push({
              path: '/repair/display',
            });
          }, 500);
        }

        // 保修创建意图 - 跳转到录入保修页面
        if (intent === 'repair_create' && action === 'navigate_to_repair_create') {
          ElMessage.success(`正在为您跳转到录入保修信息页面`);
          setTimeout(async () => {
            await router.push({
              path: '/repair/enter',
            });
          }, 500);
        }

        if (intent === 'decision' && action === 'navigate_to_decision') {
          ElMessage.success(`正在为您跳转到协同决策页面，给出最佳应对策略`);
          // 延迟一下，让用户看到消息
          setTimeout(async () => {
            // 跳转到视频页面并传递查询参数
            await router.push({
              path: '/decision',
            });
          }, 500);
        }

        if (intent === 'law' && action === 'navigate_to_law') {
          ElMessage.success(`正在为您跳转到大模型法律评测页面`);
          // 延迟一下，让用户看到消息
          setTimeout(async () => {
            // 跳转到视频页面并传递查询参数
            await router.push({
              path: '/llmlegal',
            });
          }, 500);
        }

        // 多源合成建模意图 - 跳转到colmap页面，使用预设1
        if (intent === 'colmap' && action === 'navigate_to_colmap') {
          const preset = params.preset || '1';
          ElMessage.success(`正在为您跳转到多源合成建模页面，使用预设${preset}进行建模`);
          setTimeout(async () => {
            await router.push({
              path: '/colmap',
              query: { preset: preset },
            });
          }, 500);
        }

        // 评分面板意图 - 跳转到评分面板页面（查看工作人员评分）
        if (intent === 'comment_list' && action === 'navigate_to_comment_list') {
          ElMessage.success(`正在为您跳转到评分面板页面`);
          setTimeout(async () => {
            await router.push({
              path: '/comment/display',
            });
          }, 500);
        }

        // 评分详情意图 - 跳转到评分详情页面（查看事件评分）
        if (intent === 'comment_detail' && action === 'navigate_to_comment_detail') {
          ElMessage.success(`正在为您跳转到评分详情页面`);
          setTimeout(async () => {
            await router.push({
              path: '/comment/enter',
            });
          }, 500);
        }

        // 高空抛物意图 - 跳转到高空抛物页面，打开前置摄像头
        if (intent === 'detect_new' && action === 'navigate_to_detect_new') {
          const cameraType = params.camera || 'front';
          // 将 'front' 转换为 'user'（前置摄像头），'back' 转换为 'environment'（后置摄像头）
          const cameraMap: Record<string, string> = {
            front: 'user',
            back: 'environment',
            user: 'user',
            environment: 'environment',
          };
          const cameraValue = cameraMap[cameraType] || 'user';
          ElMessage.success(
            `正在为您跳转到高空抛物页面，打开${cameraValue === 'user' ? '前置' : '后置'}摄像头`,
          );
          setTimeout(async () => {
            await router.push({
              path: '/detect_new',
              query: { camera: cameraValue },
            });
          }, 500);
        }
        // 后续可以添加更多意图处理...
      };

      const sendMessage = async () => {
        if (message.value.trim()) {
          isSending.value = true;
          const userMessage = message.value;
          messages.value.push({ content: userMessage, sent: true });
          message.value = ''; // 清空输入框

          // 先进行意图识别
          const intentData = await recognizeIntent(userMessage);

          if (intentData && intentData.intent !== 'chat') {
            // 如果识别到需要跳转的意图，先处理意图
            isSending.value = false;
            await handleIntentAction(intentData);
            saveMessages(); // 保存聊天历史
            return;
          }

          // 继续正常的聊天流程
          const params = {
            userMessageContent: userMessage,
            userImageContent: '',
          };
          const response = await fetch('http://121.5.16.33:8080/api/ai-assistant/get-message', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
            },
            body: JSON.stringify(params),
          });
          if (response.ok) {
            const data_ = await response.text();
            messages.value.push({ content: data_, sent: false });
            saveMessages(); // 保存聊天历史
            isSending.value = false;

            // 自动滚动到底部
            const messageList = document.querySelector('.message-list') as HTMLElement;
            messageList.scrollTop = messageList.scrollHeight;
          } else {
            console.error('Error:', response.statusText);
            isSending.value = false;
          }
        }
      };

      // 确认视频检索跳转
      const confirmVideoSearch = async () => {
        const query = pendingVideoQuery.value;
        showVideoConfirm.value = false;
        if (query) {
          ElMessage.success(`正在跳转到视频检索页面，搜索: ${query}`);
          setTimeout(async () => {
            await router.push({
              path: '/video-result',
              query: { q: query },
            });
          }, 500);
        }
      };

      // 取消视频检索跳转
      const cancelVideoSearch = () => {
        showVideoConfirm.value = false;
        pendingVideoQuery.value = '';
        messages.value.push({ content: '已取消视频检索', sent: false });
        saveMessages(); // 保存聊天历史
      };

      // 组件创建时加载聊天历史
      loadMessages();

      return {
        isExpanded,
        message,
        isFocused,
        isSending,
        messages,
        showVideoConfirm,
        toggleExpand,
        sendMessage,
        confirmVideoSearch,
        cancelVideoSearch,
      };
    },
  });
</script>

<style scoped>
  /* 父容器，确保展开组件的位置相对 container 元素 */
  .expandable-container {
    display: flex;
    position: absolute; /* 绝对定位 */
    bottom: 30px; /* 可以调整与容器底部的距离 */
    flex-direction: column; /* 纵向排列 */
    align-items: flex-start; /* 使展开按钮和对话框左侧对齐 */
    width: 250px; /* 固定宽度 */
  }

  /* 展开按钮样式 */
  .expand-btn {
    display: flex;
    z-index: 10;
    align-items: center;
    justify-content: center;
    width: 35px;
    height: 35px;
    margin-bottom: 10px; /* 设置间距 */
    transition: all 0.3s ease;
    border: none;
    background-color: #409eff;
    color: white;
  }

  /* 展开后的输入框区域 */
  .expand-container {
    display: flex;
    flex-direction: column; /* 纵向排列 */
    align-items: flex-start; /* 保证输入框、发送按钮等都左对齐 */
    width: 100%;
    max-width: 250px; /* 防止对话框超出容器宽度 */
    padding: 10px;
    transition: all 0.3s ease;
    border-radius: 10px;
    background-color: rgb(244 244 244 / 80%);
    box-shadow: 0 4px 8px rgb(0 0 0 / 20%);
  }

  /* 消息列表样式 */
  .message-list {
    display: flex;
    flex-direction: column;
    width: 100%;
    max-height: 200px; /* 控制消息列表的最大高度 */
    margin-bottom: 10px;
    padding: 5px;
    overflow-y: auto; /* 超出部分可滚动 */
    gap: 5px;
  }

  /* 消息气泡样式 */
  .message-bubble {
    max-width: 70%;
    padding: 10px;
    border-radius: 20px;
    word-wrap: break-word;
  }

  .sent {
    align-self: flex-start;
    margin-right: 10px;
    border-radius: 15px 15px 15px 0;
    background-color: #f0f0f0;
    color: #333;
  }

  .received {
    align-self: flex-end;
    margin-left: 10px;
    border-radius: 15px 15px 0;
    background-color: #409eff;
    color: white;
  }

  /* 输入框和发送按钮的容器 */
  .input-container {
    display: flex;
    align-items: center;
    width: 100%;
  }

  /* 输入框样式 */
  .message-input {
    width: 100%;
    height: 36px;
    margin-right: 10px;
    border-radius: 20px;
  }

  /* 发送按钮样式 */
  .send-btn {
    width: 80px;
    height: 36px;
  }

  /* 收起按钮样式 */
  .collapse-btn {
    position: absolute;
    top: -15px;
    right: -15px;
    border: none;
    background-color: #f56c6c;
    color: white;
  }

  /* 视频检索确认按钮样式 */
  .video-confirm-buttons {
    display: flex;
    width: 100%;
    margin-top: 10px;
    gap: 8px;
  }

  .video-confirm-buttons .el-button {
    flex: 1;
  }
</style>
