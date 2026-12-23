<template>
  <div class="house-bindings-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>房屋绑定审核</h2>
            <p>建立居民、家庭与房屋的可信关联，为缴费、报修和亲情账号提供基础。</p>
          </div>
          <el-button :loading="loading" @click="loadApplications">刷新</el-button>
        </div>
      </template>

      <div class="toolbar">
        <el-select v-model="statusFilter" clearable placeholder="全部状态" style="width: 180px">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已驳回" value="REJECTED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
        <el-button :loading="loading" @click="loadApplications">刷新</el-button>
      </div>

      <el-table v-loading="loading" :data="applications" stripe>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="residentID" label="居民编号" width="100" />
        <el-table-column label="房屋" min-width="220">
          <template #default="{ row }">
            {{ row.buildingName }} / {{ row.unitName }} / {{ row.roomNumber }}
          </template>
        </el-table-column>
        <el-table-column label="身份" width="110">
          <template #default="{ row }">{{ roleLabels[row.householdRole] }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagTypes[row.status]">{{ statusLabels[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="190">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="reviewRemark" label="审核说明" min-width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button link type="success" @click="approve(row)">通过</el-button>
              <el-button link type="danger" @click="reject(row)">驳回</el-button>
            </template>
            <span v-else class="muted">已处理</span>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && applications.length === 0" description="暂无房屋绑定申请" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref, watch } from 'vue';
  import { ElMessage, ElMessageBox } from 'element-plus';
  import {
    listHouseBindings,
    reviewHouseBinding,
    type HouseBindingApplication,
    type HouseBindingStatus,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const applications = ref<HouseBindingApplication[]>([]);
  const statusFilter = ref<HouseBindingStatus>();
  const loading = ref(false);

  const statusLabels: Record<HouseBindingStatus, string> = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    CANCELLED: '已取消',
  };
  const statusTagTypes: Record<HouseBindingStatus, 'warning' | 'success' | 'danger' | 'info'> = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info',
  };
  const roleLabels = {
    OWNER: '业主',
    FAMILY_MEMBER: '家庭成员',
    TENANT: '租户',
  };

  async function loadApplications() {
    loading.value = true;
    try {
      applications.value = await listHouseBindings(
        statusFilter.value ? { status: statusFilter.value } : undefined,
      );
    } catch (error) {
      console.error(error);
      ElMessage.error('房屋绑定申请加载失败，请确认后端服务和数据库表已就绪');
    } finally {
      loading.value = false;
    }
  }

  async function approve(application: HouseBindingApplication) {
    const reviewerID = userStore.adminID || userStore.userID;
    if (!reviewerID) {
      ElMessage.warning('无法获取当前登录操作人，请重新登录后再审核');
      return;
    }
    try {
      await ElMessageBox.confirm('确认该居民与房屋的关系已经核验？', '通过申请', {
        type: 'success',
      });
      await reviewHouseBinding(application.id, 'APPROVED', reviewerID, '材料核验通过');
      ElMessage.success('审核通过');
      await loadApplications();
    } catch (error) {
      if (error !== 'cancel' && error !== 'close') {
        console.error(error);
        ElMessage.error(getErrorMessage(error, '审核通过失败，请检查后端服务或数据库状态'));
      }
    }
  }

  async function reject(application: HouseBindingApplication) {
    const reviewerID = userStore.adminID || userStore.userID;
    if (!reviewerID) {
      ElMessage.warning('无法获取当前登录操作人，请重新登录后再审核');
      return;
    }
    try {
      const result = await ElMessageBox.prompt('请输入驳回原因', '驳回申请', {
        inputValidator: (value) => Boolean(value.trim()) || '驳回原因不能为空',
        type: 'warning',
      });
      await reviewHouseBinding(application.id, 'REJECTED', reviewerID, result.value.trim());
      ElMessage.success('申请已驳回');
      await loadApplications();
    } catch (error) {
      if (error !== 'cancel' && error !== 'close') {
        console.error(error);
        ElMessage.error(getErrorMessage(error, '申请驳回失败，请检查后端服务或数据库状态'));
      }
    }
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  function getErrorMessage(error: unknown, fallback: string) {
    if (error instanceof Error && error.message) {
      return error.message;
    }
    if (typeof error === 'object' && error !== null && 'message' in error) {
      return String((error as { message?: unknown }).message || fallback);
    }
    return fallback;
  }

  watch(statusFilter, loadApplications);
  onMounted(loadApplications);
</script>

<style scoped>
  .house-bindings-page {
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

  .toolbar {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
  }

  .muted {
    color: #98a2b3;
  }
</style>
