<template>
  <div class="video-result-page">
    <!-- 顶部标题栏 -->
    <div class="header">
      <h1>视频检索结果</h1>
      <p class="subtitle">搜索关键词: {{ searchQuery }}</p>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      <div class="spinner" />
      <p>正在搜索...</p>
    </div>

    <!-- 搜索结果 -->
    <div v-else-if="results.length > 0" class="results-container">
      <div class="results-header">
        <span class="result-count">找到 {{ results.length }} 个相关视频</span>
      </div>
      <div class="video-grid">
        <div v-for="(video, index) in results" :key="index" class="video-card">
          <div class="video-wrapper">
            <video :src="video.videoUrl" controls preload="metadata">
              您的浏览器不支持 video 标签。
            </video>
          </div>
          <div class="video-info">
            <div class="video-name">{{ video.video }}</div>
            <div class="video-similarity">
              <span class="similarity-label">相似度</span>
              <span class="similarity-value">{{ (video.similarity * 100).toFixed(1) }}%</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 无结果 -->
    <div v-else-if="searched" class="no-results">
      <div class="no-results-icon">🔍</div>
      <p>未找到相关视频</p>
      <p class="hint">请尝试其他关键词</p>
    </div>

    <!-- 返回按钮 -->
    <button class="back-btn" @click="goBack"> <span>←</span> 返回 </button>
  </div>
</template>

<script>
  import axios from 'axios';

  export default {
    name: 'VideoResultPage',
    data() {
      return {
        searchQuery: '',
        results: [],
        loading: true,
        searched: false,
      };
    },
    created() {
      this.searchQuery = this.$route.query.q || '';
      if (this.searchQuery) {
        this.searchVideos();
      } else {
        this.loading = false;
        this.searched = true;
      }
    },
    methods: {
      async searchVideos() {
        this.loading = true;
        this.searched = false;

        try {
          const response = await axios.post('http://121.5.16.33:8080/Video/search', {
            text: this.searchQuery,
            k: 5,
          });

          if (response.data && response.data.results) {
            this.results = response.data.results;
          } else {
            this.results = [];
          }
        } catch (error) {
          console.error('搜索失败:', error);
          this.results = [];
        } finally {
          this.loading = false;
          this.searched = true;
        }
      },
      goBack() {
        this.$router.push('/');
      },
    },
  };
</script>

<style scoped>
  * {
    box-sizing: border-box;
    margin: 0;
    padding: 0;
  }

  .video-result-page {
    min-height: 100vh;
    padding: 40px 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  .header {
    margin-bottom: 40px;
    text-align: center;
  }

  .header h1 {
    margin-bottom: 10px;
    color: white;
    font-size: 36px;
    font-weight: 600;
    text-shadow: 0 2px 4px rgb(0 0 0 / 20%);
  }

  .subtitle {
    color: rgb(255 255 255 / 90%);
    font-size: 18px;
  }

  .loading {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 300px;
  }

  .spinner {
    width: 50px;
    height: 50px;
    animation: spin 1s linear infinite;
    border: 4px solid rgb(255 255 255 / 30%);
    border-radius: 50%;
    border-top-color: white;
  }

  @keyframes spin {
    to {
      transform: rotate(360deg);
    }
  }

  .loading p {
    margin-top: 20px;
    color: white;
    font-size: 18px;
  }

  .results-container {
    max-width: 1200px;
    margin: 0 auto;
  }

  .results-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;
  }

  .result-count {
    padding: 8px 16px;
    border-radius: 20px;
    background: rgb(255 255 255 / 20%);
    color: white;
    font-size: 16px;
  }

  .video-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
    gap: 24px;
  }

  .video-card {
    overflow: hidden;
    transition:
      transform 0.3s ease,
      box-shadow 0.3s ease;
    border-radius: 16px;
    background: white;
    box-shadow: 0 10px 40px rgb(0 0 0 / 20%);
  }

  .video-card:hover {
    transform: translateY(-8px);
    box-shadow: 0 20px 60px rgb(0 0 0 / 30%);
  }

  .video-wrapper {
    position: relative;
    width: 100%;
    background: #000;
  }

  .video-wrapper video {
    display: block;
    width: 100%;
  }

  .video-info {
    padding: 20px;
  }

  .video-name {
    margin-bottom: 12px;
    color: #333;
    font-size: 16px;
    font-weight: 500;
    line-height: 1.4;
  }

  .video-similarity {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .similarity-label {
    color: #666;
    font-size: 14px;
  }

  .similarity-value {
    color: #667eea;
    font-size: 18px;
    font-weight: 600;
  }

  .no-results {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 300px;
  }

  .no-results-icon {
    margin-bottom: 20px;
    font-size: 80px;
  }

  .no-results p {
    color: white;
    font-size: 24px;
  }

  .no-results .hint {
    margin-top: 10px;
    opacity: 0.8;
    font-size: 16px;
  }

  .back-btn {
    display: flex;
    position: fixed;
    bottom: 30px;
    left: 50%;
    align-items: center;
    padding: 12px 30px;
    transform: translateX(-50%);
    transition: all 0.3s ease;
    border: none;
    border-radius: 30px;
    background: white;
    box-shadow: 0 4px 20px rgb(0 0 0 / 20%);
    color: #667eea;
    font-size: 16px;
    font-weight: 500;
    cursor: pointer;
    gap: 8px;
  }

  .back-btn:hover {
    transform: translateX(-50%) scale(1.05);
    background: #f8f9fa;
  }

  .back-btn span {
    font-size: 18px;
  }
</style>
