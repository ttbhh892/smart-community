<template>
  <div class="repair-entry-page">
    <section class="page-hero">
      <div>
        <div class="eyebrow">居民服务 · 在线报修</div>
        <h1>报修信息录入</h1>
        <p>请准确填写故障位置与现象，完整的信息可以帮助工作人员更快到场处理。</p>
      </div>
      <div class="hero-status">
        <span class="status-dot"></span>
        报修通道正常
      </div>
    </section>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="17">
        <el-card class="form-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div>
                <h2>填写报修信息</h2>
                <p><span class="required-mark">*</span> 为必填项目</p>
              </div>
              <el-tag type="primary" effect="light">预计 2 分钟</el-tag>
            </div>
          </template>

          <el-form
            ref="formRef"
            :model="repairForm"
            :rules="rules"
            label-position="top"
            size="large"
            @submit.prevent="submitRepairForm"
          >
            <div class="section-title"><span>1</span>故障基本信息</div>
            <el-row :gutter="18">
              <el-col :xs="24" :md="14">
                <el-form-item label="报修标题" prop="repairIssueTitle">
                  <el-input
                    v-model="repairForm.repairIssueTitle"
                    maxlength="50"
                    show-word-limit
                    placeholder="例如：厨房水龙头持续漏水"
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="10">
                <el-form-item label="报修类型" prop="repairIssueCategory">
                  <el-select
                    v-model="repairForm.repairIssueCategory"
                    placeholder="请选择报修类型"
                    class="full-width"
                  >
                    <el-option
                      v-for="item in categoryOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="故障情况说明" prop="repairIssueDetails">
              <el-input
                v-model="repairForm.repairIssueDetails"
                type="textarea"
                :rows="5"
                maxlength="500"
                show-word-limit
                resize="none"
                placeholder="请描述故障表现、发生时间和是否影响正常生活，例如：今天上午开始漏水，关闭水龙头后仍有滴水……"
              />
            </el-form-item>

            <el-divider />
            <div class="section-title"><span>2</span>确认故障位置</div>
            <el-row :gutter="18">
              <el-col :xs="24" :md="10">
                <el-form-item label="建筑名称" prop="repairAddress">
                  <el-select
                    v-model="repairForm.repairAddress"
                    placeholder="请选择建筑"
                    class="full-width"
                  >
                    <el-option
                      v-for="name in addressOptions"
                      :key="name"
                      :label="name"
                      :value="name"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :xs="12" :md="7">
                <el-form-item label="楼层" prop="floor">
                  <el-input-number
                    v-model="repairForm.floor"
                    :min="-2"
                    :max="99"
                    controls-position="right"
                    placeholder="楼层"
                    class="full-width"
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="12" :md="7">
                <el-form-item label="房间号 / 具体位置" prop="roomNumber">
                  <el-input
                    v-model="repairForm.roomNumber"
                    maxlength="30"
                    placeholder="例如：1201"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-divider />
            <div class="section-title"><span>3</span>上传现场照片 <small>选填</small></div>
            <el-upload
              v-model:file-list="imageList"
              class="image-uploader"
              drag
              accept="image/jpeg,image/png,image/webp"
              :auto-upload="false"
              :limit="1"
              :on-exceed="handleExceed"
            >
              <div class="upload-content">
                <div class="upload-symbol">+</div>
                <strong>点击或拖拽上传现场照片</strong>
                <span>支持 JPG、PNG、WEBP，最多 1 张</span>
              </div>
            </el-upload>

            <div class="form-actions">
              <el-button size="large" :disabled="submitting" @click="resetForm">重新填写</el-button>
              <el-button type="primary" size="large" :loading="submitting" native-type="submit">
                {{ submitting ? '正在提交…' : '提交报修' }}
              </el-button>
            </div>
          </el-form>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="7">
        <el-card class="guide-card" shadow="never">
          <template #header><h3>报修说明</h3></template>
          <div v-for="(item, index) in guideItems" :key="item.title" class="guide-item">
            <div class="guide-index">{{ index + 1 }}</div>
            <div>
              <strong>{{ item.title }}</strong>
              <p>{{ item.description }}</p>
            </div>
          </div>
        </el-card>

        <el-alert
          class="safety-alert"
          title="紧急情况提示"
          description="如遇燃气泄漏、严重漏电或火情，请先远离危险区域并立即联系物业或紧急服务。"
          type="warning"
          :closable="false"
          show-icon
        />
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
  import { reactive, ref } from 'vue';
  import { ElMessage, type FormInstance, type FormRules, type UploadUserFile } from 'element-plus';
  import { submitRepairIssue } from '@/api/residentEcosystem';
  import { useUserStore } from '@/store/modules/user';

  const userStore = useUserStore();
  const formRef = ref<FormInstance>();
  const submitting = ref(false);
  const imageList = ref<UploadUserFile[]>([]);

  const initialForm = () => ({
    repairIssueTitle: '',
    repairIssueCategory: '',
    repairIssueDetails: '',
    repairAddress: '',
    floor: undefined as number | undefined,
    roomNumber: '',
  });
  const repairForm = reactive(initialForm());

  const rules: FormRules = {
    repairIssueTitle: [{ required: true, message: '请输入报修标题', trigger: 'blur' }],
    repairIssueCategory: [{ required: true, message: '请选择报修类型', trigger: 'change' }],
    repairIssueDetails: [{ required: true, message: '请描述故障情况', trigger: 'blur' }],
    repairAddress: [{ required: true, message: '请选择建筑名称', trigger: 'change' }],
    floor: [{ required: true, message: '请填写楼层', trigger: 'change' }],
    roomNumber: [{ required: true, message: '请填写房间号或具体位置', trigger: 'blur' }],
  };

  const categoryOptions = [
    { label: '管道与给排水', value: 'Plumbing' },
    { label: '电器与供电', value: 'Electrical' },
    { label: '网络与通信', value: 'Network' },
    { label: '门窗维修', value: 'Window' },
    { label: '电梯故障', value: 'Elevator' },
    { label: '公共照明', value: 'Lighting' },
    { label: '其他问题', value: 'Other' },
  ];
  const addressOptions = ['惟新馆', '友元10号楼', '济事楼', '体育中心', '图书馆'];
  const guideItems = [
    { title: '准确描述', description: '说明故障现象和发生时间，避免只填写“坏了”。' },
    { title: '位置完整', description: '请填写建筑、楼层和房间号，便于维修人员快速到达。' },
    { title: '留意进度', description: '提交后可在报修记录中查看受理、处理和完成状态。' },
  ];

  function handleExceed() {
    ElMessage.warning('现场照片最多上传 1 张');
  }

  function resetForm() {
    Object.assign(repairForm, initialForm());
    imageList.value = [];
    formRef.value?.clearValidate();
  }

  async function submitRepairForm() {
    if (!userStore.userID) {
      ElMessage.warning('当前居民账号缺少 userID，请重新登录');
      return;
    }
    const valid = await formRef.value?.validate().catch(() => false);
    if (!valid) return;

    submitting.value = true;
    try {
      const location = `${repairForm.repairAddress} ${repairForm.floor}层 ${repairForm.roomNumber}`;
      await submitRepairIssue({
        residentID: userStore.userID,
        repairIssueTitle: repairForm.repairIssueTitle.trim(),
        repairIssueCategory: repairForm.repairIssueCategory,
        repairIssueDetails: repairForm.repairIssueDetails.trim(),
        repairAddress: location,
        image: imageList.value[0]?.raw,
      });
      ElMessage.success('报修提交成功，可在报修记录中查看处理进度');
      resetForm();
    } catch (error) {
      console.error(error);
      ElMessage.error('报修提交失败，请稍后重试');
    } finally {
      submitting.value = false;
    }
  }
