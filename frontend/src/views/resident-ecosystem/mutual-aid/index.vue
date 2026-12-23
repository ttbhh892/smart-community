<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>邻里互助</h2>
            <p>发布、接单、完成、确认四步闭环；确认后给服务者发放积分。</p>
          </div>
          <el-button v-if="!isAdmin" type="primary" @click="createDialogVisible = true"
            >发布互助任务</el-button
          >
        </div>
      </template>

      <div class="toolbar">
        <el-select v-model="statusFilter" clearable placeholder="全部状态" style="width: 180px">
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-button :loading="loading" @click="loadTasks">刷新</el-button>
      </div>

      <el-table v-loading="loading" :data="tasks" stripe>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="title" label="任务" min-width="180" />
        <el-table-column prop="category" label="类型" width="120" />
        <el-table-column prop="publisherID" label="发布人" width="100" />
        <el-table-column prop="helperID" label="服务者" width="100" />
        <el-table-column prop="pointsReward" label="积分" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagTypes[row.status]">{{ statusLabels[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canAccept(row)" link type="primary" @click="accept(row.id)">
              接单
            </el-button>
            <el-button v-if="canComplete(row)" link type="success" @click="complete(row.id)">
              完成
            </el-button>
            <el-button v-if="canConfirm(row)" link type="success" @click="confirm(row.id)">
              确认并发积分
            </el-button>
            <el-button v-if="canCancel(row)" link type="danger" @click="cancel(row.id)">
              取消
            </el-button>
            <span v-if="!hasAvailableAction(row)" class="muted">暂无可操作</span>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && tasks.length === 0" description="暂无互助任务" />
    </el-card>

    <el-dialog v-model="createDialogVisible" title="发布邻里互助任务" width="560px">
      <el-form label-width="100px">
        <el-form-item label="发布人" required>
          <el-input-number v-model="createForm.publisherID" :min="1" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="createForm.category" style="width: 100%">
            <el-option label="代取快递" value="代取快递" />
            <el-option label="代买生活用品" value="代买生活用品" />
            <el-option label="陪同办事" value="陪同办事" />
            <el-option label="简单维修" value="简单维修" />
            <el-option label="宠物代遛" value="宠物代遛" />
            <el-option label="作业辅导" value="作业辅导" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="createForm.title" />
        </el-form-item>
        <el-form-item label="描述" required>
          <el-input v-model="createForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="createForm.serviceAddress" />
        </el-form-item>
        <el-form-item label="奖励积分" required>
          <el-input-number v-model="createForm.pointsReward" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="publish">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref, watch } from 'vue';
  import { ElMessage, ElMessageBox } from 'element-plus';
  import {
    acceptMutualAidTask,
    cancelMutualAidTask,
    completeMutualAidTask,
    confirmMutualAidTask,
    listMutualAidTasks,
    publishMutualAidTask,
    type MutualAidTask,
    type MutualAidTaskRequest,
    type MutualAidTaskStatus,
  } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const isAdmin = userStore.userType === 1;
  const tasks = ref<MutualAidTask[]>([]);
  const statusFilter = ref<MutualAidTaskStatus>();
  const loading = ref(false);
  const submitting = ref(false);
  const createDialogVisible = ref(false);

  const createForm = reactive<MutualAidTaskRequest>({
    publisherID: userStore.userID || 0,
    category: '代取快递',
    title: '',
    description: '',
    serviceAddress: '',
    pointsReward: 10,
  });

  const statusLabels: Record<MutualAidTaskStatus, string> = {
    PUBLISHED: '待接单',
    ACCEPTED: '服务中',
    COMPLETED: '待确认',
    CONFIRMED: '已完成',
    CANCELLED: '已取消',
  };
  const statusTagTypes: Record<MutualAidTaskStatus, 'warning' | 'primary' | 'success' | 'info'> = {
    PUBLISHED: 'warning',
    ACCEPTED: 'primary',
    COMPLETED: 'warning',
    CONFIRMED: 'success',
    CANCELLED: 'info',
  };
  const statusOptions = Object.entries(statusLabels).map(([value, label]) => ({
    value: value as MutualAidTaskStatus,
    label,
  }));

  function currentOperatorID() {
    return userStore.userID;
  }

  function canAccept(task: MutualAidTask) {
    const operatorID = currentOperatorID();
    return task.status === 'PUBLISHED' && Boolean(operatorID) && task.publisherID !== operatorID;
  }

  function canComplete(task: MutualAidTask) {
    const operatorID = currentOperatorID();
    return task.status === 'ACCEPTED' && Boolean(operatorID) && task.helperID === operatorID;
  }

  function canConfirm(task: MutualAidTask) {
    const operatorID = currentOperatorID();
    return task.status === 'COMPLETED' && Boolean(operatorID) && task.publisherID === operatorID;
  }

  function canCancel(task: MutualAidTask) {
    const operatorID = currentOperatorID();
    return (
      !isAdmin &&
      task.status !== 'CONFIRMED' &&
      task.status !== 'CANCELLED' &&
      Boolean(operatorID) &&
      (task.publisherID === operatorID || task.helperID === operatorID)
    );
  }

  function hasAvailableAction(task: MutualAidTask) {
    return canAccept(task) || canComplete(task) || canConfirm(task) || canCancel(task);
  }

  async function loadTasks() {
    loading.value = true;
    try {
      tasks.value = await listMutualAidTasks(
        statusFilter.value ? { status: statusFilter.value } : undefined,
      );
    } catch (error) {
      console.error(error);
      ElMessage.error('互助任务加载失败');
    } finally {
      loading.value = false;
    }
  }

  async function publish() {
    if (isAdmin) {
      ElMessage.warning('管理员端只用于监管互助任务，请在居民端发布任务');
      return;
    }
    if (userStore.userID && createForm.publisherID !== userStore.userID) {
      createForm.publisherID = userStore.userID;
    }
    if (!createForm.publisherID) {
      ElMessage.warning('请填写发布人用户编号');
      return;
    }
    if (!createForm.title.trim() || !createForm.description.trim()) {
      ElMessage.warning('请填写任务标题和描述');
      return;
    }
    submitting.value = true;
    try {
      await publishMutualAidTask(createForm);
      ElMessage.success('互助任务已发布');
      createDialogVisible.value = false;
      Object.assign(createForm, { title: '', description: '', serviceAddress: '' });
      await loadTasks();
    } catch (error) {
      console.error(error);
      ElMessage.error('发布失败');
    } finally {
      submitting.value = false;
    }
  }

  async function accept(id: number) {
    const helperID = userStore.userID;
    if (!helperID) {
      ElMessage.warning('只有居民账号可以接单，请使用居民账号登录');
      return;
    }
    await runAction(() => acceptMutualAidTask(id, helperID, '邻里互助接单'), '已接单');
  }

  async function complete(id: number) {
    const operatorID = userStore.userID;
    if (!operatorID) {
      ElMessage.warning('只有接单服务者可以标记完成，请使用对应居民账号登录');
      return;
    }
    const result = await ElMessageBox.prompt('可填写完成凭证 URL', '完成任务', {
      inputPlaceholder: '可选',
    });
    await runAction(
      () => completeMutualAidTask(id, operatorID, result.value?.trim(), '服务者已完成'),
      '任务已标记完成',
    );
  }

  async function confirm(id: number) {
    const operatorID = userStore.userID;
    if (!operatorID) {
      ElMessage.warning('只有任务发布人可以确认完成，请使用对应居民账号登录');
      return;
    }
    await runAction(
      () => confirmMutualAidTask(id, operatorID, '发布人确认服务完成'),
      '已确认并发放积分',
    );
  }

  async function cancel(id: number) {
    const operatorID = userStore.userID;
    if (!operatorID) {
      ElMessage.warning('只有任务发布人或服务者可以取消任务，请使用对应居民账号登录');
      return;
    }
    await runAction(() => cancelMutualAidTask(id, operatorID, '任务取消'), '任务已取消');
  }

  async function runAction(action: () => Promise<MutualAidTask>, message: string) {
    try {
      await action();
      ElMessage.success(message);
      await loadTasks();
    } catch (error) {
      if (error !== 'cancel' && error !== 'close') {
        console.error(error);
        ElMessage.error(
          error instanceof Error ? error.message : '操作失败，请检查当前状态是否允许',
        );
      }
    }
  }

  watch(statusFilter, loadTasks);
  onMounted(loadTasks);
</script>

<style scoped>
  .resident-page {
    padding: 16px;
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

  .page-header h2 {
    margin: 0 0 8px;
  }

  .page-header p {
    margin: 0;
    color: #667085;
  }

  .muted {
    color: #98a2b3;
  }
</style>
