<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>隐私授权</h2>
            <p>记录用户对画像、通知、数据共享等隐私事项的授权与撤销。</p>
          </div>
          <el-button :loading="loading" @click="loadConsents">刷新</el-button>
        </div>
      </template>

      <div class="toolbar">
        <el-input-number v-model="currentUserID" :min="1" :disabled="!isAdmin" />
        <el-button type="primary" @click="loadConsents">查询</el-button>
      </div>

      <el-space v-if="!isAdmin" wrap class="consent-actions">
        <el-button @click="setConsent('PROFILE_ANALYSIS', true)">同意画像分析</el-button>
        <el-button @click="setConsent('PROFILE_ANALYSIS', false)">撤销画像分析</el-button>
        <el-button @click="setConsent('MESSAGE_PUSH', true)">同意消息推送</el-button>
        <el-button @click="setConsent('MESSAGE_PUSH', false)">撤销消息推送</el-button>
        <el-button @click="setConsent('FAMILY_DATA_SHARE', true)">同意家庭数据共享</el-button>
        <el-button @click="setConsent('FAMILY_DATA_SHARE', false)">撤销家庭数据共享</el-button>
      </el-space>

      <el-table v-loading="loading" :data="consents" stripe>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="userID" label="用户" width="100" />
        <el-table-column prop="consentType" label="授权类型" />
        <el-table-column prop="version" label="版本" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.granted ? 'success' : 'info'">{{
              row.granted ? '已同意' : '已撤销'
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="记录时间" width="190">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { ElMessage } from 'element-plus';
  import {
    listPrivacyConsents,
    updatePrivacyConsent,
    type PrivacyConsent,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const isAdmin = userStore.userType === 1;
  const currentUserID = ref(userStore.userID || 0);
  const consents = ref<PrivacyConsent[]>([]);
  const loading = ref(false);
  const currentVersion = '2026.08';

  async function loadConsents() {
    if (!isAdmin && userStore.userID) {
      currentUserID.value = userStore.userID;
    }
    if (!currentUserID.value) {
      ElMessage.warning('请填写用户编号');
      return;
    }
    loading.value = true;
    try {
      consents.value = await listPrivacyConsents(currentUserID.value);
    } catch (error) {
      console.error(error);
      ElMessage.error('隐私授权记录加载失败');
    } finally {
      loading.value = false;
    }
  }

  async function setConsent(type: string, granted: boolean) {
    if (isAdmin || !userStore.userID) {
      ElMessage.warning('隐私授权必须由居民本人操作');
      return;
    }
    currentUserID.value = userStore.userID;
    await updatePrivacyConsent(type, {
      userID: userStore.userID,
      version: currentVersion,
      granted,
    });
    ElMessage.success(granted ? '授权已同意' : '授权已撤销');
    await loadConsents();
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  onMounted(loadConsents);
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
  .consent-actions {
    margin-bottom: 16px;
  }

  .toolbar {
    display: flex;
    gap: 12px;
  }
</style>