</script>

<style scoped>
  .repair-entry-page {
    padding: 20px;
    background: #f5f7fa;
    min-height: 100%;
  }
  .page-hero {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24px;
    margin-bottom: 20px;
    padding: 28px 32px;
    border: 1px solid #dce8ff;
    border-radius: 14px;
    background: linear-gradient(135deg, #f7faff 0%, #eef5ff 100%);
  }
  .eyebrow {
    margin-bottom: 8px;
    color: #337ecc;
    font-size: 13px;
    font-weight: 600;
    letter-spacing: 1px;
  }
  h1,
  h2,
  h3 {
    margin: 0;
    color: #1d2939;
  }
  h1 {
    margin-bottom: 10px;
    font-size: 28px;
  }
  .page-hero p,
  .card-header p,
  .guide-item p {
    margin: 0;
    color: #667085;
    line-height: 1.7;
  }
  .hero-status {
    flex: none;
    padding: 9px 14px;
    border: 1px solid #b7ebc6;
    border-radius: 999px;
    background: #f0f9f3;
    color: #26864a;
    font-size: 13px;
  }
  .status-dot {
    display: inline-block;
    width: 7px;
    height: 7px;
    margin-right: 7px;
    border-radius: 50%;
    background: #36b65f;
  }
  .form-card,
  .guide-card {
    border: 1px solid #e4e7ed;
    border-radius: 12px;
  }
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
  }
  .card-header h2 {
    margin-bottom: 6px;
    font-size: 20px;
  }
  .card-header p {
    font-size: 13px;
  }
  .required-mark {
    color: #f56c6c;
  }
  .section-title {
    display: flex;
    align-items: center;
    gap: 9px;
    margin: 4px 0 18px;
    color: #344054;
    font-size: 16px;
    font-weight: 600;
  }
  .section-title span {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 26px;
    height: 26px;
    border-radius: 8px;
    background: #eaf2ff;
    color: #2878e8;
    font-size: 13px;
  }
  .section-title small {
    color: #98a2b3;
    font-size: 12px;
    font-weight: 400;
  }
  .full-width {
    width: 100%;
  }
  .image-uploader :deep(.el-upload),
  .image-uploader :deep(.el-upload-dragger) {
    width: 100%;
  }
  .image-uploader :deep(.el-upload-dragger) {
    padding: 24px;
    border-color: #cbd5e1;
    background: #fafcff;
  }
  .upload-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 7px;
    color: #475467;
  }
  .upload-content span {
    color: #98a2b3;
    font-size: 12px;
  }
  .upload-symbol {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 38px;
    height: 38px;
    border-radius: 10px;
    background: #eaf2ff;
    color: #2878e8;
    font-size: 25px;
    font-weight: 300;
  }
  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 28px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
  }
  .form-actions .el-button {
    min-width: 112px;
  }
  .guide-card {
    margin-bottom: 16px;
  }
  .guide-card h3 {
    font-size: 18px;
  }
  .guide-item {
    display: flex;
    gap: 12px;
    padding: 4px 0 20px;
  }
  .guide-item:last-child {
    padding-bottom: 4px;
  }
  .guide-index {
    display: flex;
    flex: none;
    align-items: center;
    justify-content: center;
    width: 28px;
    height: 28px;
    border-radius: 50%;
    background: #f2f4f7;
    color: #475467;
    font-size: 13px;
    font-weight: 600;
  }
  .guide-item strong {
    display: block;
    margin: 3px 0 5px;
    color: #344054;
  }
  .guide-item p {
    font-size: 13px;
  }
  .safety-alert {
    border-radius: 10px;
  }
  :deep(.el-divider--horizontal) {
    margin: 8px 0 24px;
  }
  @media (max-width: 768px) {
    .repair-entry-page {
      padding: 12px;
    }
    .page-hero {
      align-items: flex-start;
      padding: 22px;
    }
    .hero-status {
      display: none;
    }
    h1 {
      font-size: 24px;
    }
    .form-actions {
      flex-direction: column-reverse;
    }
    .form-actions .el-button {
      width: 100%;
      margin-left: 0;
    }
  }
</style>
