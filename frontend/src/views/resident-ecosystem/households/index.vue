<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>家庭成员管理</h2>
            <p>查看当前用户关联家庭，业主可维护家庭成员。</p>
          </div>
          <el-button :loading="loading" @click="loadMine">刷新</el-button>
        </div>
      </template>

      <div class="toolbar">
        <el-input-number v-model="currentUserID" :min="1" :disabled="!isAdmin" />
        <el-button type="primary" @click="loadMine">查询我的家庭</el-button>
      </div>

      <el-table v-loading="loading" :data="myHouseholds" stripe @row-click="selectHousehold">
        <el-table-column prop="householdID" label="家庭编号" width="110" />
        <el-table-column prop="userID" label="成员用户" width="110" />
        <el-table-column label="身份" width="120">
          <template #default="{ row }">{{ roleLabels[row.householdRole] }}</template>
        </el-table-column>
        <el-table-column prop="relation" label="关系" />
        <el-table-column label="加入时间" width="190">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="selectedHouseholdID" class="members-card" shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h3>家庭 {{ selectedHouseholdID }} 成员</h3>
            <p>只有业主能新增或移除成员。</p>
          </div>
          <el-button v-if="!isAdmin" type="primary" @click="memberDialogVisible = true"
            >添加成员</el-button
          >
        </div>
      </template>

      <el-table v-loading="membersLoading" :data="members" stripe>
        <el-table-column prop="id" label="成员记录" width="100" />
        <el-table-column prop="userID" label="用户编号" width="110" />
        <el-table-column label="身份" width="120">
          <template #default="{ row }">{{ roleLabels[row.householdRole] }}</template>
        </el-table-column>
        <el-table-column prop="relation" label="关系" />
        <el-table-column label="操作" width="110">
          <template #default="{ row }">
            <el-button v-if="!isAdmin" link type="danger" @click="removeMember(row.id)"
              >移除</el-button
            >
            <span v-else class="muted">仅查看</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="memberDialogVisible" title="添加家庭成员" width="480px">
      <el-form label-width="96px">
        <el-form-item label="用户编号" required>
          <el-input-number v-model="memberForm.userID" :min="1" />
        </el-form-item>
        <el-form-item label="身份">
          <el-select v-model="memberForm.householdRole" style="width: 100%">
            <el-option label="家庭成员" value="FAMILY_MEMBER" />
            <el-option label="租户" value="TENANT" />
            <el-option label="业主" value="OWNER" />
          </el-select>
        </el-form-item>
        <el-form-item label="关系">
          <el-input v-model="memberForm.relation" placeholder="配偶/子女/父母/租户等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="memberDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMember">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref } from 'vue';
  import { ElMessage, ElMessageBox } from 'element-plus';
  import {
    addHouseholdMember,
    listHouseholdMembers,
    listMyHouseholds,
    revokeHouseholdMember,
    type HouseholdMember,
    type HouseholdMemberRequest,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const isAdmin = userStore.userType === 1;
  const currentUserID = ref(userStore.userID || 0);
  const myHouseholds = ref<HouseholdMember[]>([]);
  const members = ref<HouseholdMember[]>([]);
  const selectedHouseholdID = ref<number>();
  const loading = ref(false);
  const membersLoading = ref(false);
  const memberDialogVisible = ref(false);
  const memberForm = reactive<HouseholdMemberRequest>({
    operatorID: userStore.userID || 0,
    userID: 0,
    householdRole: 'FAMILY_MEMBER',
    relation: '',
  });
  const roleLabels = {
    OWNER: '业主',
    FAMILY_MEMBER: '家庭成员',
    TENANT: '租户',
  };

  async function loadMine() {
    if (!isAdmin && userStore.userID) {
      currentUserID.value = userStore.userID;
    }
    if (!currentUserID.value) {
      ElMessage.warning('请填写用户编号');
      return;
    }
    loading.value = true;
    try {
      myHouseholds.value = await listMyHouseholds(currentUserID.value);
    } catch (error) {
      console.error(error);
      ElMessage.error('家庭列表加载失败');
    } finally {
      loading.value = false;
    }
  }

  async function selectHousehold(row: HouseholdMember) {
    selectedHouseholdID.value = row.householdID;
    await loadMembers();
  }

  async function loadMembers() {
    if (!selectedHouseholdID.value) return;
    membersLoading.value = true;
    try {
      members.value = await listHouseholdMembers(selectedHouseholdID.value);
    } finally {
      membersLoading.value = false;
    }
  }

  async function submitMember() {
    if (isAdmin) {
      ElMessage.warning('管理员端只查看家庭成员，请在居民端由业主维护成员');
      return;
    }
    if (!selectedHouseholdID.value || !memberForm.userID) return;
    memberForm.operatorID = userStore.userID || 0;
    try {
      await addHouseholdMember(selectedHouseholdID.value, memberForm);
      ElMessage.success('成员已添加');
      memberDialogVisible.value = false;
      memberForm.userID = 0;
      memberForm.relation = '';
      await loadMembers();
    } catch (error) {
      console.error(error);
      ElMessage.error('添加失败，请确认当前用户是否为业主');
    }
  }

  async function removeMember(memberID: number) {
    if (isAdmin || !userStore.userID) {
      ElMessage.warning('只有业主本人可以移除家庭成员');
      return;
    }
    if (!selectedHouseholdID.value) return;
    await ElMessageBox.confirm('确认移除该家庭成员？', '移除成员', { type: 'warning' });
    await revokeHouseholdMember(selectedHouseholdID.value, memberID, userStore.userID);
    ElMessage.success('成员已移除');
    await loadMembers();
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  onMounted(loadMine);
</script>

<style scoped>
  .resident-page {
    padding: 16px;
  }

  .members-card {
    margin-top: 16px;
  }

  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24px;
  }

  .page-header h2,
  .page-header h3 {
    margin: 0 0 8px;
  }

  .page-header p {
    margin: 0;
    color: #667085;
  }

  .muted {
    color: #98a2b3;
  }

  .toolbar {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
  }
</style>
