<template>
  <div class="resident-page">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <div class="page-header compact">
              <div>
                <h2>积分账户</h2>
                <p>查询居民积分余额和流水。</p>
              </div>
            </div>
          </template>

          <el-form label-width="90px">
            <el-form-item label="用户编号">
              <el-input-number v-model="currentUserID" :min="1" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="accountLoading" @click="loadAccount"
                >查询</el-button
              >
            </el-form-item>
          </el-form>

          <el-statistic title="可用积分" :value="account?.availablePoints || 0" />
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="never">
          <template #header>
            <div class="page-header">
              <div>
                <h2>权益兑换</h2>
                <p>创建可兑换权益，查看居民兑换与积分流水；兑换由居民端自行发起。</p>
              </div>
              <el-button type="primary" @click="createDialogVisible = true">新增权益</el-button>
            </div>
          </template>

          <el-table v-loading="rewardsLoading" :data="rewards" stripe>
            <el-table-column prop="id" label="编号" width="80" />
            <el-table-column prop="rewardName" label="权益" min-width="160" />
            <el-table-column prop="pointsPrice" label="所需积分" width="100" />
            <el-table-column prop="stock" label="库存" width="90" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'info'">{{
                  row.enabled ? '上架' : '下架'
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="管理说明" width="180" fixed="right">
              <template #default="{ row }">
                <el-tag v-if="row.enabled && row.stock > 0" type="success">居民端可兑换</el-tag>
                <el-tag v-else type="info">不可兑换</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="section-row">
      <el-col :span="12">
        <el-card shadow="never" header="积分流水">
          <el-table :data="ledger" stripe>
            <el-table-column prop="ledgerType" label="类型" width="90" />
            <el-table-column prop="changeAmount" label="变动" width="90" />
            <el-table-column prop="balanceAfter" label="余额" width="90" />
            <el-table-column prop="remark" label="说明" min-width="160" />
            <el-table-column label="时间" width="180">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="ledger.length === 0" description="暂无积分流水" />
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never" header="兑换记录">
          <el-table :data="redemptions" stripe>
            <el-table-column prop="id" label="编号" width="80" />
            <el-table-column prop="rewardID" label="权益编号" width="100" />
            <el-table-column prop="pointsSpent" label="消耗" width="90" />
            <el-table-column prop="verificationCode" label="核销码" width="120" />
            <el-table-column label="时间" width="180">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="redemptions.length === 0" description="暂无兑换记录" />
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="createDialogVisible" title="新增可兑换权益" width="520px">
      <el-form label-width="100px">
        <el-form-item label="权益名称" required>
          <el-input v-model="createForm.rewardName" placeholder="例如：停车 2 小时券" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="createForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="积分价格" required>
          <el-input-number v-model="createForm.pointsPrice" :min="1" />
        </el-form-item>
        <el-form-item label="库存" required>
          <el-input-number v-model="createForm.stock" :min="0" />
        </el-form-item>
        <el-form-item label="是否上架">
          <el-switch v-model="createForm.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="create">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref } from 'vue';
  import { ElMessage } from 'element-plus';
  import {
    createReward,
    getPointsAccount,
    listPointsLedger,
    listRewardRedemptions,
    listRewards,
    type PointsAccount,
    type PointsLedger,
    type RewardItem,
    type RewardItemRequest,
    type RewardRedemption,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const currentUserID = ref<number | undefined>(userStore.userID);
  const account = ref<PointsAccount>();
  const ledger = ref<PointsLedger[]>([]);
  const rewards = ref<RewardItem[]>([]);
  const redemptions = ref<RewardRedemption[]>([]);
  const accountLoading = ref(false);
  const rewardsLoading = ref(false);
  const submitting = ref(false);
  const createDialogVisible = ref(false);

  const createForm = reactive<RewardItemRequest>({
    rewardName: '',
    description: '',
    pointsPrice: 20,
    stock: 10,
    enabled: true,
  });

  async function loadAccount() {
    accountLoading.value = true;
    try {
      const userID = currentUserID.value;
      if (!userID) {
        ElMessage.warning('请输入需要查询的居民用户编号');
        return;
      }
      account.value = await getPointsAccount(userID);
      ledger.value = await listPointsLedger(userID);
      redemptions.value = await listRewardRedemptions(userID);
    } catch (error) {
      console.error(error);
      ElMessage.error('积分数据加载失败');
    } finally {
      accountLoading.value = false;
    }
  }

  async function loadRewards() {
    rewardsLoading.value = true;
    try {
      rewards.value = await listRewards();
    } catch (error) {
      console.error(error);
      ElMessage.error('权益列表加载失败');
    } finally {
      rewardsLoading.value = false;
    }
  }

  async function create() {
    if (!createForm.rewardName.trim()) {
      ElMessage.warning('请填写权益名称');
      return;
    }
    submitting.value = true;
    try {
      await createReward(createForm);
      ElMessage.success('权益已创建');
      createDialogVisible.value = false;
      Object.assign(createForm, {
        rewardName: '',
        description: '',
        pointsPrice: 20,
        stock: 10,
        enabled: true,
      });
      await loadRewards();
    } catch (error) {
      console.error(error);
      ElMessage.error('权益创建失败');
    } finally {
      submitting.value = false;
    }
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  onMounted(() => {
    loadRewards();
    if (currentUserID.value) {
      loadAccount();
    }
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
    gap: 16px;
  }

  .page-header.compact {
    display: block;
  }

  .page-header h2 {
    margin: 0 0 8px;
  }

  .page-header p {
    margin: 0;
    color: #667085;
  }

  .section-row {
    margin-top: 16px;
  }
</style>
