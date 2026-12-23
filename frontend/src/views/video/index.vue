<template>
  <div id="app">
    <section class="embed-video-section">
      <h2>上传视频</h2>
      <form @submit.prevent="handleVideoUpload">
        <div class="form-group">
          <label for="video">选择视频文件:</label>
          <input id="video" type="file" accept="video/*" required @change="handleVideoFile" />
        </div>
        <button type="submit" :disabled="!selectedVideo">上传视频</button>
      </form>

      <div v-if="videoUploadStatus">
        <p>{{ videoUploadStatus }}</p>
      </div>
    </section>

    <hr />

    <!-- 搜索视频部分 -->
    <section class="search-section">
      <h2>搜索视频</h2>
      <form @submit.prevent="handleSearch">
        <div class="form-group">
          <label for="query">文本查询:</label>
          <input id="query" v-model="searchQuery" type="text" placeholder="输入文本查询" required />
        </div>
        <div class="form-group">
          <label for="k">返回视频个数:</label>
          <select id="k" v-model.number="searchK">
            <option v-for="num in kOptions" :key="num" :value="num">
              {{ num }}
            </option>
          </select>
        </div>
        <button type="submit">搜索</button>
      </form>

      <div v-if="searchResults.length" class="results">
        <h3>搜索结果 (Top {{ searchK }}):</h3>
        <ul>
          <li v-for="(result, index) in searchResults" :key="index" class="result-item">
            <strong>视频:</strong> {{ result.video }} <br />
            <strong>相似度:</strong> {{ result.similarity.toFixed(4) }}
            <div class="video-player">
              <video :src="result.videoUrl" controls width="600">
                您的浏览器不支持 video 标签。
              </video>
            </div>
          </li>
        </ul>
      </div>
      <div v-else-if="searchStatus">
        <p>{{ searchStatus }}</p>
      </div>

      <!-- 重新检索提示 -->
      <div v-if="showReSearchPrompt" class="re-search-prompt">
        <p>检索完成，是否需要重新检索？</p>
        <div class="prompt-buttons">
          <button class="re-search-btn" @click="handleReSearch">重新检索</button>
          <button class="cancel-btn" @click="handleCancelReSearch">不需要</button>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
  import axios from 'axios';

  export default {
    name: 'App',
    data() {
      return {
        // 搜索视频
        searchQuery: '',
        searchK: 1,
        kOptions: [1, 3, 5, 10],
        searchResults: [],
        searchStatus: '',
        showReSearchPrompt: false, // 是否显示重新检索提示

        // 上传视频
        selectedVideo: null,
        videoUploadStatus: '',
      };
    },
    // 监听路由变化
    watch: {
      '$route.query.q': {
        handler(newQuery) {
          if (newQuery) {
            this.searchQuery = newQuery;
            this.handleSearch();
          }
        },
        immediate: true,
      },
    },
    created() {
      axios.defaults.baseURL = 'http://121.5.16.33:8080'; // 根据实际情况修改
      //axios.defaults.baseURL = 'http://localhost:8080';

      // 检查URL查询参数，如果有query参数则自动执行搜索
      this.checkQueryParams();
    },
    methods: {
      // 检查URL查询参数
      checkQueryParams() {
        const query = this.$route.query.q;
        const auto = this.$route.query.auto;
        if (query) {
          this.searchQuery = query;
          // 如果是自动搜索（从聊天意图触发），设置k=5并跳过GPU弹窗
          if (auto === 'true') {
            this.searchK = 5;
          }
          // 延迟一下确保页面渲染完成后再搜索
          setTimeout(() => {
            this.handleSearch(auto === 'true');
          }, 500);
        }
      },

      // 处理重新检索
      handleReSearch() {
        this.showReSearchPrompt = false;
        // 跳转到主页面，使用 this.$router
        this.$router.push('/');
      },

      // 取消重新检索
      handleCancelReSearch() {
        this.showReSearchPrompt = false;
      },

      // 在每个请求前调用，弹窗显示调度信息
      async fetchNodeStatus() {
        try {
          const res = await axios.get('/Video/node/status');
          const data = res.data;
          if (!data || !data.baseUrl || typeof data.gpuUsage === 'undefined') {
            throw new Error('调度返回的数据格式不正确');
          }
          const gpuText = Number.isFinite(data.gpuUsage)
            ? `${Number(data.gpuUsage).toFixed(1)}%`
            : String(data.gpuUsage);
          window.alert(`调度地址: ${data.baseUrl}\nGPU 利用率: ${gpuText}`);
          return data;
        } catch (err) {
          const msg = err.response?.data?.error || err.message || '未知错误';
          //window.alert(`获取调度信息失败: ${msg}`);
          throw err;
        }
      },

      async handleSearch(skipGpuPopup = false) {
        this.searchResults = [];
        this.searchStatus = '正在搜索...';

        // 如果不是自动搜索，则显示GPU弹窗
        if (!skipGpuPopup) {
          // 先请求调度信息并弹窗显示，若失败则中止搜索
          try {
            await this.fetchNodeStatus();
          } catch (err) {
            this.searchStatus = '获取调度信息失败，搜索已取消。';
            return;
          }
        }

        try {
          const response = await axios.post('/Video/search', {
            text: this.searchQuery,
            k: this.searchK,
          });
          if (response.data && response.data.results) {
            this.searchResults = response.data.results;
            this.searchStatus = '';
            // 如果是自动搜索，搜索完成后显示重新检索提示
            if (skipGpuPopup) {
              this.showReSearchPrompt = true;
            }
          } else {
            this.searchStatus = '未找到搜索结果。';
          }
        } catch (error) {
          console.error(error);
          this.searchStatus = `搜索失败: ${error.response?.data?.error || error.message}`;
        }
      },

      handleVideoFile(event) {
        const file = event.target.files[0];
        if (file) {
          this.selectedVideo = file;
        } else {
          this.selectedVideo = null;
        }
      },

      async handleVideoUpload() {
        if (!this.selectedVideo) {
          this.videoUploadStatus = '请先选择一个视频文件。';
          return;
        }

        this.videoUploadStatus = '正在上传并处理视频...';

        // 先请求调度信息并弹窗显示，若失败则中止上传
        try {
          await this.fetchNodeStatus();
        } catch (err) {
          this.videoUploadStatus = '获取调度信息失败，上传已取消。';
          return;
        }

        const formData = new FormData();
        formData.append('video', this.selectedVideo);

        try {
          const response = await axios.post('/Video/upload/video', formData, {
            headers: {
              'Content-Type': 'multipart/form-data',
            },
          });

          if (response.data && response.data.status === 'success') {
            this.videoUploadStatus = '视频上传并处理完成。';
          } else {
            this.videoUploadStatus = '视频上传失败。';
          }
        } catch (error) {
          console.error(error);
          this.videoUploadStatus = `视频上传失败: ${error.response?.data?.error || error.message}`;
        }
      },
    },
  };
