<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>随手拍工单闭环</h2>
            <p>物业受理、处理、居民确认和返工都走同一套状态机，并保留状态历史。</p>
          </div>
          <el-button :loading="loading" @click="loadIssues">刷新</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="issues" stripe>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="residentID" label="居民编号" width="100" />
        <el-table-column prop="repairIssueTitle" label="标题" min-width="160" />
        <el-table-column prop="repairAddress" label="位置" min-width="220" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTagTypes[normalizeStatus(row.repairIssueStatus)]">
              {{ statusLabels[normalizeStatus(row.repairIssueStatus)] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="190">
          <template #default="{ row }">{{ formatTime(row.repairIssueStart) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button
              v-for="action in nextActions(normalizeStatus(row.repairIssueStatus))"
              :key="action.status"
              link
              :type="action.type"
              @click="changeStatus(row.id, action.status, action.label)"
            >
              {{ action.label }}
            </el-button>
            <el-button link @click="showHistory(row.id)">历史</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && issues.length === 0" description="暂无报修工单" />
    </el-card>

    <el-drawer v-model="historyVisible" title="状态历史" size="520px">
      <el-timeline>
        <el-timeline-item
          v-for="log in history"
          :key="log.id"
          :timestamp="formatTime(log.createdAt)"
          placement="top"
        >
          <div>{{ log.fromStatus || '初始' }} → {{ log.toStatus }}</div>
          <div class="muted">操作人：{{ log.operatorID || '-' }}</div>
          <div v-if="log.remark" class="muted">备注：{{ log.remark }}</div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="history.length === 0" description="暂无状态历史" />
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { ElMessage, ElMessageBox } from 'element-plus';
  import {
    changeRepairIssueStatus,
    listRepairIssues,
    listRepairIssueStatusHistory,
    type RepairIssue,
    type RepairIssueStatus,
    type RepairIssueStatusLog,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const isAdmin = userStore.userType === 1;
  const issues = ref<RepairIssue[]>([]);
  const history = ref<RepairIssueStatusLog[]>([]);
  const loading = ref(false);
  const historyVisible = ref(false);

  const statusLabels: Record<RepairIssueStatus, string> = {
    Pending: '待受理',
    InProgress: '处理中',
    WaitingConfirm: '待确认',
    Resolved: '已完成',
    Reopened: '已返工',
    Failed: '处理失败',
    Rejected: '已拒绝',
  };

  const statusTagTypes: Record<
    RepairIssueStatus,
    'warning' | 'primary' | 'success' | 'danger' | 'info'
  > = {
    Pending: 'warning',
    InProgress: 'primary',
    WaitingConfirm: 'warning',
    Resolved: 'success',
    Reopened: 'info',
    Failed: 'danger',
    Rejected: 'danger',
  };

  const transitions: Record<
    RepairIssueStatus,
    Array<{
      label: string;
      status: RepairIssueStatus;
      type: 'primary' | 'success' | 'danger' | 'warning';
    }>
  > = {
    Pending: [
      { label: '受理', status: 'InProgress', type: 'primary' },
      { label: '拒绝', status: 'Rejected', type: 'danger' },
    ],
    InProgress: [
      { label: '待居民确认', status: 'WaitingConfirm', type: 'success' },
      { label: '处理失败', status: 'Failed', type: 'danger' },
    ],
    WaitingConfirm: [
      { label: '居民确认', status: 'Resolved', type: 'success' },
      { label: '申请返工', status: 'Reopened', type: 'warning' },
    ],
    Reopened: [{ label: '重新处理', status: 'InProgress', type: 'primary' }],
    Failed: [{ label: '重新处理', status: 'InProgress', type: 'primary' }],
    Rejected: [],
    Resolved: [],
  };

  async function loadIssues() {
    loading.value = true;
    try {
      const allIssues = await listRepairIssues();
      issues.value = isAdmin
        ? allIssues
        : allIssues.filter((issue) => issue.residentID === userStore.userID);
    } catch (error) {
      console.error(error);
      ElMessage.error('报修工单加载失败');
    } finally {
      loading.value = false;
    }
  }

  async function changeStatus(id: number, status: RepairIssueStatus, label: string) {
    const operatorID = isAdmin ? userStore.adminID : userStore.userID;
    if (!operatorID) {
      ElMessage.warning('无法获取当前登录操作人，请重新登录后再处理工单');
      return;
    }
    try {
      const result = await ElMessageBox.prompt(`请输入“${label}”备注`, '状态流转', {
        inputPlaceholder: '可填写处理说明、拒绝原因或返工原因',
      });
      await changeRepairIssueStatus(id, status, operatorID, result.value?.trim());
      ElMessage.success('状态已更新');
      await loadIssues();
    } catch (error) {
      if (error !== 'cancel' && error !== 'close') {
        console.error(error);
        ElMessage.error('状态更新失败，请检查状态是否允许流转');
      }
    }
  }

  async function showHistory(id: number) {
    historyVisible.value = true;
    try {
      history.value = await listRepairIssueStatusHistory(id);
    } catch (error) {
      console.error(error);
      history.value = [];
      ElMessage.error('状态历史加载失败');
    }
  }

  function normalizeStatus(value: string): RepairIssueStatus {
    const key = value.replace(/[_-]/g, '').toLowerCase();
    const map: Record<string, RepairIssueStatus> = {
      pending: 'Pending',
      inprogress: 'InProgress',
      waitingconfirm: 'WaitingConfirm',
      resolved: 'Resolved',
      reopened: 'Reopened',
      failed: 'Failed',
      rejected: 'Rejected',
    };
    return map[key] || 'Pending';
  }

  function nextActions(status: RepairIssueStatus) {
    const actions = transitions[status];
    if (isAdmin) {
      return actions.filter(
        (action) => action.status !== 'Resolved' && action.status !== 'Reopened',
      );
    }
    return actions.filter((action) => action.status === 'Resolved' || action.status === 'Reopened');
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  onMounted(loadIssues);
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

  .page-header p,
  .muted {
    margin: 0;
    color: #667085;
  }
</style>
