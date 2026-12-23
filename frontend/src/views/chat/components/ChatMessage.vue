<template>
  <div :class="['message-row', message.sender]">
    <div class="message-avatar">{{ message.sender === 'bot' ? 'AI' : '我' }}</div>
    <div class="message-body">
      <div class="sender-name">{{ message.sender === 'bot' ? '社区智能客服' : '我' }}</div>
      <div class="message-bubble">
        <div class="markdown-content" v-html="parsedMarkdown" />
        <div v-if="message.pic" class="message-image">
          <el-image :src="message.pic" fit="cover" :preview-src-list="[message.pic]" />
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
  import { defineComponent } from 'vue';
  import { marked } from 'marked';
  export default defineComponent({
    props: {
      message: {
        type: Object,
        required: true,
      },
    },
    computed: {
      // 将 Markdown 文本解析为 HTML
      parsedMarkdown() {
        return marked(this.message.text || '');
      },
    },
  });
</script>

<style scoped>
  .message-row {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    margin: 16px 0;
  }
  .message-row.user {
    flex-direction: row-reverse;
  }
  .message-avatar {
    display: flex;
    flex: none;
    align-items: center;
    justify-content: center;
    width: 32px;
    height: 32px;
    border-radius: 10px;
    background: linear-gradient(135deg, #409eff, #635bff);
    color: #fff;
    font-size: 11px;
    font-weight: 700;
  }
  .user .message-avatar {
    background: #e7edf5;
    color: #526173;
  }
  .message-body {
    max-width: min(76%, 760px);
  }
  .sender-name {
    margin: 0 3px 6px;
    color: #8994a5;
    font-size: 11px;
  }
  .user .sender-name {
    text-align: right;
  }
  .message-bubble {
    padding: 12px 15px;
    border: 1px solid #e6eaf0;
    border-radius: 4px 15px 15px;
    background: #fff;
    color: #344054;
    line-height: 1.7;
    box-shadow: 0 3px 12px rgb(31 41 55 / 4%);
    word-break: break-word;
  }
  .user .message-bubble {
    border-color: #2878e8;
    border-radius: 15px 4px 15px 15px;
    background: linear-gradient(135deg, #3488f5, #276fd4);
    color: #fff;
  }
  .markdown-content :deep(p) {
    margin: 0 0 8px;
  }
  .markdown-content :deep(p:last-child) {
    margin-bottom: 0;
  }
  .markdown-content :deep(ul),
  .markdown-content :deep(ol) {
    margin: 6px 0;
    padding-left: 20px;
  }
  .markdown-content :deep(pre) {
    overflow-x: auto;
    padding: 10px;
    border-radius: 8px;
    background: #f5f7fa;
    color: #344054;
  }
  .message-image {
    width: 180px;
    margin-top: 10px;
    overflow: hidden;
    border-radius: 9px;
  }
  .message-image :deep(.el-image) {
    display: block;
    width: 180px;
    height: 130px;
  }
  @media (max-width: 768px) {
    .message-body {
      max-width: 85%;
    }
    .message-bubble {
      padding: 10px 12px;
    }
  }
</style>
