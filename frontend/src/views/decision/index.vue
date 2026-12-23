<template>
  <div class="fire-monitoring-system">
    <div class="nav-header">
      <div class="nav-container">
        <div class="nav-brand">
          <div>
            <h1>多方协同决策系统</h1>
          </div>
        </div>
        <div class="system-status">
          <div class="status-indicator">
            <div class="status-dot" />
            系统正常
          </div>
          <div class="status-indicator">
            <div class="status-dot warning" />
            社区智能体大模型
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="content-grid">
        <div class="left-panel">
          <div class="alert-card">
            <div class="camera-alert">
              <span>⚠️ 检测到{{ alertMessage }}</span>
              <span>时间：{{ eventTime }}</span>
            </div>

            <div class="camera-feed">
              <img
                :src="imageSrc"
                alt="异常图片"
                style="
                  display: block;
                  width: 100%;
                  height: 100%;
                  border: 2px solid #fff;
                  border-radius: 12px;
                  box-shadow: 0 4px 12px rgb(0 0 0 / 15%);
                  object-fit: cover;
                "
              />
            </div>
            <div class="detection-info">
              <h3>AI识别结果</h3>
              <div class="detection-details">
                <div v-for="item in detectionItems" :key="item.label" class="detail-item">
                  <strong>{{ item.label }}：</strong> {{ item.value }}
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="right-panel">
          <!-- 思考中的占位内容 -->
          <div v-if="isLoading" class="thinking-placeholder">
            <div class="thinking-indicator">
              <div class="thinking-dot" />
              <div class="thinking-dot" />
              <div class="thinking-dot" />
            </div>
            <h3>AI正在思考决策方案...</h3>
            <p>正在分析异常事件并制定最佳应对策略</p>
            <div class="thinking-progress">
              <div class="thinking-bar" style="width: 100%; animation: shimmer 1.5s infinite" />
            </div>
          </div>

          <transition name="fade">
            <div v-if="!isLoading" class="decision-content">
              <div class="timeline-matrix matrix-section">
                <div class="timeline-header matrix-title">
                  <h3>决策方案时间线</h3>
                </div>
                <div class="matrix-dept-list" style="margin-bottom: 18px">
                  <div
                    v-for="dept in matrixDepartments"
                    :key="dept"
                    :class="[
                      'task-department-item',
                      { active: matrixActiveTimelineDepartment === dept },
                    ]"
                    @click="matrixActiveTimelineDepartment = dept"
                  >
                    <span class="matrix-dept-icon" :style="{ background: deptColorMap[dept] }">
                      {{ dept.charAt(0) }}
                    </span>
                    {{ dept }}
                  </div>
                </div>
                <table class="timeline-table matrix-table">
                  <thead>
                    <tr>
                      <th>时间</th>
                      <th>{{ matrixActiveTimelineDepartment || '请选择部门' }}</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr
                      v-for="row in matrixTimeline.filter(
                        (item) =>
                          matrixActiveTimelineDepartment && item[matrixActiveTimelineDepartment],
                      )"
                      :key="row.time"
                    >
                      <td
                        ><span class="matrix-time-chip">{{ row.time }}</span></td
                      >
                      <td
                        class="matrix-cell"
                        :style="{ background: deptColorMap[matrixActiveTimelineDepartment] }"
                      >
                        {{ row[matrixActiveTimelineDepartment] }}
                      </td>
                    </tr>
                    <tr v-if="!matrixActiveTimelineDepartment">
                      <td colspan="2" style="padding: 32px 0; color: #b0b0b0; text-align: center"
                        >请选择左侧部门查看该部门的时间线
                      </td>
                    </tr>
                    <tr
                      v-if="
                        matrixActiveTimelineDepartment &&
                        matrixTimeline.filter((item) => item[matrixActiveTimelineDepartment])
                          .length === 0
                      "
                    >
                      <td colspan="2" style="padding: 32px 0; color: #b0b0b0; text-align: center"
                        >暂无该部门行动
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
              <div class="phase-tabs-container matrix-section">
                <div class="phase-tabs matrix-tabs">
                  <button
                    v-for="(name, key) in matrixPhaseNames"
                    :key="key"
                    :class="['phase-tab', { active: matrixActivePhase === key }]"
                    @click="matrixActivePhase = key"
                  >
                    {{ name }}
                  </button>
                </div>
              </div>
              <div class="department-tasks-table matrix-section">
                <div class="task-table-header">
                  <h3>各部门阶段职责表</h3>
                  <div class="current-phase-indicator">
                    <span class="phase-dot" />
                    当前阶段：{{ matrixPhaseNames[matrixActivePhase] }}
                  </div>
                </div>
                <div class="task-table-body">
                  <div class="task-departments matrix-dept-list">
                    <div
                      v-for="dept in matrixDepartments"
                      :key="dept"
                      :class="['task-department-item', { active: matrixActiveDepartment === dept }]"
                      @click="matrixActiveDepartment = dept"
                    >
                      <span class="matrix-dept-icon" :style="{ background: deptColorMap[dept] }">
                        {{ dept.charAt(0) }}
                      </span>
                      {{ dept }}
                    </div>
                  </div>
                  <div class="task-content-display matrix-task-content">
                    <div v-if="matrixActiveDepartment">
                      <div class="task-content-header"
                        ><h4>{{ matrixActiveDepartment }}职责</h4></div
                      >
                      <ul>
                        <li
                          v-for="(task, idx) in matrixPhases[matrixActivePhase][
                            matrixActiveDepartment
                          ]"
                          :key="idx"
                          >{{ task }}
                        </li>
                      </ul>
                    </div>
                    <div v-else class="matrix-task-tip">请选择部门查看职责</div>
                  </div>
                </div>
              </div>
              <div class="priority-resource-grid matrix-section">
                <div class="priority-card matrix-card">
                  <div class="card-header"><h3>任务优先级</h3></div>
                  <ul class="priority-list">
                    <li v-for="item in priorityList" :key="item.level" class="priority-item">
                      <span :class="'priority-' + item.levelClass">{{ item.levelLabel }}</span>
                      {{ item.task }}
                    </li>
                  </ul>
                </div>
              </div>
            </div>
          </transition>
        </div>
      </div>
    </div>
    <!--    <div v-if="decisionData">-->
    <!--      <p><strong>事件类型：</strong>{{ decisionData.eventType }}</p>-->
    <!--      <p><strong>时间戳：</strong>{{ decisionData.eventTimestamp }}</p>-->
    <!--      <p><strong>事件分析：</strong>{{ decisionData.eventAnalysis }}</p>-->
    <!--      <p><strong>事件背景：</strong>{{ decisionData.eventBackground }}</p>-->
    <!--      <div v-if="decisionData.imageData">-->
    <!--        <p><strong>图片：</strong></p>-->
    <!--        <img-->
    <!--          :src="'data:image/jpeg;base64,' + decisionData.imageData"-->
    <!--          alt="异常图片"-->
    <!--          style="max-width: 100%; max-height: 500px"-->
    <!--        />-->
    <!--      </div>-->
    <!--    </div>-->
    <!--    <div v-else>-->
    <!--      <p>暂无数据</p>-->
    <!--    </div>-->
  </div>
