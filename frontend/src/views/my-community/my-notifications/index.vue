<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>我的消息</h2>
            <p>查看房屋审核、工单、互助、积分权益等业务通知。</p>
          </div>
          <el-button :loading="loading" @click="loadMessages">刷新</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="messages" stripe>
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
      <el-empty v-if="!loading && messages.length === 0" description="暂无消息" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { ElMessage } from 'element-plus';
  import {
    listNotifications,
    markNotificationRead,
    type NotificationMessage,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const messages = ref<NotificationMessage[]>([]);
  const loading = ref(false);

  async function loadMessages() {
    if (!userStore.userID) {
      ElMessage.warning('当前居民账号缺少 userID，请重新登录');
      return;
    }
    loading.value = true;
    try {
      messages.value = await listNotifications(userStore.userID);
    } catch (error) {
      console.error(error);
      ElMessage.error('消息加载失败');
    } finally {
      loading.value = false;
    }
  }

  async function readMessage(id: number) {
    if (!userStore.userID) return;
    await markNotificationRead(id, userStore.userID);
    ElMessage.success('已标记为已读');
    await loadMessages();
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  onMounted(loadMessages);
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
</style>
