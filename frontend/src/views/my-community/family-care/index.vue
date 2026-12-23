<template>
  <div class="family-care-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>亲情代办</h2>
            <p>查看授权给我的亲情账号，并在授权范围内代办社区服务。</p>
          </div>
          <el-button :loading="loadingDelegations" @click="loadDelegations">刷新授权</el-button>
        </div>
      </template>

      <el-table
        v-loading="loadingDelegations"
        :data="delegations"
        stripe
        highlight-current-row
        @row-click="selectDelegation"
      >
        <el-table-column prop="grantorID" label="授权居民" width="120" />
        <el-table-column label="授权范围" min-width="260">
          <template #default="{ row }">
            <el-space wrap>
              <el-tag v-for="scope in parseScopes(row.scopes)" :key="scope">
                {{ scopeLabels[scope] || scope }}
              </el-tag>
            </el-space>
          </template>
        </el-table-column>
        <el-table-column label="有效期" width="190">
          <template #default="{ row }">{{ formatTime(row.expiresAt, '长期有效') }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.id === selectedDelegation?.id ? 'success' : 'info'">
              {{ row.id === selectedDelegation?.id ? '当前代办' : '可选择' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-empty
        v-if="!loadingDelegations && delegations.length === 0"
        description="暂无亲情账号授权给你"
      />
    </el-card>

    <el-card v-if="selectedDelegation" class="section-card" shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h3>正在代办：居民 {{ selectedDelegation.grantorID }}</h3>
            <p>系统会按授权范围校验，每次代办操作都会记录真实操作人。</p>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="loadCurrentTab">
        <el-tab-pane v-if="hasScope('NOTIFICATION')" label="代看消息" name="notifications">
          <el-table v-loading="loadingTab" :data="messages" stripe>
            <el-table-column prop="title" label="标题" width="180" />
            <el-table-column prop="content" label="内容" min-width="260" />
            <el-table-column prop="messageType" label="类型" width="150" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.readFlag ? 'info' : 'warning'">{{
                  row.readFlag ? '已读' : '未读'
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="时间" width="180">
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

        <el-tab-pane v-if="hasScope('REPAIR')" label="代办报修" name="repairs">
          <div class="toolbar">
            <el-button type="primary" @click="repairDialogVisible = true">代提交报修</el-button>
            <el-button :loading="loadingTab" @click="loadRepairs">刷新报修</el-button>
          </div>
          <el-table v-loading="loadingTab" :data="repairs" stripe>
            <el-table-column prop="id" label="编号" width="80" />
            <el-table-column prop="repairIssueTitle" label="标题" min-width="160" />
            <el-table-column prop="repairAddress" label="位置" min-width="180" />
            <el-table-column label="状态" width="110">
              <template #default="{ row }">{{
                statusLabels[normalizeStatus(row.repairIssueStatus)]
              }}</template>
            </el-table-column>
            <el-table-column label="时间" width="180">
              <template #default="{ row }">{{ formatTime(row.repairIssueStart) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <template v-if="normalizeStatus(row.repairIssueStatus) === 'WaitingConfirm'">
                  <el-button link type="success" @click="changeRepair(row.id, 'Resolved')"
                    >确认完成</el-button
                  >
                  <el-button link type="warning" @click="changeRepair(row.id, 'Reopened')"
                    >申请返工</el-button
                  >
                </template>
                <span v-else class="muted">暂无代办操作</span>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane v-if="hasScope('POINTS')" label="代查积分" name="points">
          <el-row :gutter="16">
            <el-col :span="8">
              <el-statistic title="授权居民可用积分" :value="pointsAccount?.availablePoints || 0" />
            </el-col>
            <el-col :span="16">
              <p class="muted">当前仅支持代查积分与兑换记录，不开放代兑换，避免误消耗居民积分。</p>
            </el-col>
          </el-row>
          <el-table v-loading="loadingTab" :data="pointsLedger" stripe class="inner-table">
            <el-table-column prop="ledgerType" label="类型" width="90" />
            <el-table-column prop="changeAmount" label="变动" width="90" />
            <el-table-column prop="balanceAfter" label="余额" width="90" />
            <el-table-column prop="remark" label="说明" min-width="180" />
            <el-table-column label="时间" width="180">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
          <el-table :data="redemptions" stripe class="inner-table">
            <el-table-column prop="rewardID" label="权益编号" width="100" />
            <el-table-column prop="pointsSpent" label="消耗" width="90" />
            <el-table-column prop="verificationCode" label="核销码" width="120" />
            <el-table-column label="时间" width="180">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane v-if="hasScope('HOUSEHOLD')" label="代看家庭" name="households">
          <el-row :gutter="16">
            <el-col :span="10">
              <el-table
                v-loading="loadingTab"
                :data="households"
                stripe
                @row-click="selectHousehold"
              >
                <el-table-column prop="householdID" label="家庭编号" width="100" />
                <el-table-column prop="userID" label="成员用户" width="100" />
                <el-table-column label="身份" width="110">
                  <template #default="{ row }">{{ roleLabels[row.householdRole] }}</template>
                </el-table-column>
                <el-table-column prop="relation" label="关系" />
              </el-table>
            </el-col>
            <el-col :span="14">
              <el-table :data="members" stripe>
                <el-table-column prop="userID" label="用户编号" width="110" />
                <el-table-column label="身份" width="120">
                  <template #default="{ row }">{{ roleLabels[row.householdRole] }}</template>
                </el-table-column>
                <el-table-column prop="relation" label="关系" />
                <el-table-column label="加入时间" width="180">
                  <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
                </el-table-column>
              </el-table>
            </el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="repairDialogVisible" title="代提交报修" width="560px">
      <el-form label-width="100px">
        <el-form-item label="标题" required>
          <el-input v-model="repairForm.repairIssueTitle" />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-input v-model="repairForm.repairIssueCategory" placeholder="水电/门禁/公共设施等" />
        </el-form-item>
        <el-form-item label="地址" required>
          <el-input v-model="repairForm.repairAddress" />
        </el-form-item>
        <el-form-item label="详情" required>
          <el-input v-model="repairForm.repairIssueDetails" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="repairDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingRepair" @click="submitRepair">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue';
  import { ElMessage, ElMessageBox } from 'element-plus';
  import {
    changeRepairIssueStatus,
    getPointsAccount,
    listFamilyDelegations,
    listHouseholdMembers,
    listMyHouseholds,
    listNotifications,
    listPointsLedger,
    listRepairIssues,
    listRewardRedemptions,
    markNotificationRead,
    submitRepairIssue,
    type FamilyDelegation,
    type HouseholdMember,
    type NotificationMessage,
    type PointsAccount,
    type PointsLedger,
    type RepairIssue,
    type RepairIssueStatus,
    type RewardRedemption,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  type DelegationScope = 'HOUSEHOLD' | 'REPAIR' | 'POINTS' | 'NOTIFICATION';

  const userStore = useUserStore();
  const delegations = ref<FamilyDelegation[]>([]);
  const selectedDelegation = ref<FamilyDelegation>();
  const activeTab = ref('');
  const loadingDelegations = ref(false);
  const loadingTab = ref(false);
  const repairDialogVisible = ref(false);
  const submittingRepair = ref(false);

  const messages = ref<NotificationMessage[]>([]);
  const repairs = ref<RepairIssue[]>([]);
  const pointsAccount = ref<PointsAccount>();
  const pointsLedger = ref<PointsLedger[]>([]);
  const redemptions = ref<RewardRedemption[]>([]);
  const households = ref<HouseholdMember[]>([]);
  const members = ref<HouseholdMember[]>([]);

  const repairForm = reactive({
    repairIssueTitle: '',
    repairIssueCategory: '',
    repairAddress: '',
    repairIssueDetails: '',
  });

  const scopeLabels: Record<string, string> = {
    HOUSEHOLD: '家庭成员',
    REPAIR: '报修工单',
    POINTS: '积分权益',
    NOTIFICATION: '消息通知',
  };
  const scopeTabs: Record<DelegationScope, string> = {
    NOTIFICATION: 'notifications',
    REPAIR: 'repairs',
    POINTS: 'points',
    HOUSEHOLD: 'households',
  };
  const roleLabels = {
    OWNER: '业主',
    FAMILY_MEMBER: '家庭成员',
    TENANT: '租户',
  };
  const statusLabels: Record<RepairIssueStatus, string> = {
    Pending: '待受理',
    InProgress: '处理中',
    WaitingConfirm: '待确认',
    Resolved: '已完成',
    Reopened: '已返工',
    Failed: '处理失败',
    Rejected: '已拒绝',
  };

  const actingUserID = computed(() => selectedDelegation.value?.grantorID);
  const operatorID = computed(() => userStore.userID);

  function parseScopes(scopes?: string) {
    return (scopes || '')
      .split(',')
      .map((scope) => scope.trim())
      .filter(Boolean) as DelegationScope[];
  }

  function hasScope(scope: DelegationScope) {
    return selectedDelegation.value
      ? parseScopes(selectedDelegation.value.scopes).includes(scope)
      : false;
  }

  async function loadDelegations() {
    if (!userStore.userID) {
      ElMessage.warning('当前居民账号缺少 userID，请重新登录');
      return;
    }
    loadingDelegations.value = true;
    try {
      const now = Date.now();
      const all = await listFamilyDelegations(userStore.userID);
      delegations.value = all.filter(
        (item) =>
          item.granteeID === userStore.userID &&
          item.status === 'ACTIVE' &&
          (!item.expiresAt || new Date(item.expiresAt).getTime() > now),
      );
      if (!selectedDelegation.value && delegations.value.length > 0) {
        await selectDelegation(delegations.value[0]);
      }
    } catch (error) {
      console.error(error);
      ElMessage.error(error instanceof Error ? error.message : '亲情授权加载失败');
    } finally {
      loadingDelegations.value = false;
    }
  }

  async function selectDelegation(row: FamilyDelegation) {
    selectedDelegation.value = row;
    activeTab.value = firstAvailableTab(row);
    await loadCurrentTab();
  }

  async function loadCurrentTab() {
    if (activeTab.value === 'notifications') await loadMessages();
    if (activeTab.value === 'repairs') await loadRepairs();
    if (activeTab.value === 'points') await loadPoints();
    if (activeTab.value === 'households') await loadHouseholds();
  }

  function firstAvailableTab(delegation: FamilyDelegation) {
    const firstScope = parseScopes(delegation.scopes).find((scope) => scopeTabs[scope]);
    return firstScope ? scopeTabs[firstScope] : '';
  }

  async function loadMessages() {
    if (!actingUserID.value || !operatorID.value) return;
    loadingTab.value = true;
    try {
      messages.value = await listNotifications(actingUserID.value, operatorID.value);
    } finally {
      loadingTab.value = false;
    }
  }

  async function readMessage(id: number) {
    if (!operatorID.value) return;
    await markNotificationRead(id, operatorID.value);
    ElMessage.success('已代为标记已读');
    await loadMessages();
  }

  async function loadRepairs() {
    if (!actingUserID.value || !operatorID.value) return;
    loadingTab.value = true;
    try {
      repairs.value = await listRepairIssues({
        residentID: actingUserID.value,
        operatorID: operatorID.value,
      });
    } finally {
      loadingTab.value = false;
    }
  }

  async function submitRepair() {
    if (!actingUserID.value || !operatorID.value) return;
    if (
      !repairForm.repairIssueTitle.trim() ||
      !repairForm.repairIssueCategory.trim() ||
      !repairForm.repairAddress.trim() ||
      !repairForm.repairIssueDetails.trim()
    ) {
      ElMessage.warning('请完整填写报修信息');
      return;
    }
    submittingRepair.value = true;
    try {
      await submitRepairIssue({
        residentID: actingUserID.value,
        operatorID: operatorID.value,
        repairIssueTitle: repairForm.repairIssueTitle,
        repairIssueCategory: repairForm.repairIssueCategory,
        repairAddress: repairForm.repairAddress,
        repairIssueDetails: repairForm.repairIssueDetails,
      });
      Object.assign(repairForm, {
        repairIssueTitle: '',
        repairIssueCategory: '',
        repairAddress: '',
        repairIssueDetails: '',
      });
      repairDialogVisible.value = false;
      ElMessage.success('已代为提交报修');
      await loadRepairs();
    } catch (error) {
      console.error(error);
      ElMessage.error(error instanceof Error ? error.message : '代提交报修失败');
    } finally {
      submittingRepair.value = false;
    }
  }

  async function changeRepair(
    id: number,
    status: Extract<RepairIssueStatus, 'Resolved' | 'Reopened'>,
  ) {
    if (!operatorID.value) return;
    const label = status === 'Resolved' ? '确认完成' : '申请返工';
    try {
      const result = await ElMessageBox.prompt(`请输入${label}说明`, label, {
        inputPlaceholder: '可填写代办说明',
      });
      await changeRepairIssueStatus(
        id,
        status,
        operatorID.value,
        `亲情账号代办：${result.value || label}`,
      );
      ElMessage.success(`已代为${label}`);
      await loadRepairs();
    } catch (error) {
      if (error !== 'cancel' && error !== 'close') {
        console.error(error);
        ElMessage.error(error instanceof Error ? error.message : `${label}失败`);
      }
    }
  }

  async function loadPoints() {
    if (!actingUserID.value || !operatorID.value) return;
    loadingTab.value = true;
    try {
      const [account, ledger, records] = await Promise.all([
        getPointsAccount(actingUserID.value, operatorID.value),
        listPointsLedger(actingUserID.value, operatorID.value),
        listRewardRedemptions(actingUserID.value, operatorID.value),
      ]);
      pointsAccount.value = account;
      pointsLedger.value = ledger;
      redemptions.value = records;
    } finally {
      loadingTab.value = false;
    }
  }

  async function loadHouseholds() {
    if (!actingUserID.value || !operatorID.value) return;
    loadingTab.value = true;
    try {
      households.value = await listMyHouseholds(actingUserID.value, operatorID.value);
      members.value = [];
    } finally {
      loadingTab.value = false;
    }
  }

  async function selectHousehold(row: HouseholdMember) {
    if (!actingUserID.value || !operatorID.value) return;
    members.value = await listHouseholdMembers(
      row.householdID,
      actingUserID.value,
      operatorID.value,
    );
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

  function formatTime(value?: string, empty = '-') {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : empty;
  }

  onMounted(loadDelegations);
</script>

<style scoped>
  .family-care-page {
    padding: 16px;
  }

  .section-card,
  .inner-table {
    margin-top: 16px;
  }

  .page-header,
  .toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
  }

  .toolbar {
    justify-content: flex-start;
    margin-bottom: 16px;
  }

  .page-header h2,
  .page-header h3 {
    margin: 0 0 8px;
  }

  .page-header p,
  .muted {
    margin: 0;
    color: #667085;
  }
</style>
