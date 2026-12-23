<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>消息中心与操作审计</h2>
            <p>集中查看业务通知和关键操作留痕，方便上线后排查与验收。</p>
          </div>
          <el-button :loading="loadingMessages || loadingLogs || loadingAgent" @click="loadAll">
            刷新
          </el-button>
        </div>
      </template>

      <div class="toolbar">
        <el-input-number v-model="currentUserID" :min="1" />
        <el-button type="primary" @click="loadMessages">查询消息</el-button>
        <el-button @click="loadLogs">查询审计</el-button>
      </div>

      <el-tabs>
        <el-tab-pane label="我的消息">
          <el-table v-loading="loadingMessages" :data="messages" stripe>
            <el-table-column prop="id" label="编号" width="80" />
            <el-table-column prop="title" label="标题" width="180" />
            <el-table-column prop="content" label="内容" min-width="260" />
            <el-table-column prop="messageType" label="类型" width="160" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.readFlag ? 'info' : 'warning'">
                  {{ row.readFlag ? '已读' : '未读' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="时间" width="190">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="110">
              <template #default="{ row }">
                <el-button v-if="!row.readFlag" link type="primary" @click="readMessage(row.id)">
                  标记已读
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="操作审计">
          <div class="audit-filter">
            <el-input
              v-model="auditFilter.bizType"
              clearable
              placeholder="业务类型，如 REPAIR_ISSUE"
            />
            <el-input-number v-model="auditFilter.bizID" :min="1" placeholder="业务编号" />
          </div>
          <el-table v-loading="loadingLogs" :data="logs" stripe>
            <el-table-column prop="id" label="编号" width="80" />
            <el-table-column prop="operatorID" label="操作人" width="100" />
            <el-table-column prop="actionType" label="动作" width="130" />
            <el-table-column prop="bizType" label="业务类型" width="160" />
            <el-table-column prop="bizID" label="业务编号" width="100" />
            <el-table-column label="状态变化" min-width="180">
              <template #default="{ row }">
                {{ row.beforeState || '-' }} → {{ row.afterState || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="说明" min-width="220" />
            <el-table-column label="时间" width="190">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="Agent 运行轨迹">
          <div class="agent-summary">
            <el-alert
              title="这里展示智能客服的意图识别、知识检索、工具调用、模型路由及安全拦截结果。"
              type="info"
              :closable="false"
              show-icon
            />
            <div class="agent-filter">
              <el-input-number v-model="agentUserID" :min="1" placeholder="按居民编号筛选" />
              <el-button type="primary" :loading="loadingAgent" @click="loadAgentExecutions">
                查询轨迹
              </el-button>
              <el-button @click="clearAgentFilter">查看全部</el-button>
            </div>
          </div>
          <el-table v-loading="loadingAgent" :data="agentExecutions" stripe>
            <el-table-column prop="id" label="执行编号" width="100" />
            <el-table-column prop="userID" label="居民" width="90" />
            <el-table-column prop="topicID" label="会话" width="90" />
            <el-table-column prop="intent" label="识别意图" min-width="150" />
            <el-table-column prop="tools" label="调用工具" min-width="190">
              <template #default="{ row }">{{ row.tools || '未调用' }}</template>
            </el-table-column>
            <el-table-column label="知识命中" width="100">
              <template #default="{ row }">{{ row.knowledgeHits }} 条</template>
            </el-table-column>
            <el-table-column prop="modelProvider" label="执行路径" min-width="170" />
            <el-table-column label="执行状态" width="110">
              <template #default="{ row }">
                <el-tag :type="row.success ? 'success' : 'danger'">
                  {{ row.success ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="安全策略" width="140">
              <template #default="{ row }">
                <el-tag v-if="row.confirmationRequired" type="warning">需要人工确认</el-tag>
                <el-tag v-else-if="row.fallbackUsed" type="info">已自动降级</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="耗时" width="100">
              <template #default="{ row }">{{ row.latencyMs }} ms</template>
            </el-table-column>
            <el-table-column prop="errorSummary" label="异常摘要" min-width="220">
              <template #default="{ row }">{{ row.errorSummary || '-' }}</template>
            </el-table-column>
            <el-table-column label="时间" width="190">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref } from 'vue';
  import { ElMessage } from 'element-plus';
  import {
    listAuditLogs,
    listAgentExecutions,
    listNotifications,
    markNotificationRead,
    type NotificationMessage,
    type OperationAuditLog,
    type AgentExecutionLog,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const currentUserID = ref(userStore.userID || userStore.adminID || 0);
  const messages = ref<NotificationMessage[]>([]);
  const logs = ref<OperationAuditLog[]>([]);
  const loadingMessages = ref(false);
  const loadingLogs = ref(false);
  const loadingAgent = ref(false);
  const agentUserID = ref<number>();
  const agentExecutions = ref<AgentExecutionLog[]>([]);
  const auditFilter = reactive<{ bizType?: string; bizID?: number }>({
    bizType: undefined,
    bizID: undefined,
  });

  async function loadMessages() {
    if (!currentUserID.value) {
      ElMessage.warning('请填写用户编号');
      return;
    }
    loadingMessages.value = true;
    try {
      messages.value = await listNotifications(currentUserID.value);
    } catch (error) {
      console.error(error);
      ElMessage.error('消息加载失败');
    } finally {
      loadingMessages.value = false;
    }
  }

  async function loadLogs() {
    loadingLogs.value = true;
    try {
      logs.value = await listAuditLogs({
        bizType: auditFilter.bizType || undefined,
        bizID: auditFilter.bizID,
      });
    } catch (error) {
      console.error(error);
      ElMessage.error('审计日志加载失败');
    } finally {
      loadingLogs.value = false;
    }
  }

  async function loadAll() {
    await Promise.all([loadMessages(), loadLogs(), loadAgentExecutions()]);
  }

  async function loadAgentExecutions() {
    loadingAgent.value = true;
    try {
      agentExecutions.value = await listAgentExecutions(agentUserID.value);
    } catch (error) {
      console.error(error);
      ElMessage.error('Agent 运行轨迹加载失败');
    } finally {
      loadingAgent.value = false;
    }
  }

  async function clearAgentFilter() {
    agentUserID.value = undefined;
    await loadAgentExecutions();
  }

  async function readMessage(id: number) {
    if (!currentUserID.value) return;
    await markNotificationRead(id, currentUserID.value);
    ElMessage.success('已标记为已读');
    await loadMessages();
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  onMounted(loadAll);
</script>

<style scoped>
  .resident-page {
    padding: 16px;
  }

  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24px;
  }

  .page-header h2 {
    margin: 0 0 8px;
  }

  .page-header p {
    margin: 0;
    color: #667085;
  }

  .toolbar,
  .audit-filter {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
  }

  .audit-filter .el-input {
    width: 260px;
  }

  .agent-summary {
    display: grid;
    gap: 16px;
    margin-bottom: 16px;
  }

  .agent-filter {
    display: flex;
    gap: 12px;
  }
</style>
