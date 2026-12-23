<template>
  <div class="composer">
    <div v-if="previewUrl" class="attached-image">
      <img :src="previewUrl" alt="待发送图片" />
      <button aria-label="移除图片" @click="removePic">×</button>
      <span>{{ uploading ? '图片上传中…' : '图片已就绪' }}</span>
    </div>
    <div class="composer-main">
      <el-upload :show-file-list="false" accept="image/*" :before-upload="beforeUpload">
        <el-button circle plain :disabled="disabled || uploading" title="上传图片">＋</el-button>
      </el-upload>
      <el-input
        v-model="input"
        type="textarea"
        :autosize="{ minRows: 1, maxRows: 5 }"
        resize="none"
        maxlength="1000"
        placeholder="输入你的问题，Enter 发送，Shift + Enter 换行"
        :disabled="disabled"
        @keydown="handleKeydown"
      />
      <el-button
        class="send-button"
        type="primary"
        circle
        :disabled="!input.trim() || disabled || uploading"
        @click="handleSend"
        >↑</el-button
      >
    </div>
  </div>
</template>

<script>
  import { defineComponent, ref } from 'vue';
  import { ElMessage } from 'element-plus';

  export default defineComponent({
    name: 'ChatInput',
    props: { disabled: { type: Boolean, default: false } },
    emits: ['sendMessage', 'sendImage'],
    setup(props, { emit }) {
      const input = ref('');
      const fileSend = ref('');
      const previewUrl = ref('');
      const uploading = ref(false);

      const handleSend = () => {
        if (input.value.trim()) {
          emit('sendMessage', input.value.trim(), fileSend.value);
          input.value = '';
          removePic();
        }
      };
      const handleKeydown = (event) => {
        if (event.key === 'Enter' && !event.shiftKey) {
          event.preventDefault();
          handleSend();
        }
      };
      const baseUrl = ref(import.meta.env.VITE_BASE_API_URL);
      if (baseUrl.value.endsWith(':8080')) {
        baseUrl.value = baseUrl.value.slice(0, -5); // 删除最后 5 个字符（":8080" 的长度）
      }
      const beforeUpload = async (file) => {
        const isImage = file.type.startsWith('image/');
        if (!isImage) {
          ElMessage.error('只能上传图片文件');
          return false;
        }

        const isLt2M = file.size / 1024 / 1024 < 2;
        if (!isLt2M) {
          ElMessage.error('图片大小不能超过 2MB');
          return false;
        }
        const isValid = await checkImageSize(file);
        if (!isValid) return false;
        previewUrl.value = URL.createObjectURL(file);
        uploading.value = true;
        const formData = new FormData();
        formData.append('file', file);
        // 模拟上传
        fetch(baseUrl.value + ':8080/OSS/api/upload', {
          method: 'POST',
          body: formData,
        })
          .then((response) => {
            if (response.ok) {
              return response.json();
            } else {
              throw new Error('图片上传失败');
            }
          })
          .then((res) => {
            ElMessage.success('图片上传成功');
            fileSend.value = res['fileUrl'];
            emit('sendImage', res['fileUrl']);
          })
          .catch((error) => {
            console.error('上传失败:', error);
            removePic();
            ElMessage.error('图片上传失败');
          })
          .finally(() => {
            uploading.value = false;
          });

        return false; // 阻止默认上传行为
      };
      const readFile = (file) => {
        return new Promise((resolve, reject) => {
          const reader = new FileReader();
          reader.onload = () => resolve(reader.result);
          reader.onerror = reject;
          reader.readAsDataURL(file);
        });
      };

      // 将 Image 加载包装成 Promise
      const loadImage = (src) => {
        return new Promise((resolve, reject) => {
          const img = new Image();
          img.onload = () => resolve(img);
          img.onerror = reject;
          img.src = src;
        });
      };
      async function checkImageSize(file) {
        try {
          const dataUrl = await readFile(file); // 阻塞直到读取完成
          const img = await loadImage(dataUrl); // 阻塞直到图片加载完成

          if (img.width > 1000 || img.height > 1000) {
            ElMessage.error('上传图片分辨率不建议超过 1000×1000');
            return false;
          }
          return true;
        } catch (error) {
          ElMessage.error('图片加载失败');
          return false;
        }
      }
      const removePic = () => {
        fileSend.value = '';
        if (previewUrl.value.startsWith('blob:')) URL.revokeObjectURL(previewUrl.value);
        previewUrl.value = '';
      };

      return {
        input,
        handleSend,
        handleKeydown,
        beforeUpload,
        removePic,
        previewUrl,
        uploading,
      };
    },
  });
</script>

<style scoped>
  .composer {
    padding: 7px;
    border: 1px solid #dfe5ed;
    border-radius: 14px;
    background: #fff;
    box-shadow: 0 5px 20px rgb(31 41 55 / 6%);
    transition: border-color 0.2s;
  }
  .composer:focus-within {
    border-color: #85b7ff;
    box-shadow: 0 5px 22px rgb(64 158 255 / 10%);
  }
  .composer-main {
    display: flex;
    align-items: flex-end;
    gap: 8px;
  }
  .composer-main :deep(.el-textarea) {
    flex: 1;
  }
  .composer-main :deep(.el-textarea__inner) {
    min-height: 40px !important;
    padding: 9px 4px;
    border: 0;
    box-shadow: none;
  }
  .send-button {
    flex: none;
    font-size: 18px;
  }
  .attached-image {
    display: flex;
    align-items: center;
    gap: 9px;
    margin: 3px 3px 8px;
    padding: 7px;
    border-radius: 9px;
    background: #f5f8fc;
    color: #667085;
    font-size: 12px;
  }
  .attached-image img {
    width: 44px;
    height: 44px;
    border-radius: 7px;
    object-fit: cover;
  }
  .attached-image button {
    order: 3;
    margin-left: auto;
    border: 0;
    background: transparent;
    color: #98a2b3;
    font-size: 20px;
    cursor: pointer;
  }
</style>
