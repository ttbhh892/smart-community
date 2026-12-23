<template>
  <div class="chat-app">
    <header class="chat-header">
      <div class="assistant-brand">
        <div class="assistant-avatar">AI</div>
        <div>
          <div class="title-row">
            <h1>社区智能客服</h1>
            <span class="online-badge"><i />在线</span>
          </div>
          <p>为你解答房屋、报修、积分与社区互助问题</p>
        </div>
      </div>
      <el-button plain @click="toggleSidebar">{{
        showSidebar ? '收起记录' : '历史会话'
      }}</el-button>
    </header>
    <div class="topic-bar">
      <span>当前会话</span>
      <strong>{{ curTopicName || '尚未选择话题' }}</strong>
    </div>
    <div class="chat-container">
      <Transition name="sidebar-slide">
        <ChatSidebar
          v-if="showSidebar && currentUserId"
          :user-id="currentUserId"
          :active-topic-id="curtopicId"
          @topicSelected="handleTopicSelected"
        />
      </Transition>
      <div class="chat-content">
        <div class="messages">
          <div v-if="messages.length <= 1" class="welcome-panel">
            <div class="welcome-icon">✦</div>
            <h2>今天需要什么帮助？</h2>
            <p>你可以直接描述问题，也可以从常用问题开始。</p>
            <div class="quick-grid">
              <button v-for="item in quickQuestions" :key="item" @click="sendMessage(item, '')">
                {{ item }}<span>→</span>
              </button>
            </div>
          </div>
          <ChatMessage v-for="msg in messages" :key="msg.fakeId" :message="msg" />
          <div v-if="loading" class="thinking-row">
            <div class="thinking-avatar">AI</div>
            <div class="thinking-bubble"><i /><i /><i /><span>正在思考</span></div>
          </div>
        </div>
        <div class="input-container">
          <ChatInput :disabled="loading" @sendMessage="sendMessage" @sendImage="handleImage" />
          <p class="input-tip">AI 回答仅供参考，涉及紧急安全问题请直接联系物业或相关部门。</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
  import { defineComponent, ref, onMounted } from 'vue';
  import { ElMessage } from 'element-plus';
  import ChatMessage from './components/ChatMessage.vue';
  import ChatInput from './components/ChatInput.vue';
  import ChatSidebar from './components/ChatSidebar.vue';
  import { useUserStore } from '@/store/modules/user';
  export default defineComponent({
    components: { ChatMessage, ChatInput, ChatSidebar },
    setup() {
      const userStore = useUserStore();
      const currentUserId = userStore.userID;
      //console.log(import.meta.env.VITE_BASE_API_URL)
      const baseUrl = ref(import.meta.env.VITE_BASE_API_URL);
      if (baseUrl.value.endsWith(':8080')) {
        baseUrl.value = baseUrl.value.slice(0, -5); // 删除最后 5 个字符（":8080" 的长度）
      }
      //console.log(baseUrl.value)
      onMounted(() => {
        //console.log(baseUrl.value);
        topicInit();
      });
      const curTopicName = ref('');
      const messages = ref([
        {
          fakeId: 0,
          id: 1,
          text: '您好，我是社区智能客服。您可以咨询报修、积分、房屋绑定和社区互助等问题。',
          sender: 'bot',
          pic: '',
        },
      ]);
      const curId = ref(0);
      const loading = ref(false);
      const imageUrl = ref<string | null>(null);
      const showSidebar = ref(false);
      const curtopicId = ref(0);
      const quickQuestions = [
        '如何提交报修？',
        '怎么绑定我的房屋？',
        '积分可以兑换什么？',
        '如何发布邻里互助？',
      ];
      const createTopic = async () => {
        if (!currentUserId) {
          throw new Error('当前居民账号缺少 userID，请重新登录');
        }
        const topicName = '新会话 ' + new Date().toLocaleString('zh-CN', { hour12: false });
        const params = new URLSearchParams({
          userId: String(currentUserId),
          topicName,
        });
        const response = await fetch(baseUrl.value + ':8080/api/ai-assistant/newTopic?' + params, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            satoken: userStore.token || '',
          },
        });
        if (!response.ok) {
          throw new Error((await response.text()) || '创建会话失败');
        }
        const topic = await response.json();
        curtopicId.value = topic.id;
        curTopicName.value = topic.topicName;
        showSidebar.value = false;
      };
      const sendMessage = async (message: string, picurl: string) => {
        if (!currentUserId) {
          ElMessage.warning('当前居民账号缺少 userID，请重新登录');
          return;
        }
        if (!curtopicId.value) {
          try {
            await createTopic();
          } catch (error) {
            ElMessage.error(error instanceof Error ? error.message : '创建会话失败');
            return;
          }
        }
        messages.value.push({
          fakeId: curId.value++,
          id: Date.now(),
          text: message,
          sender: 'user',
          pic: picurl,
        });
        loading.value = true;

        try {
          const params = {
            userMessageContent: message,
            userImageContent: picurl,
          };
          const response = await fetch(
            baseUrl.value +
              `:8080/api/ai-assistant/process-message?topicId=${curtopicId.value}&userId=${currentUserId}`,
            {
              method: 'POST',
              headers: {
                'Content-Type': 'application/json',
                satoken: userStore.token || '',
              },
              body: JSON.stringify(params),
            },
          );
          if (response.ok) {
            const data_ = await response.text();
            messages.value.push({
              fakeId: curId.value++,
              id: Date.now() + 1,
              text: data_,
              sender: 'bot',
              pic: '',
            });
          } else {
            const errorText = await response.text();
            throw new Error(errorText || response.statusText);
          }
        } catch (error) {
          console.error('Error fetching assistant response:', error);
          ElMessage.error(
            error instanceof Error ? error.message : '智能客服暂时无法响应，请稍后重试',
          );
        } finally {
          loading.value = false;
        }
      };

      const handleImage = (url: string) => {
        if (imageUrl.value) {
          alert('只允许上传一张图片');
          return;
        }
        imageUrl.value = url;
      };

      const handleTopicSelected = (topic: { id: number; name: string }) => {
        curtopicId.value = topic.id;
        curTopicName.value = topic.name;
        const params = new URLSearchParams({
          offset: '0',
          limit: '50',
        });
        if (!currentUserId) {
          ElMessage.warning('当前居民账号缺少 userID，请重新登录');
          return;
        }
        params.set('userId', String(currentUserId));
        fetch(baseUrl.value + ':8080/api/ai-assistant/messages/' + topic.id + `?${params}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            satoken: userStore.token || '',
          },
        })
          .then((response) => response.json())
          .then((data) => {
            if (data.page.totalElements === 0) {
              messages.value = [
                {
                  fakeId: 0,
                  id: 1,
                  text: '您好，我是社区智能客服。请问有什么可以帮您？',
                  sender: 'bot',
                  pic: '',
                },
              ];
              curId.value = 1;
              return;
            }
            const messageList = data._embedded.userMessageDTOList;
            messages.value = [];
            curId.value = 0;
            messageList.reverse().forEach((element) => {
              const midq = {
                fakeId: curId.value++,
                id: element.id,
                text: element.contentText,
                sender: 'user',
                pic: element.contentImage,
              };
              const midAnswer = {
                fakeId: curId.value++,
                id: element.id,
                text: element.aiResponses[0],
                sender: 'bot',
                pic: '',
              };
              messages.value.push(midq);
              messages.value.push(midAnswer);
            });
          });
        toggleSidebar();
      };

      const toggleSidebar = () => {
        showSidebar.value = !showSidebar.value;
      };
      const topicInit = () => {
        if (!currentUserId) {
          ElMessage.warning('当前居民账号缺少 userID，请重新登录');
          return;
        }
        fetch(baseUrl.value + `:8080/api/ai-assistant/topics/${currentUserId}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            satoken: userStore.token || '',
          },
        })
          .then((response) => response.json())
          .then((data) => {
            if (!Array.isArray(data) || data.length === 0) {
              curTopicName.value = '尚未创建话题';
              showSidebar.value = true;
              return;
            }
            const mid = {
              id: data[0].id,
              name: data[0].topicName,
            };
            handleTopicSelected(mid);
          });
      };

      return {
        messages,
        sendMessage,
        loading,
        imageUrl,
        handleImage,
        handleTopicSelected,
        showSidebar,
        toggleSidebar,
        curTopicName,
        currentUserId,
        curtopicId,
        quickQuestions,
      };
    },
  });
