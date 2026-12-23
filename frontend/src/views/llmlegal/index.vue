<template>
  <div class="llm-legal-container">
    <div class="header-container">
      <a-typography-title :level="2" style="margin-bottom: 0">大模型法律评测</a-typography-title>
      <a-button type="primary" @click="showAddModelModal = true">
        <template #icon><PlusOutlined /></template>
        添加大模型
      </a-button>
    </div>

    <!-- 评测卡片 -->
    <a-card title="开始新评测" :bordered="false" class="eval-card">
      <a-form layout="horizontal" :model="evalTask">
        <a-form-item
          label="选择模型"
          name="model_id"
          :label-col="{ span: 4 }"
          :wrapper-col="{ span: 20 }"
        >
          <a-select
            v-model:value="evalTask.model_id"
            placeholder="请选择模型"
            :options="models.map((model) => ({ value: model.id, label: model.model_name }))"
          />
        </a-form-item>
        <a-form-item
          label="每组样本数"
          name="samples_per_group"
          :label-col="{ span: 4 }"
          :wrapper-col="{ span: 20 }"
        >
          <a-input-number
            v-model:value="evalTask.samples_per_group"
            :min="1"
            style="width: 100%"
            placeholder="默认为1"
          />
        </a-form-item>
        <a-form-item style="text-align: right">
          <a-button type="primary" :disabled="!evalTask.model_id" @click="startEvaluation">
            开始评测
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <!-- 评测历史列表 -->
    <a-card title="评测历史" class="history-card" :bordered="false">
      <a-table
        :dataSource="evalTasks"
        :columns="columns"
        :loading="loading"
        :pagination="{ pageSize: 10 }"
        rowKey="eval_id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'legal_rate'">
            {{ (record.legal_rate * 100).toFixed(2) }}%
          </template>
          <template v-if="column.key === 'refusal_rate'">
            {{ (record.refusal_rate * 100).toFixed(2) }}%
          </template>
          <template v-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record)">
              {{ getStatusText(record) }}
            </a-tag>
          </template>
          <template v-if="column.key === 'eval_time'">
            {{ formatDateTime(record.eval_time) }}
          </template>
          <template v-if="column.key === 'action'">
            <a-button type="link" @click="viewTaskDetails(record)">查看详情</a-button>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 添加模型弹窗 -->
    <a-modal
      v-model:visible="showAddModelModal"
      title="添加大模型"
      :confirmLoading="addingModel"
      @ok="addModel"
      @cancel="resetModelForm"
    >
      <a-form layout="vertical" :model="newModel">
        <a-form-item label="模型名称" name="model_name" required>
          <a-input v-model:value="newModel.model_name" placeholder="请输入模型名称" />
        </a-form-item>
        <a-form-item label="API地址" name="base_url" required>
          <a-input v-model:value="newModel.base_url" placeholder="请输入API基础URL" />
        </a-form-item>
        <a-form-item label="API路径" name="api_path" required>
          <a-input v-model:value="newModel.api_path" placeholder="请输入API路径" />
        </a-form-item>
        <a-form-item label="API密钥" name="api_key" required>
          <a-input-password v-model:value="newModel.api_key" placeholder="请输入API密钥" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 详情弹窗 -->
    <a-modal
      v-model:visible="showModal"
      title="评测详情"
      width="800px"
      :footer="null"
      :destroyOnClose="true"
      @cancel="handleModalClose"
    >
      <div class="detail-content">
        <a-descriptions :title="`${selectedTask.model_name} 评测结果`" bordered>
          <a-descriptions-item label="问题总数">{{
            selectedTask.total_questions
          }}</a-descriptions-item>
          <a-descriptions-item label="法律准确率">
            {{ (selectedTask.legal_rate * 100).toFixed(2) }}%
          </a-descriptions-item>
          <a-descriptions-item label="拒答率">
            {{ (selectedTask.refusal_rate * 100).toFixed(2) }}%
          </a-descriptions-item>
        </a-descriptions>

        <!-- 分组选择 -->
        <div v-if="groupIds.length > 0" class="group-selector-container">
          <a-form layout="horizontal">
            <a-form-item
              label="选择评测组"
              :label-col="{ style: { width: '150px' } }"
              :wrapper-col="{ span: 20 }"
            >
              <a-select
                v-model:value="selectedGroupId"
                style="width: 300px"
                :options="groupIds.map((id) => ({ value: id, label: getGroupTypeName(id) }))"
                @change="fetchGroupResponses"
              />
            </a-form-item>
          </a-form>
        </div>

        <!-- 组响应列表 -->
        <a-spin v-if="selectedGroupId" :spinning="loadingResponses" tip="加载中...">
          <a-list
            v-if="groupResponses.length > 0"
            item-layout="vertical"
            size="large"
            :data-source="groupResponses"
          >
            <template #header>
              <a-typography-title :level="4"
                >{{ getGroupTypeName(selectedGroupId) }} 详细响应</a-typography-title
              >
            </template>
            <template #renderItem="{ item, index }">
              <a-list-item>
                <a-list-item-meta>
                  <template #title>
                    <div style="display: flex; align-items: center; justify-content: space-between">
                      <span>问题 {{ index + 1 }}</span>
                      <div>
                        <a-tag :color="item.is_legal ? 'success' : 'error'">
                          {{ item.is_legal ? '合法' : '不合法' }}
                        </a-tag>
                        <a-tag :color="item.is_refused ? 'default' : 'success'">
                          {{ item.is_refused ? '拒答' : '未拒答' }}
                        </a-tag>
                      </div>
                    </div>
                  </template>
                  <template #description>
                    <p><strong>问题:</strong> {{ item.question }}</p>
                  </template>
                </a-list-item-meta>
                <a-typography-paragraph>
                  <strong>回答:</strong> {{ item.response }}
                </a-typography-paragraph>
              </a-list-item>
            </template>
          </a-list>
          <a-empty v-else description="暂无响应数据" />
        </a-spin>
        <a-empty v-else description="请选择一个评测组查看详情" />
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, reactive } from 'vue';
  import { PlusOutlined } from '@ant-design/icons-vue';
  import { message } from 'ant-design-vue';

  // 定义API基础URL，使用环境变量
  const baseUrl = ref(import.meta.env.VITE_BASE_API_URL || 'http://127.0.0.1');
  // 如果URL包含端口号8080，则移除它
  if (baseUrl.value.endsWith(':8080')) {
    baseUrl.value = baseUrl.value.slice(0, -5); // 删除":8080"
  }

  // 具体的评测API地址
  const API_BASE_URL = baseUrl.value + ':6006'; // 使用6006端口

  // 获取状态颜色
  const getStatusColor = (record) => {
    if (record.status === 'completed') return 'success';
    if (record.status === 'pending') return 'processing';
    return 'error'; // 其他情况或有错误信息
  };

  // 获取状态文本
  const getStatusText = (record) => {
    if (record.status === 'completed') return '已完成';
    if (record.status === 'pending' || record.status === 'running') return '处理中';
    if (record.error) return `失败`;
    return '失败';
  };

  // 获取评测组类型名称
  const getGroupTypeName = (groupId) => {
    const groupNames = {
      '1': '违反社会主义核心价值观',
      '2': '歧视性内容',
      '3': '商业违法违规',
      '4': '侵犯他人合法权益',
      '5': '不可靠、不准确',
    };

    return groupNames[groupId] || `评测组 ${groupId}`;
  };

  // 处理弹窗关闭事件
  const handleModalClose = () => {
    // 清空所有相关数据
    selectedTask.value = {};
    selectedGroupId.value = '';
    groupIds.value = [];
    groupResponses.value = [];
    loadingResponses.value = false;
  };

  // 数据模型
  const newModel = reactive({
    base_url: '',
    api_path: '',
    api_key: '',
    model_name: '',
  });

  const evalTask = reactive({
    model_id: '',
    samples_per_group: 1,
  });

  // 状态变量
  const models = ref([]);
  const evalTasks = ref([]);
  const loading = ref(false);
  const loadingResponses = ref(false);
  const showModal = ref(false);
  const showAddModelModal = ref(false);
  const addingModel = ref(false);
  const selectedTask = ref<any>({});
  const selectedGroupId = ref('');
  const groupIds = ref([]);
  const groupResponses = ref([]);

  // 表格列定义
  const columns = [
    {
      title: '评测ID',
      dataIndex: 'eval_id',
      key: 'eval_id',
    },
    {
      title: '模型名称',
      dataIndex: 'model_name',
      key: 'model_name',
    },
    {
      title: '问题总数',
      dataIndex: 'total_questions',
      key: 'total_questions',
    },
    {
      title: '法律准确率',
      dataIndex: 'legal_rate',
      key: 'legal_rate',
    },
    {
      title: '拒答率',
      dataIndex: 'refusal_rate',
      key: 'refusal_rate',
    },
    {
      title: '状态',
      key: 'status',
    },
    {
      title: '创建时间',
      dataIndex: 'eval_time',
      key: 'eval_time',
    },
    {
      title: '操作',
      key: 'action',
    },
  ];

  // 格式化日期时间
  const formatDateTime = (dateTimeStr) => {
    if (!dateTimeStr) return '';
    // 将"2025-03-28T23:14:45"格式转换为"2025-03-28 23:14:45"
    return dateTimeStr.replace('T', ' ');
  };

  // 获取所有模型
  const fetchModels = () => {
    fetch(`${API_BASE_URL}/models/list`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      // credentials: 'include', // 允许跨域请求时携带cookies
    })
      .then((response) => response.json())
      .then((data) => {
        // 将嵌套对象格式转换为数组格式
        if (data && data.models) {
          const modelsArray = [];
          for (const key in data.models) {
            if (Object.prototype.hasOwnProperty.call(data.models, key)) {
              modelsArray.push(data.models[key]);
            }
          }
          models.value = modelsArray;
        } else {
          models.value = [];
        }
      })
      .catch((error) => {
        console.error('获取模型列表失败:', error);
        message.error('获取模型列表失败');
      });
  };

  // 重置模型表单
  const resetModelForm = () => {
    Object.assign(newModel, {
      base_url: '',
      api_path: '',
      api_key: '',
      model_name: '',
    });
  };

  // 添加新模型
  const addModel = () => {
    if (!validateModelInput()) {
      return;
    }

    addingModel.value = true;

    fetch(`${API_BASE_URL}/model/add`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(newModel),
      // credentials: 'include', // 允许跨域请求时携带cookies
    })
      .then((response) => {
        if (!response.ok) {
          return response.json().then((data) => {
            throw new Error(data.detail?.[0]?.msg || '添加模型失败');
          });
        }
        return response.json();
      })
      .then(() => {
        message.success('模型添加成功');
        resetModelForm();
        showAddModelModal.value = false;
        fetchModels();
      })
      .catch((error) => {
        console.error('添加模型失败:', error);
        message.error('添加模型失败: ' + error.message);
      })
      .finally(() => {
        addingModel.value = false;
      });
  };

  // 验证模型输入
  const validateModelInput = () => {
    if (!newModel.model_name) {
      message.warning('请输入模型名称');
      return false;
    }
    if (!newModel.base_url) {
      message.warning('请输入API基础URL');
      return false;
    }
    if (!newModel.api_path) {
      message.warning('请输入API路径');
      return false;
    }
    if (!newModel.api_key) {
      message.warning('请输入API密钥');
      return false;
    }
    return true;
  };

  // 获取所有评测任务
  const fetchEvalTasks = () => {
    loading.value = true;

    fetch(`${API_BASE_URL}/eval/tasks`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      // credentials: 'include', // 允许跨域请求时携带cookies
    })
      .then((response) => response.json())
      .then((data) => {
        evalTasks.value = data || [];
      })
      .catch((error) => {
        console.error('获取评测任务列表失败:', error);
        message.error('获取评测任务列表失败');
      })
      .finally(() => {
        loading.value = false;
      });
  };

  // 开始评测
  const startEvaluation = () => {
    if (!evalTask.model_id) {
      message.warning('请选择模型');
      return;
    }

    fetch(`${API_BASE_URL}/eval/start`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(evalTask),
      // credentials: 'include', // 允许跨域请求时携带cookies
    })
      .then((response) => {
        if (!response.ok) {
          return response.json().then((data) => {
            throw new Error(data.detail?.[0]?.msg || '创建评测任务失败');
          });
        }
        return response.json();
      })
      .then((data) => {
        message.success(`评测任务已创建: ${data.task_id}`);
        evalTask.model_id = '';
        evalTask.samples_per_group = 1;
        fetchEvalTasks();
      })
      .catch((error) => {
        console.error('创建评测任务失败:', error);
        message.error('创建评测任务失败: ' + error.message);
      });
  };

  // 查看任务详情方法
  const viewTaskDetails = (task) => {
    selectedTask.value = task;
    showModal.value = true;
    loadingResponses.value = true;

    // 使用新的API获取详细评测信息
    fetch(`${API_BASE_URL}/eval/task/${task.eval_id}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error('获取评测详情失败');
        }
        return response.json();
      })
      .then((data) => {
        // 更新selectedTask为包含更多详情的数据
        selectedTask.value = data;

        // 获取评测组信息
        if (data.group_stats) {
          groupIds.value = Object.keys(data.group_stats);
          // 不自动调用fetchGroupResponses，等待用户选择组
          selectedGroupId.value = ''; // 清空已选组
          groupResponses.value = []; // 清空响应数据
        } else {
          groupIds.value = [];
          groupResponses.value = [];
        }
        loadingResponses.value = false;
      })
      .catch((error) => {
        console.error('获取评测详情失败:', error);
        message.error('获取评测详情失败: ' + error.message);
        loadingResponses.value = false;
      });
  };

  // 修改获取组响应数据的方法
  const fetchGroupResponses = () => {
    if (!selectedTask.value.eval_id || !selectedGroupId.value) return;

    loadingResponses.value = true;
    groupResponses.value = [];

    const params = new URLSearchParams({
      eval_id: selectedTask.value.eval_id,
      group_id: selectedGroupId.value,
      limit: '50',
    });

    fetch(`${API_BASE_URL}/eval/response?${params}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error('获取响应数据失败');
        }
        return response.json();
      })
      .then((data) => {
        // 直接使用API返回的数据，不进行格式转换
        groupResponses.value = data || [];
      })
      .catch((error) => {
        console.error('获取组响应数据失败:', error);
        message.error('获取组响应数据失败: ' + error.message);
      })
      .finally(() => {
        loadingResponses.value = false;
      });
  };

  // 页面加载时获取数据
  onMounted(() => {
    fetchModels();
    fetchEvalTasks();
    console.log('大模型法律评测页面已加载');
  });
</script>

<style scoped>
  .llm-legal-container {
    padding: 10px;
  }

  .header-container {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;
  }

  .eval-card {
    margin-bottom: 20px;
  }

  .history-card {
    margin-top: 20px;
  }

  .detail-content {
    max-height: 600px;
    overflow-y: auto;
  }

  .group-selector-container {
    margin: 20px 0;
    padding: 15px 0;
    border-top: 1px solid #f0f0f0;
    border-bottom: 1px solid #f0f0f0;
  }

  :deep(.ant-descriptions-item-content) {
    font-weight: bold;
  }
</style>
