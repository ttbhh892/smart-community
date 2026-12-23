<template>
  <div class="resident-page">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <div>
              <h2>我的积分</h2>
              <p>查看积分余额、积分流水和兑换记录。</p>
            </div>
          </template>
          <el-statistic title="可用积分" :value="account?.availablePoints || 0" />
          <el-button class="refresh-button" :loading="accountLoading" @click="loadAccount"
            >刷新积分</el-button
          >
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="never">
          <template #header>
            <div class="page-header">
              <div>
                <h2>权益兑换</h2>
                <p>使用积分兑换已上架权益。</p>
              </div>
              <el-button :loading="rewardsLoading" @click="loadRewards">刷新权益</el-button>
            </div>
          </template>
          <el-table v-loading="rewardsLoading" :data="rewards" stripe>
            <el-table-column prop="rewardName" label="权益" min-width="160" />
            <el-table-column prop="description" label="说明" min-width="180" />
            <el-table-column prop="pointsPrice" label="所需积分" width="110" />
            <el-table-column prop="stock" label="库存" width="90" />
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button
                  link
                  type="primary"
                  :disabled="row.stock <= 0 || redeemingRewardID !== undefined"
                  :loading="redeemingRewardID === row.id"
                  @click="redeem(row.id)"
                >
                  兑换
                </el-button>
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
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="兑换记录">
          <el-table :data="redemptions" stripe>
            <el-table-column prop="rewardID" label="权益编号" width="100" />
            <el-table-column prop="pointsSpent" label="消耗" width="90" />
            <el-table-column prop="verificationCode" label="核销码" width="120" />
            <el-table-column label="时间" width="180">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { ElMessage } from 'element-plus';
  import {
    getPointsAccount,
    listPointsLedger,
    listRewardRedemptions,
    listRewards,
    redeemReward,
    type PointsAccount,
    type PointsLedger,
    type RewardItem,
    type RewardRedemption,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const account = ref<PointsAccount>();
  const ledger = ref<PointsLedger[]>([]);
  const rewards = ref<RewardItem[]>([]);
  const redemptions = ref<RewardRedemption[]>([]);
  const accountLoading = ref(false);
  const rewardsLoading = ref(false);
  const redeemingRewardID = ref<number>();

  async function loadAccount() {
    if (!userStore.userID) {
      ElMessage.warning('当前居民账号缺少 userID，请重新登录');
      return;
    }
    accountLoading.value = true;
    try {
      account.value = await getPointsAccount(userStore.userID);
      ledger.value = await listPointsLedger(userStore.userID);
      redemptions.value = await listRewardRedemptions(userStore.userID);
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
      rewards.value = await listRewards(true);
    } catch (error) {
      console.error(error);
      ElMessage.error('权益列表加载失败');
    } finally {
      rewardsLoading.value = false;
    }
  }

  async function redeem(id: number) {
    if (!userStore.userID) {
      ElMessage.warning('当前居民账号缺少 userID，请重新登录');
      return;
    }
    if (redeemingRewardID.value !== undefined) return;
    redeemingRewardID.value = id;
    try {
      await redeemReward(id, userStore.userID, crypto.randomUUID());
      ElMessage.success('兑换成功，请在兑换记录中查看核销码');
      await Promise.all([loadRewards(), loadAccount()]);
    } catch (error) {
      console.error(error);
      ElMessage.error('兑换失败，请检查积分余额或库存');
    } finally {
      redeemingRewardID.value = undefined;
    }
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  onMounted(() => {
    loadRewards();
    loadAccount();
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

  h2 {
    margin: 0 0 8px;
  }

  p {
    margin: 0;
    color: #667085;
  }

  .refresh-button,
  .section-row {
    margin-top: 16px;
  }
</style>
