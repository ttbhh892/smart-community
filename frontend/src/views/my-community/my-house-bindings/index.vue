<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>我的房屋绑定</h2>
            <p>提交并查看自己的房屋绑定申请，审核通过后会自动形成家庭档案。</p>
          </div>
          <el-button type="primary" @click="openCreateDialog">提交绑定申请</el-button>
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
        <el-table-column label="房屋" min-width="220">
          <template #default="{ row }">
            {{ row.buildingName }} / {{ row.unitName }} / {{ row.roomNumber }}
          </template>
        </el-table-column>
        <el-table-column label="身份" width="120">
          <template #default="{ row }">{{ roleLabels[row.householdRole] }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagTypes[row.status]">{{ statusLabels[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewRemark" label="审核说明" min-width="180" />
        <el-table-column label="提交时间" width="190">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && applications.length === 0" description="暂无房屋绑定申请" />
    </el-card>

    <el-dialog v-model="createDialogVisible" title="提交房屋绑定申请" width="560px">
      <el-form label-width="100px">
        <el-form-item label="居民编号">
          <el-input-number v-model="createForm.residentID" :min="1" disabled />
        </el-form-item>
        <el-form-item label="标准房屋">
          <el-select
            v-model="createForm.houseID"
            clearable
            filterable
            placeholder="优先选择标准房屋"
            style="width: 100%"
            @change="syncHouseFields"
          >
            <el-option
              v-for="house in houses"
              :key="house.id"
              :label="`${house.buildingName} / ${house.unitName} / ${house.roomNumber}`"
              :value="house.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="区域编号">
          <el-input-number v-model="createForm.areaID" :min="1" />
        </el-form-item>
        <el-form-item label="楼栋" required>
          <el-input v-model="createForm.buildingName" />
        </el-form-item>
        <el-form-item label="单元" required>
          <el-input v-model="createForm.unitName" />
        </el-form-item>
        <el-form-item label="房号" required>
          <el-input v-model="createForm.roomNumber" />
        </el-form-item>
        <el-form-item label="家庭身份" required>
          <el-select v-model="createForm.householdRole" style="width: 100%">
            <el-option label="业主" value="OWNER" />
            <el-option label="家庭成员" value="FAMILY_MEMBER" />
            <el-option label="租户" value="TENANT" />
          </el-select>
        </el-form-item>
        <el-form-item label="证明材料">
          <el-input
            v-model="createForm.proofUrl"
            placeholder="房产证/租赁合同/亲属证明等材料 URL"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitApplication">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref, watch } from 'vue';
  import { ElMessage } from 'element-plus';
  import {
    listHouseBindings,
    listPropertyHouses,
    submitHouseBinding,
    type HouseBindingApplication,
    type HouseBindingApplicationRequest,
    type HouseBindingStatus,
    type PropertyHouse,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const applications = ref<HouseBindingApplication[]>([]);
  const houses = ref<PropertyHouse[]>([]);
  const statusFilter = ref<HouseBindingStatus>();
  const loading = ref(false);
  const submitting = ref(false);
  const createDialogVisible = ref(false);

  const createForm = reactive<HouseBindingApplicationRequest>({
    residentID: userStore.userID || 0,
    houseID: undefined,
    areaID: undefined,
    buildingName: '',
    unitName: '',
    roomNumber: '',
    householdRole: 'OWNER',
    proofUrl: '',
  });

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
    if (!userStore.userID) {
      ElMessage.warning('当前居民账号缺少 userID，请重新登录');
      return;
    }
    loading.value = true;
    try {
      applications.value = await listHouseBindings({
        residentID: userStore.userID,
        status: statusFilter.value,
      });
    } catch (error) {
      console.error(error);
      ElMessage.error('我的房屋绑定申请加载失败');
    } finally {
      loading.value = false;
    }
  }

  async function loadHouses() {
    try {
      houses.value = await listPropertyHouses(true);
    } catch (error) {
      console.error(error);
      ElMessage.warning('房屋主数据加载失败，可手动填写房屋信息');
    }
  }

  async function openCreateDialog() {
    if (!userStore.userID) {
      ElMessage.warning('当前居民账号缺少 userID，请重新登录');
      return;
    }
    createForm.residentID = userStore.userID;
    createDialogVisible.value = true;
    if (houses.value.length === 0) {
      await loadHouses();
    }
  }

  function syncHouseFields() {
    const selected = houses.value.find((house) => house.id === createForm.houseID);
    if (!selected) return;
    createForm.areaID = selected.areaID;
    createForm.buildingName = selected.buildingName;
    createForm.unitName = selected.unitName;
    createForm.roomNumber = selected.roomNumber;
  }

  async function submitApplication() {
    if (
      !createForm.residentID ||
      !createForm.buildingName.trim() ||
      !createForm.unitName.trim() ||
      !createForm.roomNumber.trim()
    ) {
      ElMessage.warning('请完整填写房屋信息');
      return;
    }
    submitting.value = true;
    try {
      await submitHouseBinding(createForm);
      ElMessage.success('房屋绑定申请已提交，请等待物业审核');
      createDialogVisible.value = false;
      Object.assign(createForm, {
        houseID: undefined,
        buildingName: '',
        unitName: '',
        roomNumber: '',
        proofUrl: '',
      });
      await loadApplications();
    } catch (error) {
      console.error(error);
      ElMessage.error('提交失败，请检查是否已有相同待审核申请');
    } finally {
      submitting.value = false;
    }
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  watch(statusFilter, loadApplications);
  onMounted(async () => {
    await Promise.all([loadApplications(), loadHouses()]);
  });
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

  .toolbar {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
  }
</style>
