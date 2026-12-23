<template>
  <div class="postback-container">
    <h2>回传事件</h2>

    <!-- 新增表单 -->
    <form class="event-form" @submit.prevent="addEvent">
      <div class="form-row">
        <label> <input v-model="form.ack" type="checkbox" /> 已处理 </label>
      </div>
      <div class="form-row">
        <input v-model="form.eventType" placeholder="事件类型" required />
      </div>
      <div class="form-row">
        <input v-model="form.eventTimestamp" type="datetime-local" required placeholder="时间戳" />
      </div>
      <div class="form-row">
        <input v-model="form.taskId" placeholder="任务编号" required />
      </div>
      <div class="form-row">
        <input v-model="form.audioUrl" placeholder="音频地址" />
      </div>
      <div class="form-row">
        <input v-model="form.videoUrl" placeholder="视频地址" />
      </div>
      <button type="submit" :disabled="loading">新增事件</button>
    </form>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-tip">加载中...</div>

    <!-- 事件列表及分页 -->
    <template v-else>
      <table v-if="paginatedEvents.length" class="event-table">
        <thead>
          <tr>
            <th>已处理</th>
            <th>事件类型</th>
            <th>时间戳</th>
            <th>任务编号</th>
            <th>音频地址</th>
            <th>视频地址</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(evt, idx) in paginatedEvents" :key="idx">
            <td>{{ evt.ack ? '是' : '否' }}</td>
            <td>{{ evt.eventType }}</td>
            <td>{{ formatTimestamp(evt.eventTimestamp) }}</td>
            <td>{{ evt.taskId }}</td>
            <!-- 音频地址：有效则显示链接，点击新窗口打开 -->
            <td>
              <a
                v-if="isValidUrl(evt.audioUrl)"
                :href="evt.audioUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="media-link"
              >
                <!--                {{ evt.audioUrl }}-->
                播放音频
              </a>
              <span v-else>—</span>
            </td>
            <!-- 视频地址：有效则显示链接，点击新窗口打开 -->
            <td>
              <a
                v-if="isValidUrl(evt.videoUrl)"
                :href="evt.videoUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="media-link"
              >
                <!--                {{ evt.videoUrl }}-->
                播放视频
              </a>
              <span v-else>—</span>
            </td>
          </tr>
        </tbody>
      </table>
      <p v-else class="empty-tip">暂无回传事件，请新增。</p>

      <!-- 分页控件 -->
      <div v-if="totalPages > 1" class="pagination">
        <button :disabled="currentPage === 1" @click="currentPage = 1">首页</button>
        <button :disabled="currentPage === 1" @click="currentPage--">上一页</button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
        <button :disabled="currentPage === totalPages" @click="currentPage = totalPages"
          >尾页</button
        >
        <span class="total-info">共 {{ events.length }} 条</span>
      </div>
    </template>

    <!-- 错误提示 -->
    <div v-if="errorMsg" class="error-tip">{{ errorMsg }}</div>
  </div>
</template>

