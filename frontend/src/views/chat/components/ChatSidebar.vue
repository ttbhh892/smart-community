<template>
  <aside class="sidebar">
    <div class="sidebar-title"
      ><strong>历史会话</strong><span>{{ topics.length }} 条</span></div
    >
    <el-button class="add-topic-btn" type="primary" @click="addTopic">＋ 新建会话</el-button>
    <ul v-if="topics.length">
      <li
        v-for="topic in topics"
        :key="topic.id"
        :class="{ active: topic.id === activeTopicId }"
        @click="selectTopic(topic)"
      >
        <div class="topic-icon">◌</div>
        <span class="topic-name">{{ topic.name }}</span>
        <el-button class="delete-topic-btn" link @click.stop="deleteTopic(topic.id)">×</el-button>
      </li>
    </ul>
    <el-empty v-else :image-size="54" description="暂无历史会话" />
  </aside>
</template>

<script lang="ts">
  import { defineComponent, ref, onMounted } from 'vue';
  import { useUserStore } from '@/store/modules/user';

  export default defineComponent({
    name: 'Sidebar',
    props: {
      userId: {
        type: Number,
        required: true,
      },
      activeTopicId: { type: Number, default: 0 },
    },
    emits: ['topicSelected'],
    setup(props, { emit }) {
      const userStore = useUserStore();
      const topics = ref<{ id: number; name: string }[]>([]);

      // 页面加载时加载话题
      onMounted(() => {
        //console.log(baseUrl.value);
        updateTopic();
      });
      const baseUrl = ref(import.meta.env.VITE_BASE_API_URL);
      if (baseUrl.value.endsWith(':8080')) {
        baseUrl.value = baseUrl.value.slice(0, -5); // 删除最后 5 个字符（":8080" 的长度）
      }
      // 更新话题列表
      const updateTopic = () => {
        fetch(baseUrl.value + `:8080/api/ai-assistant/topics/${props.userId}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            satoken: userStore.token || '',
          },
        })
          .then((response) => response.json())
          .then((data) => {
            topics.value = [];
            data.forEach((element) => {
              const mid = {
                id: element.id,
                name: element.topicName,
              };
              topics.value.push(mid);
            });
          });
      };

      // 选择话题
      const selectTopic = (topic: { id: number; name: string }) => {
        emit('topicSelected', topic);
      };

      // 新增话题
      const addTopic = () => {
        const now = new Date();
        const timeString = now.toLocaleString();
        const params = new URLSearchParams({
          userId: props.userId.toString(),
          topicName: `话题${timeString}`,
        });

        fetch(baseUrl.value + `:8080/api/ai-assistant/newTopic?${params}`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            satoken: userStore.token || '',
          },
        }).then(async (response) => {
          if (!response.ok) return;
          const created = await response.json();
          await updateTopic();
          emit('topicSelected', { id: created.id, name: created.topicName });
        });
      };

      // 删除话题
      const deleteTopic = (id: number) => {
        const params = new URLSearchParams({ userId: props.userId.toString() });
        fetch(baseUrl.value + `:8080/api/ai-assistant/deleteTopic/${id}?${params}`, {
          method: 'DELETE',
          headers: {
            'Content-Type': 'application/json',
            satoken: userStore.token || '',
          },
        }).then(() => {
          updateTopic();
        });
      };

      return {
        topics,
        selectTopic,
        addTopic,
        deleteTopic,
      };
    },
  });
</script>

<style scoped>
  .sidebar {
    flex: none;
    width: 280px;
    padding: 18px 14px;
    overflow-y: auto;
    border-right: 1px solid #e8ecf2;
    background: #f8fafc;
  }
  .sidebar-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 4px 14px;
    color: #344054;
  }
  .sidebar-title span {
    color: #98a2b3;
    font-size: 12px;
    font-weight: 400;
  }
  .add-topic-btn {
    width: 100%;
    margin-bottom: 14px;
    border-radius: 9px;
  }
  ul {
    margin: 0;
    padding: 0;
    list-style: none;
  }
  li {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 5px;
    padding: 10px 8px;
    border: 1px solid transparent;
    border-radius: 9px;
    color: #5d6878;
    cursor: pointer;
    transition: all 0.18s;
  }
  li:hover {
    background: #fff;
  }
  li.active {
    border-color: #d5e6ff;
    background: #eaf3ff;
    color: #2878e8;
  }
  .topic-icon {
    display: flex;
    flex: none;
    align-items: center;
    justify-content: center;
    width: 24px;
    height: 24px;
    border-radius: 7px;
    background: #eef1f5;
  }
  li.active .topic-icon {
    background: #d7e8ff;
  }
  .topic-name {
    flex: 1;
    overflow: hidden;
    font-size: 13px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  .delete-topic-btn {
    opacity: 0;
    color: #98a2b3;
    font-size: 18px;
  }
  li:hover .delete-topic-btn {
    opacity: 1;
  }
  @media (max-width: 768px) {
    .sidebar {
      position: absolute;
      z-index: 10;
      width: 260px;
      height: calc(100% - 110px);
      box-shadow: 8px 0 20px rgb(31 41 55 / 10%);
    }
  }
</style>
