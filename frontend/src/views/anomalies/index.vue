<template>
  <div class="container">
    <h2>📋 异常事件管理</h2>

    <!-- 新增/编辑卡片 -->
    <div class="form-card">
      <h3>{{ isEdit ? '✏️ 编辑事件' : '➕ 新增事件' }}</h3>
      <form class="form-grid" @submit.prevent="saveEvent">
        <div class="form-item">
          <label>事件编号</label>
          <input v-model="form.eventId" required :disabled="isEdit" />
        </div>
        <div class="form-item">
          <label>事件类型</label>
          <input v-model="form.eventType" required />
        </div>
        <div class="form-item">
          <label>处理状态</label>
          <select v-model="form.processStatus">
            <option :value="0">待处理</option>
            <option :value="1">处理中</option>
            <option :value="2">已解决</option>
            <option :value="3">失败</option>
          </select>
        </div>
        <div class="form-item">
          <label>时间戳</label>
          <input v-model="form.eventTimestamp" type="datetime-local" required />
        </div>
        <div class="form-item">
          <label>图片</label>
          <div class="image-upload-wrapper">
            <!-- 隐藏的 file input -->
            <input
              ref="fileInput"
              type="file"
              accept="image/*"
              style="display: none"
              @change="handleFileUpload"
            />
            <!-- 无图时显示按钮 -->
            <button
              v-if="!form.imageData"
              type="button"
              class="btn btn-upload"
              @click="$refs.fileInput.click()"
            >
              📷 选择图片
            </button>
            <!-- 有图时显示预览+删除 -->
            <div v-else class="preview-wrapper">
              <img
                :src="form.imageData"
                alt="预览"
                class="preview-img"
                @click="openImageViewer(form.imageData)"
              />
              <button type="button" class="btn-delete-img" @click="removeImage">✕</button>
            </div>
          </div>
        </div>
        <div class="form-item full-width">
          <label>事件背景</label>
          <textarea v-model="form.eventBackground" rows="2" />
        </div>
        <div class="form-item full-width">
          <label>事件分析</label>
          <textarea v-model="form.eventAnalysis" rows="2" />
        </div>
        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? '更新' : '添加' }}</button
          >&nbsp;&nbsp;&nbsp;
          <button type="button" class="btn btn-secondary" @click="resetForm">取消</button>
        </div>
      </form>
    </div>

    <!-- 数据表格 -->
    <div class="table-wrapper">
      <div class="table-header">
        <h3>📊 全部数据（共 {{ events.length }} 条）</h3>
        <button class="btn btn-refresh" @click="fetchEvents">🔄 刷新</button>
      </div>
      <table class="styled-table">
        <thead>
          <tr>
            <th>事件编号</th>
            <th>事件类型</th>
            <th>处理状态</th>
            <th>时间戳</th>
            <th>图片</th>
            <th>事件背景</th>
            <th>事件分析</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="ev in events" :key="ev.eventId">
            <td
              ><strong>{{ ev.eventId }}</strong></td
            >
            <td>{{ ev.eventType }}</td>
            <td>
              <span class="status-badge" :class="statusClass(ev.processStatus)">
                {{ statusMap[ev.processStatus] }}
              </span>
            </td>
            <td>{{ ev.eventTimestamp }}</td>
            <td>
              <img
                v-if="ev.imageData"
                :src="'data:image/jpeg;base64,' + ev.imageData"
                alt="图片"
                class="table-img"
                @click="openImageViewer('data:image/jpeg;base64,' + ev.imageData)"
              />
              <span v-else class="no-img">无</span>
            </td>
            <td>
              <div v-if="!expandedBackground[ev.eventId]">
                <span>{{
                  ev.eventBackground && ev.eventBackground.length > 50
                    ? ev.eventBackground.slice(0, 50) + '...'
                    : ev.eventBackground
                }}</span>
                <span
                  v-if="ev.eventBackground && ev.eventBackground.length > 50"
                  class="expand-link"
                  @click="toggleBackground(ev.eventId)"
                  >展开</span
                >
              </div>
              <div v-else>
                <span>{{ ev.eventBackground }}</span>
                <span class="expand-link" @click="toggleBackground(ev.eventId)">收起</span>
              </div>
            </td>
            <td>
              <div v-if="!expandedAnalysis[ev.eventId]">
                <span>{{
                  ev.eventAnalysis && ev.eventAnalysis.length > 50
                    ? ev.eventAnalysis.slice(0, 50) + '...'
                    : ev.eventAnalysis
                }}</span>
                <span
                  v-if="ev.eventAnalysis && ev.eventAnalysis.length > 50"
                  class="expand-link"
                  @click="toggleAnalysis(ev.eventId)"
                  >展开</span
                >
              </div>
              <div v-else>
                <span>{{ ev.eventAnalysis }}</span>
                <span class="expand-link" @click="toggleAnalysis(ev.eventId)">收起</span>
              </div>
            </td>
            <td>
              <button class="btn btn-edit" @click="editEvent(ev)">编辑</button>&nbsp;&nbsp;&nbsp;
              <button class="btn btn-delete" @click="deleteEvent(ev.eventId)">删除</button
              >&nbsp;&nbsp;&nbsp;
              <button class="btn btn-decision" @click="goToDecision(ev)">决策</button>
            </td>
          </tr>
          <tr v-if="events.length === 0 && !loading">
            <td colspan="8" style="padding: 20px; color: #999; text-align: center">暂无数据</td>
          </tr>
          <tr v-if="loading">
            <td colspan="8" style="padding: 20px; color: #999; text-align: center">加载中...</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 图片放大查看器（遮罩层） -->
    <div v-if="showViewer" class="image-viewer" @click="closeImageViewer">
      <img :src="viewerImage" alt="放大预览" class="viewer-image" @click.stop />
      <button class="viewer-close" @click="closeImageViewer">✕</button>
    </div>
  </div>
