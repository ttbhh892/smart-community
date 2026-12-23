<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>亲情账号授权</h2>
            <p>支持老人、儿童等家庭成员将部分社区服务授权给亲属代办。</p>
          </div>
          <el-button v-if="!isAdmin" type="primary" @click="dialogVisible = true"
            >新增授权</el-button
          >
        </div>
      </template>

      <div class="toolbar">
        <el-input-number v-model="currentUserID" :min="1" :disabled="!isAdmin" />
        <el-button :loading="loading" @click="loadDelegations">查询授权</el-button>
      </div>

      <el-table v-loading="loading" :data="delegations" stripe>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="grantorID" label="授权人" width="110" />
        <el-table-column prop="granteeID" label="被授权人" width="110" />
        <el-table-column prop="scopes" label="授权范围" min-width="220" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="有效期" width="190">
          <template #default="{ row }">{{ formatTime(row.expiresAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110">
          <template #default="{ row }">
            <el-button
              v-if="!isAdmin && row.status === 'ACTIVE' && row.grantorID === currentUserID"
              link
              type="danger"
              @click="revoke(row.id)"
            >
              撤销
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增亲情授权" width="520px">
      <el-form label-width="100px">
        <el-form-item label="授权人" required>
          <el-input-number v-model="form.grantorID" :min="1" disabled />
        </el-form-item>
        <el-form-item label="被授权人" required>
          <el-input-number v-model="form.granteeID" :min="1" />
        </el-form-item>
        <el-form-item label="授权范围" required>
          <el-checkbox-group v-model="scopeValues">
            <el-checkbox label="HOUSEHOLD">家庭成员</el-checkbox>
            <el-checkbox label="REPAIR">报修工单</el-checkbox>
            <el-checkbox label="POINTS">积分权益</el-checkbox>
            <el-checkbox label="NOTIFICATION">消息通知</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker
            v-model="expiresAt"
            type="datetime"
            placeholder="不填则长期有效"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDelegation">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref } from 'vue';
  import { ElMessage, ElMessageBox } from 'element-plus';
  import {
    createFamilyDelegation,
    listFamilyDelegations,
    revokeFamilyDelegation,
    type FamilyDelegation,
    type FamilyDelegationRequest,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const isAdmin = userStore.userType === 1;
  const currentUserID = ref(userStore.userID || 0);
  const delegations = ref<FamilyDelegation[]>([]);
  const loading = ref(false);
  const dialogVisible = ref(false);
  const expiresAt = ref<Date>();
  const scopeValues = ref<string[]>(['REPAIR', 'POINTS']);
  const form = reactive<FamilyDelegationRequest>({
    grantorID: userStore.userID || 0,
    granteeID: 0,
    scopes: '',
    expiresAt: undefined,
  });

  async function loadDelegations() {
    if (!isAdmin && userStore.userID) {
      currentUserID.value = userStore.userID;
    }
    if (!currentUserID.value) {
      ElMessage.warning('请填写用户编号');
      return;
    }
    loading.value = true;
    try {
      delegations.value = await listFamilyDelegations(currentUserID.value);
    } catch (error) {
      console.error(error);
      ElMessage.error('授权列表加载失败');
    } finally {
      loading.value = false;
    }
  }

  async function submitDelegation() {
    if (isAdmin) {
      ElMessage.warning('管理员端只查看亲情授权记录，请在居民端创建授权');
      return;
    }
    form.grantorID = userStore.userID || 0;
    if (!form.grantorID || !form.granteeID || scopeValues.value.length === 0) {
      ElMessage.warning('请完整填写授权信息');
      return;
    }
    await createFamilyDelegation({
      grantorID: form.grantorID,
      granteeID: form.granteeID,
      scopes: scopeValues.value.join(','),
      expiresAt: expiresAt.value?.toISOString(),
    });
    ElMessage.success('授权已创建');
    dialogVisible.value = false;
    currentUserID.value = form.grantorID;
    await loadDelegations();
  }

  async function revoke(id: number) {
    if (isAdmin || !userStore.userID) {
      ElMessage.warning('只有授权人本人可以撤销授权');
      return;
    }
    await ElMessageBox.confirm('确认撤销该亲情授权？', '撤销授权', { type: 'warning' });
    await revokeFamilyDelegation(id, userStore.userID);
    ElMessage.success('授权已撤销');
    await loadDelegations();
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '长期有效';
  }

  onMounted(loadDelegations);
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