</script>

<style scoped>
  #app {
    max-width: 800px;
    margin: auto;
    padding: 20px;
    font-family: Avenir, Helvetica, Arial, sans-serif;
  }

  h1 {
    margin-bottom: 40px;
    text-align: center;
  }

  section {
    margin-bottom: 40px;
  }

  .form-group {
    margin-bottom: 15px;
  }

  label {
    display: block;
    margin-bottom: 5px;
    font-weight: bold;
  }

  input[type='text'],
  textarea,
  select {
    box-sizing: border-box;
    width: 100%;
    padding: 8px;
  }

  button {
    padding: 10px 20px;
    border: none;
    background-color: #42b983;
    color: white;
    cursor: pointer;
  }

  button:disabled {
    background-color: #a5d6a7;
    cursor: not-allowed;
  }

  button:hover:not(:disabled) {
    background-color: #369870;
  }

  .results ul {
    padding: 0;
    list-style-type: none;
  }

  .results li {
    margin-bottom: 20px;
    padding: 10px;
    border-radius: 5px;
    background-color: #f9f9f9;
  }

  .video-player {
    margin-top: 10px;
  }

  .embedding-result textarea {
    box-sizing: border-box;
    width: 100%;
    padding: 10px;
    resize: vertical;
  }

  /* 重新检索提示样式 */
  .re-search-prompt {
    margin-top: 20px;
    padding: 15px;
    border: 2px solid #42b983;
    border-radius: 8px;
    background-color: #e8f5e9;
    text-align: center;
  }

  .re-search-prompt p {
    margin: 0 0 15px;
    color: #2e7d32;
    font-weight: bold;
  }

  .prompt-buttons {
    display: flex;
    gap: 10px;
    justify-content: center;
  }

  .re-search-btn {
    padding: 8px 20px;
    border: none;
    border-radius: 4px;
    background-color: #42b983;
    color: white;
    cursor: pointer;
  }

  .re-search-btn:hover {
    background-color: #369870;
  }

  .cancel-btn {
    padding: 8px 20px;
    border: 1px solid #a5d6a7;
    border-radius: 4px;
    background-color: white;
    color: #2e7d32;
    cursor: pointer;
  }

  .cancel-btn:hover {
    background-color: #f1f8f1;
  }
</style>
