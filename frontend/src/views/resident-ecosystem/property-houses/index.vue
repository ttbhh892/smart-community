<template>
  <div class="resident-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>房屋主数据</h2>
            <p>统一维护小区、楼栋、单元和房号，住户绑定优先选择标准房屋。</p>
          </div>
          <el-button type="primary" @click="openCreate">新增房屋</el-button>
        </div>
      </template>

      <div class="toolbar">
        <el-switch v-model="onlyEnabled" active-text="仅启用" inactive-text="全部" />
        <el-button :loading="loading" @click="loadHouses">刷新</el-button>
      </div>

      <el-table v-loading="loading" :data="houses" stripe>
        <el-table-column prop="id" label="HouseID" width="90" />
        <el-table-column prop="areaID" label="区域" width="90" />
        <el-table-column label="房屋" min-width="220">
          <template #default="{ row }">
            {{ row.buildingName }} / {{ row.unitName }} / {{ row.roomNumber }}
          </template>
        </el-table-column>
        <el-table-column prop="houseType" label="类型" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">
              {{ row.enabled ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="190">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingID ? '编辑房屋' : '新增房屋'" width="560px">
      <el-form label-width="96px">
        <el-form-item label="区域编号">
          <el-input-number v-model="form.areaID" :min="1" />
        </el-form-item>
        <el-form-item label="楼栋" required>
          <el-input v-model="form.buildingName" />
        </el-form-item>
        <el-form-item label="单元" required>
          <el-input v-model="form.unitName" />
        </el-form-item>
        <el-form-item label="房号" required>
          <el-input v-model="form.roomNumber" />
        </el-form-item>
        <el-form-item label="房屋类型">
          <el-input v-model="form.houseType" placeholder="住宅/商铺/车库等" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveHouse">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref, watch } from 'vue';
  import { ElMessage } from 'element-plus';
  import {
    createPropertyHouse,
    listPropertyHouses,
    updatePropertyHouse,
    type PropertyHouse,
    type PropertyHouseRequest,
  } from '@/api/residentEcosystem';

  const houses = ref<PropertyHouse[]>([]);
  const loading = ref(false);
  const saving = ref(false);
  const onlyEnabled = ref(false);
  const dialogVisible = ref(false);
  const editingID = ref<number>();
  const form = reactive<PropertyHouseRequest>({
    areaID: undefined,
    buildingName: '',
    unitName: '',
    roomNumber: '',
    houseType: '',
    enabled: true,
  });

  async function loadHouses() {
    loading.value = true;
    try {
      houses.value = await listPropertyHouses(onlyEnabled.value);
    } catch (error) {
      console.error(error);
      ElMessage.error('房屋主数据加载失败');
    } finally {
      loading.value = false;
    }
  }

  function openCreate() {
    editingID.value = undefined;
    Object.assign(form, {
      areaID: undefined,
      buildingName: '',
      unitName: '',
      roomNumber: '',
      houseType: '',
      enabled: true,
    });
    dialogVisible.value = true;
  }

  function openEdit(row: PropertyHouse) {
    editingID.value = row.id;
    Object.assign(form, {
      areaID: row.areaID,
      buildingName: row.buildingName,
      unitName: row.unitName,
      roomNumber: row.roomNumber,
      houseType: row.houseType,
      enabled: row.enabled,
    });
    dialogVisible.value = true;
  }

  async function saveHouse() {
    if (!form.buildingName.trim() || !form.unitName.trim() || !form.roomNumber.trim()) {
      ElMessage.warning('楼栋、单元、房号不能为空');
      return;
    }
    saving.value = true;
    try {
      if (editingID.value) {
        await updatePropertyHouse(editingID.value, form);
      } else {
        await createPropertyHouse(form);
      }
      ElMessage.success('保存成功');
      dialogVisible.value = false;
      await loadHouses();
    } catch (error) {
      console.error(error);
      ElMessage.error('保存失败，可能存在重复房屋');
    } finally {
      saving.value = false;
    }
  }

  function formatTime(value?: string) {
    return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '-';
  }

  watch(onlyEnabled, loadHouses);
  onMounted(loadHouses);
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
    align-items: center;
    margin-bottom: 16px;
  }
</style>