</template>

<script>
  import axios from 'axios';
  import { useUserStore } from '@/store/modules/user';

  const anomalyClient = axios.create({
    baseURL: import.meta.env.VITE_BASE_API_URL,
    timeout: 10000,
  });

  anomalyClient.interceptors.request.use((config) => {
    const token = useUserStore().token;
    if (token && config.headers) {
      config.headers.satoken = token;
    }
    return config;
  });

  export default {
    data() {
      return {
        events: [],
        expandedAnalysis: {},
        expandedBackground: {},
        form: {
          eventId: '',
          eventType: '',
          processStatus: 0,
          eventTimestamp: '',
          imageData: null,
          eventAnalysis: '',
          eventBackground: '',
        },
        isEdit: false,
        editingId: null,
        statusMap: { 0: '待处理', 1: '处理中', 2: '已解决', 3: '失败' },
        showViewer: false,
        viewerImage: '',
        loading: false,
        imageFile: null,
      };
    },
    mounted() {
      this.fetchEvents();
    },
    methods: {
      statusClass(status) {
        return (
          {
            0: 'status-pending',
            1: 'status-processing',
            2: 'status-resolved',
            3: 'status-failed',
          }[status] || ''
        );
      },

      toggleAnalysis(eventId) {
        this.expandedAnalysis[eventId] = !this.expandedAnalysis[eventId];
      },

      toggleBackground(eventId) {
        this.expandedBackground[eventId] = !this.expandedBackground[eventId];
      },

      base64ToFile(dataUrl, fileName = 'image.jpg') {
        const arr = dataUrl.split(',');
        const mimeMatch = arr[0].match(/:(.*?);/);
        const mimeType = mimeMatch ? mimeMatch[1] : 'image/jpeg';
        const rawBase64 = arr[1];
        const binaryString = atob(rawBase64);
        const len = binaryString.length;
        const bytes = new Uint8Array(len);
        for (let i = 0; i < len; i++) {
          bytes[i] = binaryString.charCodeAt(i);
        }
        return new File([bytes], fileName, { type: mimeType });
      },

      async fetchEvents() {
        this.loading = true;
        try {
          const response = await anomalyClient.get('/anomaly/list');
          if (response.data.code === 200) {
            this.events = (response.data.data || []).sort((a, b) => {
              return new Date(a.eventTimestamp) - new Date(b.eventTimestamp);
            });
          } else {
            alert(response.data.message || '获取数据失败');
          }
        } catch (error) {
          console.error('获取数据失败:', error);
          alert('网络错误，请稍后重试');
        } finally {
          this.loading = false;
        }
      },

      async saveEvent() {
        if (!this.form.eventId || !this.form.eventType || !this.form.eventTimestamp) {
          alert('请填写必填项（编号、类型、时间戳）');
          return;
        }

        try {
          let response;
          if (this.isEdit) {
            const formData = new FormData();
            const anomalyData = {
              eventId: this.form.eventId,
              eventType: this.form.eventType,
              processStatus: this.form.processStatus,
              eventTimestamp: this.form.eventTimestamp,
              eventAnalysis: this.form.eventAnalysis,
              eventBackground: this.form.eventBackground,
            };
            if (this.form.imageData === null) {
              anomalyData.imageData = '';
            }
            formData.append(
              'anomaly',
              new Blob([JSON.stringify(anomalyData)], { type: 'application/json' }),
            );
            if (this.imageFile) {
              formData.append('image', this.imageFile);
            }

            response = await anomalyClient.put('/anomaly/update', formData, {
              headers: { 'Content-Type': 'multipart/form-data' },
            });
          } else {
            const formData = new FormData();
            const anomalyData = {
              eventId: this.form.eventId,
              eventType: this.form.eventType,
              processStatus: this.form.processStatus,
              eventTimestamp: this.form.eventTimestamp,
              eventAnalysis: this.form.eventAnalysis,
              eventBackground: this.form.eventBackground,
            };
            formData.append(
              'anomaly',
              new Blob([JSON.stringify(anomalyData)], { type: 'application/json' }),
            );
            if (this.imageFile) {
              formData.append('image', this.imageFile);
            }

            response = await anomalyClient.post('/anomaly/add', formData, {
              headers: { 'Content-Type': 'multipart/form-data' },
            });
          }

          if (response.data.code === 200) {
            alert(response.data.message || '操作成功');
            this.resetForm();
            this.fetchEvents();
          } else {
            alert(response.data.message || '操作失败');
          }
        } catch (error) {
          console.error('保存失败:', error);
          alert('网络错误，请稍后重试');
        }
      },

      editEvent(ev) {
        this.isEdit = true;
        this.editingId = ev.eventId;
        // 将后端数据回填到表单
        this.form = {
          eventId: ev.eventId,
          eventType: ev.eventType,
          processStatus: ev.processStatus,
          eventTimestamp: ev.eventTimestamp,
          imageData: ev.imageData ? 'data:image/jpeg;base64,' + ev.imageData : null,
          eventAnalysis: ev.eventAnalysis,
          eventBackground: ev.eventBackground,
        };

        // ★ 关键改动：如果存在图片，将其转为 File 并赋值给 imageFile
        if (this.form.imageData) {
          // 从后端拿到的 ev.imageData 是纯 Base64（不含前缀），我们预览时已拼接前缀，但生成 File 时需要完整 DataURL
          const fullDataUrl = 'data:image/jpeg;base64,' + ev.imageData;
          // this.imageFile = this.base64ToFile(fullDataUrl, ev.eventId + '.jpg');
          this.imageFile = this.base64ToFile(fullDataUrl);
        } else {
          this.imageFile = null;
        }

        // 清空文件选择框
        if (this.$refs.fileInput) {
          this.$refs.fileInput.value = '';
        }
      },

      async deleteEvent(id) {
        if (!confirm(`确定要删除事件 ${id} 吗？`)) return;

        try {
          const response = await anomalyClient.delete('/anomaly/delete', {
            data: { eventId: id },
          });
          if (response.data.code === 200) {
            alert('删除成功');
            if (this.editingId === id) {
              this.resetForm();
            }
            this.fetchEvents();
          } else {
            alert(response.data.message || '删除失败');
          }
        } catch (error) {
          console.error('删除失败:', error);
          alert('网络错误，请稍后重试');
        }
      },

      goToDecision(ev) {
        // 排除 eventId 和 processStatus，其余全部打包（包括 imageData）
        const decisionData = { ...ev };
        delete decisionData.eventId;
        delete decisionData.processStatus;
        this.$router.push({
          path: '/decision',
          state: { anomalyData: decisionData },
        });
      },

      handleFileUpload(e) {
        const file = e.target.files[0];
        if (!file) return;
        this.imageFile = file;
        const reader = new FileReader();
        reader.onload = (ev) => {
          this.form.imageData = ev.target.result;
        };
        reader.readAsDataURL(file);
      },

      removeImage() {
        this.form.imageData = null;
        this.imageFile = null;
        if (this.$refs.fileInput) {
          this.$refs.fileInput.value = '';
        }
      },

      openImageViewer(imageData) {
        this.viewerImage = imageData;
        this.showViewer = true;
        document.body.style.overflow = 'hidden';
      },

      closeImageViewer() {
        this.showViewer = false;
        this.viewerImage = '';
        document.body.style.overflow = '';
      },

      resetForm() {
        this.form = {
          eventId: '',
          eventType: '',
          processStatus: 0,
          eventTimestamp: '',
          imageData: null,
          eventAnalysis: '',
          eventBackground: '',
        };
        this.isEdit = false;
        this.editingId = null;
        this.imageFile = null;
        if (this.$refs.fileInput) {
          this.$refs.fileInput.value = '';
        }
      },
    },
  };