</template>

<script setup>
  import { ref, onMounted, computed } from 'vue';
  import defaultImage from '@/assets/images/park.jpg';

  const imageSrc = computed(() => {
    // 如果有数据，拼接 base64；否则直接使用导入的变量
    if (decisionData.value?.imageData) {
      return `data:image/jpeg;base64,${decisionData.value.imageData}`;
    }
    return defaultImage;
  });
  //http://121.5.16.33:8080 http://localhost:8080
  const API_BASE = 'http://121.5.16.33:8080';

  // ==================== 响应式数据 ====================
  const decisionData = ref(null);
  const eventTime = ref(null);
  const alertMessage = ref(null);
  const isLoading = ref(true); // 加载状态，控制占位显示

  // 决策相关数据（初始为空，等待后端填充）
  const detectionItems = ref([]);
  const matrixDepartments = ref([]);
  const matrixPhaseNames = ref({});
  const matrixPhases = ref({});
  const matrixTimeline = ref([]);
  const priorityList = ref([]);

  // UI 状态
  const matrixActivePhase = ref(null);
  const matrixActiveDepartment = ref(null);
  const matrixActiveTimelineDepartment = ref(null);

  // 根据部门列表动态生成颜色映射（计算属性）
  const deptColorMap = computed(() => {
    const depts = [...matrixDepartments.value].sort();
    const map = {};
    const count = depts.length;
    depts.forEach((dept, index) => {
      const hue = (index / count) * 360;
      map[dept] = `hsl(${hue}, 60%, 55%)`;
    });
    return map;
  });

  // ==================== 加载决策数据 ====================
  async function fetchDecisionData(rawData) {
    isLoading.value = true; // 开始加载，显示占位
    try {
      const response = await fetch(`${API_BASE}/decision/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ decisionData: rawData }),
      });
      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.detail || '生成决策失败');
      }
      const data = await response.json();

      // 更新数据
      detectionItems.value = data.detectionItems || [];
      matrixDepartments.value = data.matrixDepartments || [];
      matrixPhaseNames.value = data.matrixPhaseNames || {};
      matrixPhases.value = data.matrixPhases || {};
      matrixTimeline.value = data.matrixTimeline || [];
      priorityList.value = data.priorityList || [];

      // 设置默认选中的部门与阶段
      const phaseKeys = Object.keys(matrixPhaseNames.value);
      matrixActivePhase.value = phaseKeys.length > 0 ? phaseKeys[0] : '阶段一';
      if (matrixDepartments.value.length) {
        matrixActiveDepartment.value = matrixDepartments.value[0];
        matrixActiveTimelineDepartment.value = matrixDepartments.value[0];
      }

      console.log('决策数据加载成功');
    } catch (error) {
      console.error(error);
      alert('决策生成失败，请稍后重试');
    } finally {
      isLoading.value = false; // 无论成功或失败，隐藏占位
    }
  }

  // ==================== 降级默认数据 ====================
  function setDefaultData() {
    detectionItems.value = [
      { label: '位置', value: '19-1 前厅' },
      { label: '时间', value: '2026-07-13 16:35:01' },
      { label: '事件', value: '非机动车乱停' },
      { label: '置信度', value: '0.90' },
    ];
    matrixDepartments.value = ['物业', '安保', '社区', '城管'];
    matrixPhaseNames.value = {
      阶段一: '发现上报（0-5分钟）',
      阶段二: '现场处置（5-30分钟）',
      阶段三: '后续跟进（30分钟后）',
    };
    matrixPhases.value = {
      阶段一: {
        物业: ['发现乱停、拍照取证', '上报物业值班室', '启动应急预案'],
        安保: ['协助现场查看', '维持周边秩序'],
        社区: ['接报登记', '协调物业处理'],
        城管: ['待命准备', '了解情况'],
      },
      阶段二: {
        物业: ['现场查看、寻找车主', '引导规范停车', '清理通道、张贴提示'],
        安保: ['疏导人流、指引绕行', '协助清理障碍'],
        社区: ['联系车主、沟通协调', '做好解释工作'],
        城管: ['现场执法支持', '依法处置违规'],
      },
      阶段三: {
        物业: ['完善停车设施', '加强日常巡查'],
        安保: ['恢复通行秩序', '持续关注该区域'],
        社区: ['入户宣传教育', '跟踪回访、反馈'],
        城管: ['定期复查', '提供执法指导'],
      },
    };
    matrixTimeline.value = [
      { time: '0-5分钟', 物业: '发现乱停、拍照上报', 安保: '现场查看', 社区: '接报登记', 城管: '' },
      { time: '5-10分钟', 物业: '寻找车主', 安保: '维持秩序', 社区: '联系车主', 城管: '' },
      {
        time: '10-20分钟',
        物业: '引导规范停车',
        安保: '疏导人流',
        社区: '沟通协调',
        城管: '现场支持',
      },
      {
        time: '20-30分钟',
        物业: '清理通道、张贴提示',
        安保: '协助清理',
        社区: '解释宣传',
        城管: '依法处置',
      },
      {
        time: '30分钟后',
        物业: '完善设施、加强巡查',
        安保: '秩序恢复',
        社区: '宣传教育、回访',
        城管: '定期复查',
      },
    ];
    priorityList.value = [
      { level: 'high', levelLabel: '紧急', levelClass: 'high', task: '清理通道，保障居民出入畅通' },
      { level: 'high', levelLabel: '紧急', levelClass: 'high', task: '引导规范停车，恢复公共秩序' },
      { level: 'medium', levelLabel: '中等', levelClass: 'medium', task: '联系车主，劝导规范停放' },
      { level: 'medium', levelLabel: '中等', levelClass: 'medium', task: '张贴提示，加强现场管理' },
      { level: 'low', levelLabel: '常规', levelClass: 'low', task: '入户宣传，提升居民意识' },
      { level: 'low', levelLabel: '常规', levelClass: 'low', task: '完善停车设施，源头治理' },
    ];
    const phaseKeys = Object.keys(matrixPhaseNames.value);
    matrixActivePhase.value = phaseKeys.length > 0 ? phaseKeys[0] : '阶段一';
    if (matrixDepartments.value.length) {
      matrixActiveDepartment.value = matrixDepartments.value[0];
      matrixActiveTimelineDepartment.value = matrixDepartments.value[0];
    }
  }

  onMounted(() => {
    const state = history.state;
    if (state && state.anomalyData) {
      decisionData.value = state.anomalyData;
      eventTime.value = state.anomalyData.eventTimestamp;
      alertMessage.value = state.anomalyData.eventType;
      // 调用后端获取决策数据
      fetchDecisionData(state.anomalyData);
    } else {
      console.warn('未接收到决策数据');
      setDefaultData();
      isLoading.value = false;
      eventTime.value = '2026-07-13 16:35:01';
      alertMessage.value = '非机动车乱停';
    }
  });
</script>

<style scoped>
  @keyframes blink {
    0% {
      opacity: 1;
    }

    50% {
      opacity: 0.7;
    }

    100% {
      opacity: 1;
    }
  }

  @keyframes thinking-pulse {
    0%,
    100% {
      transform: scale(0.8);
      opacity: 0.5;
    }

    50% {
      transform: scale(1.2);
      opacity: 1;
    }
  }

  @media (max-width: 1024px) {
    .content-grid {
      grid-template-columns: 1fr;
    }
  }

  @media (max-width: 768px) {
    .nav-container {
      flex-direction: column;
      height: auto;
      padding: 10px;
    }

    .detection-details {
      grid-template-columns: 1fr;
    }
  }

  @media (max-width: 900px) {
    .matrix-section {
      padding: 12px 4px 8px;
    }

    .matrix-table th,
    .matrix-table td {
      font-size: 13px;
    }

    .matrix-tabs .phase-tab {
      padding: 6px 10px;
      font-size: 13px;
    }

    .task-department-item {
      padding: 6px 8px;
      font-size: 13px;
    }

    .matrix-task-content {
      padding: 10px 8px;
    }

    .matrix-card {
      padding: 10px 8px;
    }
  }

  .fire-monitoring-system {
    min-height: 100vh;
    background-color: #f5f7fa;
  }

  .nav-header {
    z-index: 1000;
    top: 0;
    padding: 0;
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

  .nav-brand h1 {
    margin: 0;
    color: white;
    font-size: 20px;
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

  .main-content {
    max-width: 1400px;
    margin: 20px auto;
    padding: 0 20px;
  }

  .content-grid {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .left-panel {
    /* 让左侧面板占据更多空间 */
    flex: 2 1 0%;

    /* 或者设置一个较大的最小高度 */
    min-height: 600px;
  }

  .right-panel {
    /* 让右侧面板占据较小空间 */
    flex: 1 1 0%;
    min-height: 300px;
    margin-top: 20px;
  }

  .alert-card {
    padding: 10px;
    border-radius: 8px;
    background: white;
    box-shadow: 0 2px 12px rgb(0 0 0 / 10%);
  }

  .camera-alert {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;
    padding: 15px;
    animation: blink 2s infinite;
    border-radius: 8px;
    background: #d32f2f;
    color: white;
  }

  .camera-feed {
    position: relative;
    height: 700px;
    margin-bottom: 10px;
    overflow: hidden;
    border-radius: 8px;
  }

  .camera-feed img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .detection-info {
    padding: 15px;
    border-radius: 8px;
    background: #1a237e;
    color: white;
  }

  .detection-details {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    margin-top: 10px;
  }

  .detail-item {
    padding: 8px;
    border-radius: 4px;
    background: rgb(255 255 255 / 10%);
  }

  .priority-high {
    background: #ffebee;
    color: #c62828;
  }

  .priority-medium {
    background: #fff3e0;
    color: #ef6c00;
  }

  .priority-low {
    background: #e8f5e9;
    color: #2e7d32;
  }

  /* 思考中占位内容样式 */
  .thinking-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 300px;
    padding: 20px;
    border-radius: 8px;
    background: white;
    box-shadow: 0 2px 12px rgb(0 0 0 / 10%);
    text-align: center;
  }

  .thinking-indicator {
    display: flex;
    gap: 8px;
    margin-bottom: 20px;
  }

  .thinking-dot {
    width: 12px;
    height: 12px;
    animation: thinking-pulse 1.4s infinite ease-in-out;
    border-radius: 50%;
    background-color: #1976d2;
  }

  .thinking-dot:nth-child(2) {
    animation-delay: 0.2s;
  }

  .thinking-dot:nth-child(3) {
    animation-delay: 0.4s;
  }

  .thinking-placeholder h3 {
    margin: 0 0 10px;
    color: #1976d2;
  }

  .thinking-placeholder p {
    margin: 0 0 20px;
    color: #666;
  }

  .thinking-progress {
    width: 100%;
    height: 4px;
    margin-top: 20px;
    overflow: hidden;
    border-radius: 2px;
    background: #e0e0e0;
  }

  .thinking-bar {
    height: 100%;
    transition: width 0.3s ease;
    background: linear-gradient(90deg, #1976d2, #64b5f6);
  }

  /* 过渡效果 */
  .fade-enter-active,
  .fade-leave-active {
    transition:
      opacity 0.5s ease,
      transform 0.5s ease;
  }

  .fade-enter-from,
  .fade-leave-to {
    transform: translateY(20px);
    opacity: 0;
  }

  /* 决策内容容器 */
  .decision-content {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .matrix-section {
    margin-bottom: 28px;
    padding: 24px 20px 18px;
    border-radius: 14px;
    background: #fff;
    box-shadow: 0 2px 12px rgb(25 118 210 / 7%);
  }

  .matrix-title h3 {
    margin-bottom: 12px;
    color: #1976d2;
    font-size: 20px;
    font-weight: 700;
  }

  .matrix-table {
    width: 100%;
    overflow: hidden;
    border-spacing: 0;
    border-collapse: separate;
    border-radius: 10px;
    background: #f8fafd;
    box-shadow: 0 1px 6px rgb(25 118 210 / 4%);
  }

  .matrix-table th {
    padding: 10px 0;
    border-bottom: 2px solid #bbdefb;
    background: #e3f2fd;
    color: #1976d2;
    font-size: 15px;
    font-weight: 600;
  }

  .matrix-table td {
    padding: 12px 8px;
    border-bottom: 1px solid #e3f2fd;
    font-size: 14px;
  }

  .matrix-time-chip {
    display: inline-block;
    padding: 2px 12px;
    border-radius: 8px;
    background: #1976d2;
    color: #fff;
    font-size: 13px;
    font-weight: 500;
  }

  .matrix-cell {
    border-radius: 6px;
    box-shadow: 0 1px 4px rgb(25 118 210 / 7%);
    color: #fff;
    font-weight: 500;
  }

  .matrix-tabs {
    margin-bottom: 10px;
  }

  .matrix-tabs .phase-tab {
    margin-right: 8px;
    padding: 8px 24px;
    transition:
      background 0.2s,
      color 0.2s;
    border: none;
    border-radius: 8px 8px 0 0;
    background: #e3f2fd;
    color: #1976d2;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
  }

  .matrix-tabs .phase-tab.active {
    background: #1976d2;
    color: #fff;
  }

  .matrix-dept-list {
    display: flex;
    gap: 14px;
    margin-bottom: 10px;
  }

  .task-department-item {
    display: flex;
    align-items: center;
    padding: 8px 18px;
    transition:
      background 0.2s,
      color 0.2s;
    border-radius: 8px;
    background: #f5f7fa;
    box-shadow: 0 1px 4px rgb(25 118 210 / 4%);
    color: #1976d2;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    gap: 8px;
  }

  .task-department-item.active {
    background: #1976d2;
    color: #fff;
  }

  .matrix-dept-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 24px;
    height: 24px;
    border-radius: 50%;
    color: #fff;
    font-size: 15px;
    font-weight: 700;
  }

  .matrix-task-content {
    min-height: 60px;
    padding: 18px 20px;
    border-radius: 8px;
    background: #f8fafd;
    box-shadow: 0 1px 4px rgb(25 118 210 / 4%);
  }

  .matrix-task-tip {
    padding: 20px;
    color: #b0b0b0;
    font-size: 15px;
    text-align: center;
  }

  .matrix-card {
    padding: 18px 20px;
    border-radius: 12px;
    background: linear-gradient(135deg, #e3f2fd 0%, #fff 100%);
    box-shadow: 0 2px 8px rgb(25 118 210 / 7%);
  }

  .matrix-card .card-header h3 {
    color: #1976d2;
    font-size: 17px;
    font-weight: 700;
  }

  .priority-list .priority-item {
    display: flex;
    align-items: center;
    margin-bottom: 10px;
    padding: 10px 16px;
    border-radius: 8px;
    background: #fff;
    box-shadow: 0 1px 4px rgb(25 118 210 / 4%);
    font-size: 15px;
    font-weight: 600;
    gap: 12px;
  }
</style>