</script>

<style scoped>
  .chat-app {
    display: flex;
    flex-direction: column;
    height: calc(100vh - 104px);
    min-height: 620px;
    margin: 16px;
    overflow: hidden;
    border: 1px solid #e4e7ed;
    border-radius: 16px;
    background: #fff;
    box-shadow: 0 8px 30px rgb(31 41 55 / 6%);
  }
  .chat-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 20px;
    padding: 18px 24px;
    border-bottom: 1px solid #edf0f5;
    background: linear-gradient(120deg, #fff 0%, #f5f9ff 100%);
  }
  .assistant-brand {
    display: flex;
    align-items: center;
    gap: 13px;
  }
  .assistant-avatar,
  .thinking-avatar {
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-weight: 700;
    background: linear-gradient(135deg, #409eff, #635bff);
  }
  .assistant-avatar {
    width: 44px;
    height: 44px;
    border-radius: 14px;
    box-shadow: 0 6px 16px rgb(64 158 255 / 25%);
  }
  .title-row {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  .title-row h1 {
    margin: 0;
    color: #1d2939;
    font-size: 19px;
  }
  .assistant-brand p {
    margin: 4px 0 0;
    color: #7b8798;
    font-size: 12px;
  }
  .online-badge {
    padding: 3px 8px;
    border-radius: 999px;
    background: #ebf9ef;
    color: #26944f;
    font-size: 11px;
  }
  .online-badge i {
    display: inline-block;
    width: 6px;
    height: 6px;
    margin-right: 5px;
    border-radius: 50%;
    background: #32b660;
  }
  .topic-bar {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 9px 24px;
    border-bottom: 1px solid #edf0f5;
    background: #fafbfc;
    font-size: 13px;
  }
  .topic-bar span {
    color: #98a2b3;
  }
  .topic-bar strong {
    color: #475467;
    font-weight: 500;
  }

  .chat-container {
    display: flex;
    flex: 1;
    overflow: hidden;
  }

  .chat-content {
    display: flex;
    flex: 1;
    flex-direction: column;
    min-width: 0;
    background: #fff;
  }

  .messages {
    flex: 1;
    padding: 24px max(24px, 6vw);
    overflow-y: auto;
    background: radial-gradient(circle at 50% 0%, #f5f9ff 0, #fafbfc 36%, #fafbfc 100%);
  }

  .input-container {
    padding: 14px max(20px, 6vw) 12px;
    border-top: 1px solid #edf0f5;
    background: #fff;
  }
  .input-tip {
    margin: 8px 0 0;
    color: #a0a8b5;
    font-size: 11px;
    text-align: center;
  }
  .welcome-panel {
    max-width: 680px;
    margin: 20px auto 28px;
    text-align: center;
  }
  .welcome-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 54px;
    height: 54px;
    margin: 0 auto 14px;
    border-radius: 18px;
    background: linear-gradient(135deg, #eaf3ff, #eeebff);
    color: #4b74e6;
    font-size: 25px;
  }
  .welcome-panel h2 {
    margin: 0 0 8px;
    color: #25324b;
    font-size: 22px;
  }
  .welcome-panel > p {
    margin: 0 0 20px;
    color: #8490a3;
    font-size: 13px;
  }
  .quick-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
  .quick-grid button {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 14px;
    border: 1px solid #e1e7f0;
    border-radius: 10px;
    background: rgb(255 255 255 / 82%);
    color: #475467;
    text-align: left;
    cursor: pointer;
    transition: all 0.2s;
  }
  .quick-grid button:hover {
    transform: translateY(-1px);
    border-color: #9fc5ff;
    color: #2878e8;
    box-shadow: 0 5px 16px rgb(40 120 232 / 8%);
  }
  .thinking-row {
    display: flex;
    align-items: flex-end;
    gap: 10px;
    margin: 14px 0;
  }
  .thinking-avatar {
    width: 30px;
    height: 30px;
    border-radius: 10px;
    font-size: 10px;
  }
  .thinking-bubble {
    display: flex;
    align-items: center;
    gap: 5px;
    padding: 11px 14px;
    border: 1px solid #e8ebf0;
    border-radius: 4px 14px 14px;
    background: #fff;
    color: #8a94a5;
    font-size: 12px;
  }
  .thinking-bubble i {
    width: 5px;
    height: 5px;
    animation: blink 1.2s infinite;
    border-radius: 50%;
    background: #7aa9ec;
  }
  .thinking-bubble i:nth-child(2) {
    animation-delay: 0.2s;
  }
  .thinking-bubble i:nth-child(3) {
    animation-delay: 0.4s;
  }
  .thinking-bubble span {
    margin-left: 4px;
  }
  .sidebar-slide-enter-active,
  .sidebar-slide-leave-active {
    transition: all 0.2s;
  }
  .sidebar-slide-enter-from,
  .sidebar-slide-leave-to {
    width: 0;
    opacity: 0;
  }
  @keyframes blink {
    0%,
    70%,
    100% {
      opacity: 0.3;
      transform: translateY(0);
    }
    35% {
      opacity: 1;
      transform: translateY(-2px);
    }
  }
  @media (max-width: 768px) {
    .chat-app {
      height: calc(100vh - 76px);
      min-height: 520px;
      margin: 8px;
      border-radius: 12px;
    }
    .assistant-brand p {
      display: none;
    }
    .chat-header {
      padding: 14px;
    }
    .topic-bar {
      padding: 8px 14px;
    }
    .messages {
      padding: 18px 12px;
    }
    .input-container {
      padding: 10px 12px;
    }
    .quick-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