</script>

<style scoped>
  @keyframes fade-in {
    from {
      opacity: 0;
    }

    to {
      opacity: 1;
    }
  }

  @keyframes zoom-in {
    from {
      transform: scale(0.8);
      opacity: 0;
    }

    to {
      transform: scale(1);
      opacity: 1;
    }
  }

  @media (max-width: 768px) {
    .form-grid {
      grid-template-columns: 1fr;
      gap: 10px;
    }

    .form-actions {
      flex-wrap: wrap;
    }

    .styled-table {
      font-size: 0.85rem;
    }

    .styled-table th,
    .styled-table td {
      padding: 8px 6px;
    }

    .status-badge {
      min-width: 50px;
      padding: 2px 10px;
      font-size: 0.7rem;
    }

    .btn {
      padding: 6px 12px;
      font-size: 0.8rem;
    }

    .viewer-close {
      top: 15px;
      right: 15px;
      width: 36px;
      height: 36px;
      font-size: 22px;
    }
  }

  .container {
    max-width: 1200px;
    margin: 30px auto;
    padding: 0 20px;
    color: #2c3e50;
    font-family: 'Segoe UI', Roboto, system-ui, sans-serif;
  }

  h2 {
    display: inline-block;
    margin-top: 0;
    padding-bottom: 10px;
    border-bottom: 3px solid #4a90d9;
    font-weight: 600;
  }

  .form-card {
    margin-bottom: 30px;
    padding: 20px 25px;
    border-radius: 12px;
    background: #fff;
    box-shadow: 0 4px 12px rgb(0 0 0 / 8%);
  }

  .form-card h3 {
    margin-top: 0;
    margin-bottom: 16px;
    color: #1a2b3c;
    font-weight: 500;
  }

  .form-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px 25px;
  }

  .form-item {
    display: flex;
    flex-direction: column;
  }

  .form-item.full-width {
    grid-column: 1 / -1;
  }

  .form-item label {
    margin-bottom: 4px;
    color: #4a5b6e;
    font-size: 0.9rem;
    font-weight: 500;
  }

  .form-item input,
  .form-item select,
  .form-item textarea {
    padding: 8px 12px;
    border: 1px solid #d0d7de;
    border-radius: 6px;
    background: #fafbfc;
    font-size: 0.95rem;
  }

  .form-item input:focus,
  .form-item select:focus,
  .form-item textarea:focus {
    border-color: #4a90d9;
    outline: none;
    box-shadow: 0 0 0 3px rgb(74 144 217 / 15%);
  }

  .form-item textarea {
    resize: vertical;
  }

  /* 图片上传按钮 */
  .btn-upload {
    padding: 8px 20px;
    transition:
      background 0.2s,
      border-color 0.2s;
    border: 1px dashed #adb5bd;
    border-radius: 6px;
    background: #f8f9fa;
    color: #2c3e50;
    font-size: 0.95rem;
    cursor: pointer;
  }

  .btn-upload:hover {
    border-color: #4a90d9;
    background: #e9ecef;
  }

  /* ========== 图片预览 ========== */
  .preview-wrapper {
    display: inline-block;
    position: relative;
    margin-top: 4px; /* 与按钮对齐 */
  }

  .preview-container {
    display: inline-block;
    position: relative;
  }

  .preview-img {
    display: block;
    max-width: 120px;
    max-height: 120px;
    transition:
      transform 0.2s,
      box-shadow 0.2s;
    border: 1px solid #e1e5ea;
    border-radius: 6px;
    cursor: pointer;
  }

  .preview-img:hover {
    transform: scale(1.03);
    box-shadow: 0 2px 10px rgb(0 0 0 / 15%);
  }

  .btn-delete-img {
    display: flex;
    position: absolute;
    top: -8px;
    right: -8px;
    align-items: center;
    justify-content: center;
    width: 24px;
    height: 24px;
    padding: 0;
    transition:
      background 0.2s,
      transform 0.2s;
    border: none;
    border-radius: 50%;
    background: #dc3545;
    color: white;
    font-size: 14px;
    font-weight: bold;
    line-height: 1;
    cursor: pointer;
  }

  .btn-delete-img:hover {
    transform: scale(1.1);
    background: #c82333;
  }

  /* ========== 按钮通用 ========== */
  .btn {
    padding: 8px 18px;
    transition:
      background 0.15s,
      transform 0.1s,
      box-shadow 0.15s;
    border: none;
    border-radius: 6px;
    font-size: 0.9rem;
    font-weight: 500;
    cursor: pointer;
  }

  .btn:active {
    transform: scale(0.97);
  }

  .btn-primary {
    background: #4a90d9;
    color: white;
  }

  .btn-primary:hover {
    background: #3a7bc8;
    box-shadow: 0 2px 8px rgb(74 144 217 / 30%);
  }

  .btn-secondary {
    background: #e1e5ea;
    color: #2c3e50;
  }

  .btn-secondary:hover {
    background: #d0d5dd;
  }

  .btn-edit {
    padding: 5px 14px;
    background: #28a745;
    color: white;
  }

  .btn-edit:hover {
    background: #1f8b3a;
    box-shadow: 0 2px 6px rgb(40 167 69 / 30%);
  }

  .btn-delete {
    padding: 5px 14px;
    background: #dc3545;
    color: white;
  }

  .btn-delete:hover {
    background: #c82333;
    box-shadow: 0 2px 6px rgb(220 53 69 / 30%);
  }

  .btn-decision {
    padding: 5px 14px;
    background: #6f42c1;
    color: white;
  }

  .btn-decision:hover {
    background: #5a32a3;
    box-shadow: 0 2px 6px rgb(111 66 193 / 30%);
  }

  .btn-refresh {
    padding: 5px 14px;
    background: #17a2b8;
    color: white;
    font-size: 0.85rem;
  }

  .btn-refresh:hover {
    background: #138496;
    box-shadow: 0 2px 6px rgb(23 162 184 / 30%);
  }

  /* ========== 表格区域 ========== */
  .table-wrapper {
    padding: 6px 0 10px;
    overflow-x: auto;
    border-radius: 12px;
    background: #fff;
    box-shadow: 0 4px 12px rgb(0 0 0 / 6%);
  }

  .table-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 20px 0;
  }

  .table-header h3 {
    margin: 0 0 8px;
    color: #1a2b3c;
    font-weight: 500;
  }

  .styled-table {
    width: 100%;
    border-collapse: collapse;
    font-size: 0.95rem;
  }

  .styled-table thead tr {
    border-bottom: 2px solid #d0d7de;
    background: linear-gradient(135deg, #f0f4f9, #e6ecf3);
  }

  .styled-table th {
    padding: 14px 12px;
    color: #1a2b3c;
    font-weight: 600;
    letter-spacing: 0.3px;
    text-align: left;
    white-space: nowrap;
  }

  .styled-table td {
    padding: 12px;
    border-bottom: 1px solid #f0f2f5;
    vertical-align: middle;
  }

  .styled-table tbody tr {
    transition: background 0.15s;
  }

  .styled-table tbody tr:hover {
    background: #f8fafc;
  }

  .styled-table tbody tr:nth-child(even) {
    background: #fafcfe;
  }

  .styled-table tbody tr:nth-child(even):hover {
    background: #f4f8ff;
  }

  .status-badge {
    display: inline-block;
    min-width: 60px;
    padding: 4px 14px;
    border-radius: 20px;
    font-size: 0.8rem;
    font-weight: 600;
    letter-spacing: 0.3px;
    text-align: center;
  }

  .status-pending {
    background: #ffe8e8;
    color: #b33636;
  }

  .status-processing {
    background: #fff3d6;
    color: #b87a1a;
  }

  .status-resolved {
    background: #e3f5e8;
    color: #1f7b3a;
  }

  .status-failed {
    background: #f0e6e6;
    color: #8a3a3a;
  }

  .table-img {
    max-width: 60px;
    max-height: 60px;
    transition:
      transform 0.2s,
      box-shadow 0.2s;
    border: 1px solid #e1e5ea;
    border-radius: 6px;
    cursor: pointer;
    object-fit: cover;
  }

  .table-img:hover {
    transform: scale(1.05);
    box-shadow: 0 2px 10px rgb(0 0 0 / 15%);
  }

  .no-img {
    color: #b0b8c4;
    font-size: 0.85rem;
  }

  .analysis-text {
    max-width: 180px;
    overflow: hidden;
    color: #3d4e62;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .image-viewer {
    display: flex;
    position: fixed;
    z-index: 9999;
    top: 0;
    left: 0;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    animation: fade-in 0.25s ease;
    background: rgb(0 0 0 / 85%);
  }

  .viewer-image {
    max-width: 90%;
    max-height: 90%;
    animation: zoom-in 0.3s ease;
    border-radius: 8px;
    box-shadow: 0 8px 40px rgb(0 0 0 / 50%);
  }

  .viewer-close {
    display: flex;
    position: absolute;
    top: 25px;
    right: 35px;
    align-items: center;
    justify-content: center;
    width: 45px;
    height: 45px;
    transition:
      background 0.2s,
      transform 0.2s;
    border: none;
    border-radius: 50%;
    background: rgb(255 255 255 / 20%);
    color: white;
    font-size: 28px;
    font-weight: 300;
    line-height: 1;
    cursor: pointer;
  }

  .viewer-close:hover {
    transform: scale(1.1);
    background: rgb(255 255 255 / 30%);
  }

  .expand-link {
    margin-left: 6px;
    color: #4a90d9;
    font-size: 0.85rem;
    cursor: pointer;
    user-select: none;
  }

  .expand-link:hover {
    text-decoration: underline;
  }
</style>