<script setup>
  import { ref, computed, onMounted } from 'vue';

  const BASE_URL = 'http://121.5.16.33:8080';
  const events = ref([]);
  const loading = ref(false);
  const errorMsg = ref('');

  const isValidUrl = (url) => {
    if (!url || typeof url !== 'string') return false;
    // 简单校验：以 http:// 或 https:// 开头
    return url.startsWith('http://') || url.startsWith('https://');
  };

  // 分页相关
  const currentPage = ref(1);
  const pageSize = ref(10); // 每页显示10条，可按需调整

  // 总页数
  const totalPages = computed(() => Math.ceil(events.value.length / pageSize.value));

  // 当前页数据
  const paginatedEvents = computed(() => {
    const start = (currentPage.value - 1) * pageSize.value;
    const end = start + pageSize.value;
    return events.value.slice(start, end);
  });

  // 获取当前本地日期时间（供 datetime-local 使用）
  const getLocalDateTime = () => {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    const hours = String(now.getHours()).padStart(2, '0');
    const minutes = String(now.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day}T${hours}:${minutes}`;
  };

  const form = ref({
    ack: false,
    eventType: '',
    eventTimestamp: getLocalDateTime(),
    taskId: '',
    audioUrl: '',
    videoUrl: '',
  });

  const formatTimestamp = (timestamp) => {
    if (!timestamp) return '—';
    // 直接将 ISO 字符串的 T 替换为空格，去掉 Z 后缀
    return timestamp.replace('T', ' ').replace('Z', '');
  };

  const fetchEvents = async () => {
    loading.value = true;
    errorMsg.value = '';
    try {
      const response = await fetch(`${BASE_URL}/Postback/list`);
      const result = await response.json();
      if (result.code === 200) {
        events.value = result.data || [];
        // 重置到第一页
        currentPage.value = 1;
      } else {
        errorMsg.value = result.message || '获取列表失败';
      }
    } catch (err) {
      errorMsg.value = '网络错误，请稍后重试';
      console.error('获取列表失败:', err);
    } finally {
      loading.value = false;
    }
  };

  const addEvent = async () => {
    if (!form.value.eventType || !form.value.eventTimestamp || !form.value.taskId) {
      alert('请填写必填字段：事件类型、时间戳、任务编号');
      return;
    }

    loading.value = true;
    errorMsg.value = '';
    try {
      const timestamp = form.value.eventTimestamp + ':00Z';

      const payload = {
        ack: form.value.ack,
        eventType: form.value.eventType,
        eventTimestamp: timestamp,
        taskId: form.value.taskId,
        audioUrl: form.value.audioUrl.trim() || null,
        videoUrl: form.value.videoUrl.trim() || null,
      };

      const response = await fetch(`${BASE_URL}/Postback/create`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      const result = await response.json();
      if (result.code === 200) {
        await fetchEvents(); // 刷新列表并自动重置到第一页
        form.value = {
          ack: false,
          eventType: '',
          eventTimestamp: getLocalDateTime(),
          taskId: '',
          audioUrl: '',
          videoUrl: '',
        };
      } else {
        alert(result.message || '新增失败');
      }
    } catch (err) {
      alert('网络错误，新增失败');
      console.error('新增失败:', err);
    } finally {
      loading.value = false;
    }
  };

  onMounted(() => {
    fetchEvents();
  });
</script>

<style scoped>
  .media-link {
    color: #1976d2;
    text-decoration: none;
    cursor: pointer;
  }

  .media-link:hover {
    text-decoration: underline;
  }

  .postback-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
    font-family: system-ui, sans-serif;
  }

  h2 {
    margin-bottom: 20px;
  }

  .event-form {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-end;
    margin-bottom: 30px;
    padding: 20px;
    border-radius: 8px;
    background: #f5f5f5;
    gap: 10px;
  }

  .form-row {
    display: flex;
    flex: 0 1 auto;
    flex-direction: column;
    min-width: 140px;
  }

  .form-row label {
    display: flex;
    align-items: center;
    margin-bottom: 4px;
    white-space: nowrap;
    cursor: pointer;
    gap: 6px;
  }

  .form-row input[type='checkbox'] {
    width: 18px;
    height: 18px;
  }

  .form-row input:not([type='checkbox']) {
    box-sizing: border-box;
    width: 100%;
    padding: 8px 10px;
    border: 1px solid #ccc;
    border-radius: 6px;
    font-size: 14px;
  }

  button {
    padding: 8px 24px;
    transition: background 0.2s;
    border: none;
    border-radius: 6px;
    background: #1976d2;
    color: white;
    font-size: 14px;
    white-space: nowrap;
    cursor: pointer;
  }

  button:hover:not(:disabled) {
    background: #1565c0;
  }

  button:disabled {
    background: #aaa;
    cursor: not-allowed;
  }

  .event-table {
    width: 100%;
    margin-bottom: 20px;
    border-collapse: collapse;
    background: white;
    box-shadow: 0 1px 3px rgb(0 0 0 / 10%);
  }

  .event-table th,
  .event-table td {
    padding: 12px 8px;
    border: 1px solid #ddd;
    text-align: left;
    vertical-align: top;
  }

  .event-table th {
    background: #fafafa;
    font-weight: 600;
  }

  .empty-tip {
    padding: 30px;
    color: #666;
    text-align: center;
  }

  .loading-tip {
    padding: 30px;
    color: #1976d2;
    text-align: center;
  }

  .error-tip {
    margin-top: 20px;
    padding: 12px;
    border-radius: 6px;
    background: #ffebee;
    color: #c62828;
    text-align: center;
  }

  /* 分页样式 */
  .pagination {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-top: 20px;
    gap: 8px;
  }

  .pagination button {
    padding: 6px 12px;
    border: 1px solid #ccc;
    border-radius: 4px;
    background: #f0f0f0;
    color: #333;
    cursor: pointer;
  }

  .pagination button:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }

  .pagination .page-info {
    margin: 0 10px;
    font-weight: 500;
  }

  .pagination .total-info {
    margin-left: 15px;
    color: #666;
    font-size: 14px;
  }
</style>
