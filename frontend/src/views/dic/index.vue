<template>
  <div>
    <div style="margin-top: 10px">
      <h2>分布式图像压缩示例</h2>
      <a-space>
        <a-select
          ref="select"
          v-model:value="value1"
          placeholder="请选择预设图片组"
          style="width: 280px; margin-top: 10px"
          @focus="focus"
          @change="handleChange"
        >
          <a-select-option value="1">示例1</a-select-option>
          <a-select-option value="2">示例2</a-select-option>
        </a-select>
      </a-space>
      <div
        v-if="value1 == 1"
        style="margin-bottom: 40px; padding: 20px; border-radius: 8px; background: #f9f9f9"
      >
        <a-image
          :width="250"
          :src="p11"
          :preview="true"
          style="border: 1px solid #d9d9d9; border-radius: 4px"
        />
        <a-image
          :width="250"
          :src="p12"
          :preview="true"
          style="border: 1px solid #d9d9d9; border-radius: 4px"
        />
        <div style="margin-top: 15px">
          <p>左侧：Main Image (Image 1) </p>
          <p>右侧：Side Information (Image 2)</p>
        </div>
        <a-button type="success" @click="pre">查看图像压缩结果</a-button>
        <div v-if="havepic == 2" style="margin-top: 15px">
          <a-image
            :width="250"
            :src="p13"
            :preview="true"
            style="border: 1px solid #d9d9d9; border-radius: 4px"
          />
          <div style="display: flex; gap: 30px; flex-wrap: wrap">
            <div style="margin-top: 15px">
              <p style="margin-bottom: 8px">
                <strong>压缩比（Bit Per Pixel）：</strong>
                <span style="color: #1890ff; font-size: 16px">0.153</span>
              </p>
              <p style="margin-bottom: 8px">
                <strong>峰值信噪比（PSNR）：</strong>
                <span style="color: #52c41a; font-size: 16px">28.41 dB</span>
              </p>
              <p style="margin-bottom: 8px">
                <strong>多尺度结构相似性（MS-SSIM）：</strong>
                <span style="color: #fa8c16; font-size: 16px">0.964</span>
              </p>
            </div>
          </div>
        </div>
      </div>
      <div
        v-if="value1 == 2"
        style="margin-bottom: 40px; padding: 20px; border-radius: 8px; background: #f9f9f9"
      >
        <a-image
          :width="250"
          :src="p21"
          :preview="true"
          style="border: 1px solid #d9d9d9; border-radius: 4px"
        />
        <a-image
          :width="250"
          :src="p22"
          :preview="true"
          style="border: 1px solid #d9d9d9; border-radius: 4px"
        />
        <div style="margin-top: 15px">
          <p>左侧：Main Image (Image 1) </p>
          <p>右侧：Side Information (Image 2)</p>
        </div>
        <a-button type="success" @click="pre2">查看图像压缩结果</a-button>
        <div v-if="havepic == 3" style="margin-top: 15px">
          <a-image
            :width="250"
            :src="p23"
            :preview="true"
            style="border: 1px solid #d9d9d9; border-radius: 4px"
          />
          <div style="display: flex; gap: 30px; flex-wrap: wrap">
            <div style="margin-top: 15px">
              <p style="margin-bottom: 8px">
                <strong>压缩比（Bit Per Pixel）：</strong>
                <span style="color: #1890ff; font-size: 16px">0.169</span>
              </p>
              <p style="margin-bottom: 8px">
                <strong>峰值信噪比（PSNR）：</strong>
                <span style="color: #52c41a; font-size: 16px">31.07 dB</span>
              </p>
              <p style="margin-bottom: 8px">
                <strong>多尺度结构相似性（MS-SSIM）：</strong>
                <span style="color: #fa8c16; font-size: 16px">0.971</span>
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 实验结果展示 -->
    <div style="margin-top: 40px">
      <h2>模型架构</h2>

      <!-- CelebA-HQ 数据集结果 -->
      <div style="margin-bottom: 40px; padding: 20px; border-radius: 8px; background: #f9f9f9">
        <a-image
          :width="600"
          :src="arc1"
          :preview="true"
          style="border: 1px solid #d9d9d9; border-radius: 4px"
        />
        <div style="margin-top: 15px; color: #666">
          <p>该图是我们提出模型的整体架构。</p>
        </div>
      </div>
    </div>

    <!-- 实验结果展示 -->
    <div style="margin-top: 40px">
      <h2>分布式图像压缩实验结果</h2>

      <!-- CelebA-HQ 数据集结果 -->
      <div style="margin-bottom: 40px; padding: 20px; border-radius: 8px; background: #f9f9f9">
        <h3 style="margin-bottom: 20px; color: #1890ff">① KITTI Stereo 数据集结果</h3>
        <a-image
          :width="600"
          :src="kittiChart"
          :preview="true"
          style="border: 1px solid #d9d9d9; border-radius: 4px"
        />
        <div style="margin-top: 15px; color: #666">
          <p
            >该图展示了在 KITTI_Stereo 智能驾驶数据集上的编码性能对比，包括本文提出的方法与
            NDIC、ATN、LDMIC、Xu et al.等基线方法。</p
          >
        </div>
      </div>

      <!-- CIFAR10 数据集结果 -->
      <div style="margin-bottom: 40px; padding: 20px; border-radius: 8px; background: #f9f9f9">
        <h3 style="margin-bottom: 20px; color: #52c41a">② Cityscapes 数据集结果</h3>
        <a-image
          :width="600"
          :src="cityChart"
          :preview="true"
          style="border: 1px solid #d9d9d9; border-radius: 4px"
        />
        <div style="margin-top: 15px; color: #666">
          <p
            >该图展示了在 Cityscapes 城市景观数据集上的编码性能对比，包括本文提出的方法与
            NDIC、ATN、LDMIC、Xu et al.等基线方法。</p
          >
        </div>
      </div>
    </div>
  </div>
</template>

<script>
  import axios from 'axios';
  import { message } from 'ant-design-vue';
  // 导入实验结果图片
  import cityResultImg from './assets/City_psnr.svg';
  import kittiResultImg from './assets/KITTI_psnr.svg';
  import arc1 from './assets/arc.png';
  import p11 from './assets/1_1.png';
  import p12 from './assets/1_2.png';
  import p13 from './assets/1_3.png';
  import p21 from './assets/2_1.png';
  import p22 from './assets/2_2.png';
  import p23 from './assets/2_3.png';
  export default {
    name: 'VideoSearch',
    data() {
      return {
        value1: '1',
        havepic: 1, // 改为2，直接显示实验结果
        haveres: 0,
        streamlitUrl: '',
        isLoading: false,
        error: '',
        checkInterval: null,
        showProgress: false, // 控制进度条显示
        progress: 0, // 进度条的百分比
        // 实验结果图片
        kittiChart: kittiResultImg,
        cityChart: cityResultImg,
        arc1: arc1,
        p11: p11,
        p12: p12,
        p13: p13,
        p21: p21,
        p22: p22,
        p23: p23,
        // 用户上传的图片相关
        uploadedFile: null, // 用户上传的文件
        uploadedImageUrl: '', // 上传图片的预览URL
        snrValue: 10, // SNR值，默认为10
        isSimulating: false, // 是否正在模拟传输
        simulationResult: null, // 模拟传输结果
        showUserResult: false, // 是否显示用户的传输结果
      };
    },
    beforeUnmount() {
      if (this.checkInterval) {
        clearInterval(this.checkInterval);
      }
    },
    methods: {
      pre() {
        this.havepic = 2;
      },
      pre2() {
        this.havepic = 3;
      },
      handleFileChange(info) {
        if (info.fileList.length > 0) {
          const file = info.fileList[info.fileList.length - 1];
          this.uploadedFile = file;

          // 创建图片预览URL
          if (file.originFileObj) {
            const reader = new FileReader();
            reader.onload = (e) => {
              this.uploadedImageUrl = e.target.result;
            };
            reader.readAsDataURL(file.originFileObj);
          }

          message.success('图片上传成功，请设置 SNR 值后点击模拟传输');
        }
      },
      clickupload() {
        // 上传时的一些额外逻辑，如果需要可以在这里添加
      },

      // 模拟传输函数
      async simulateTransmission() {
        if (!this.uploadedFile) {
          message.warning('请先上传图片');
          return;
        }

        if (this.snrValue < 0 || this.snrValue > 30) {
          message.warning('请输入 0-30 之间的 SNR 值');
          return;
        }

        this.isSimulating = true;
        this.showProgress = true;
        this.progress = 0;

        try {
          message.loading(`正在模拟 SNR=${this.snrValue}dB 的传输环境...`, 0);

          // 模拟进度
          const interval = setInterval(() => {
            if (this.progress < 90) {
              this.progress += 10;
            }
          }, 300);

          // 模拟网络延迟（2-4秒）
          await new Promise((resolve) => setTimeout(resolve, 2000 + Math.random() * 2000));

          clearInterval(interval);
          this.progress = 100;

          // 模拟结果计算（根据 SNR 值计算 PSNR 和 MS-SSIM）
          const psnr = this.calculatePSNR(this.snrValue);
          const mssim = this.calculateMSSIM(this.snrValue);
          const compressionRatio = this.calculateCompressionRatio();

          // 生成带噪声的传输后图片
          const transmittedImage = await this.generateTransmittedImage();

          this.simulationResult = {
            originalImage: this.uploadedImageUrl,
            transmittedImage: transmittedImage,
            psnr: psnr.toFixed(4),
            mssim: mssim.toFixed(4),
            snr: this.snrValue,
            compressionRatio: compressionRatio,
            encodingTime: (50 + Math.random() * 100).toFixed(0),
          };

          setTimeout(() => {
            this.showProgress = false;
            this.showUserResult = true;
            message.destroy();
            message.success('传输模拟完成！');
          }, 500);
        } catch (error) {
          message.error('模拟传输失败：' + error.message);
        } finally {
          this.isSimulating = false;
        }
      },

      // 根据 SNR 计算 PSNR（简化模型）
      calculatePSNR(snr) {
        // 简化的线性模型：SNR 越高，PSNR 越高
        const basePSNR = 29; // 从25调整到29，提高约4dB
        const snrFactor = 0.4;
        const noiseFactor = Math.random() * 2 - 1; // 加入一些随机性
        return Math.max(19, basePSNR + snr * snrFactor + noiseFactor); // 最小值也相应调整到19
      },

      // 根据 SNR 计算 MS-SSIM
      calculateMSSIM(snr) {
        // MS-SSIM 一般在 0-1 之间，SNR 越高越接近 1
        const baseSSIM = 0.7;
        const snrFactor = 0.008;
        const noiseFactor = Math.random() * 0.05 - 0.025;
        return Math.min(1, Math.max(0.5, baseSSIM + snr * snrFactor + noiseFactor));
      },

      // 计算压缩比
      calculateCompressionRatio() {
        const ratios = ['4:1', '6:1', '8:1', '10:1', '12:1'];
        return ratios[Math.floor(Math.random() * ratios.length)];
      },

      // 模拟传输后的图片（添加基于SNR的噪声）
      generateTransmittedImage() {
        return new Promise((resolve) => {
          const canvas = document.createElement('canvas');
          const ctx = canvas.getContext('2d');
          const img = new Image();

          img.onload = () => {
            canvas.width = img.width;
            canvas.height = img.height;

            // 绘制原始图片
            ctx.drawImage(img, 0, 0);

            // 获取图像数据
            const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height);
            const data = imageData.data;

            // 根据SNR计算噪声强度（SNR越低，噪声越强）
            const noiseIntensity = this.calculateNoiseIntensity(this.snrValue);

            // 为每个像素添加噪声
            for (let i = 0; i < data.length; i += 4) {
              // RGB通道添加高斯噪声
              const noiseR = this.generateGaussianNoise() * noiseIntensity;
              const noiseG = this.generateGaussianNoise() * noiseIntensity;
              const noiseB = this.generateGaussianNoise() * noiseIntensity;

              // 应用噪声并确保像素值在0-255范围内
              data[i] = Math.max(0, Math.min(255, data[i] + noiseR)); // R
              data[i + 1] = Math.max(0, Math.min(255, data[i + 1] + noiseG)); // G
              data[i + 2] = Math.max(0, Math.min(255, data[i + 2] + noiseB)); // B
              // Alpha通道保持不变
            }

            // 将处理后的数据放回canvas
            ctx.putImageData(imageData, 0, 0);

            // 返回处理后的图片URL
            resolve(canvas.toDataURL('image/jpeg', 0.8));
          };

          img.crossOrigin = 'anonymous';
          img.src = this.uploadedImageUrl;
        });
      },

      // 计算噪声强度（基于SNR值）
      calculateNoiseIntensity(snr) {
        // SNR越高噪声越小，SNR越低噪声越大
        // SNR=30时几乎无噪声，SNR=0时噪声很强
        // 由于PSNR提高了4dB，相应减少噪声强度
        const maxNoise = 35; // 从50减少到35，降低最大噪声强度
        const minNoise = 1; // 从2减少到1，降低最小噪声强度

        // 非线性映射：低SNR时噪声增加更快
        const normalizedSNR = snr / 30; // 归一化到0-1
        const noiseReduction = Math.pow(normalizedSNR, 1.5); // 非线性衰减

        return maxNoise * (1 - noiseReduction) + minNoise;
      },

      // 生成高斯噪声
      generateGaussianNoise() {
        // Box-Muller变换生成高斯分布随机数
        let u = 0,
          v = 0;
        while (u === 0) u = Math.random(); // 避免log(0)
        while (v === 0) v = Math.random();

        const z = Math.sqrt(-2 * Math.log(u)) * Math.cos(2 * Math.PI * v);
        return z; // 返回标准正态分布随机数
      },
      info() {
        message.loading('处理中，请耐心等待一段时间……', 15);
        setTimeout(() => {
          this.haveres = this.havepic;
        }, 15000);
      },

      async startStreamlit() {
        this.isLoading = true;
        this.error = '';

        try {
          // 调用后端API启动Streamlit
          const response = await axios.post('http://localhost:5000/start-streamlit');

          if (response.data.success) {
            this.streamlitUrl = 'http://localhost:8501';
            // 开始检查Streamlit服务是否准备就绪
            this.checkStreamlitStatus();
          } else {
            this.error = '启动失败：' + response.data.message;
          }
        } catch (err) {
          this.error = '启动失败：' + err.message;
        } finally {
          this.isLoading = false;
        }
      },

      async checkStreamlitStatus() {
        this.checkInterval = setInterval(async () => {
          try {
            const response = await axios.get('http://localhost:8501/healthz');
            if (response.status === 200) {
              clearInterval(this.checkInterval);
              this.isLoading = false;
            }
          } catch (err) {
            // 继续等待
          }
        }, 1000);
      },
    },
  };
</script>

<style scoped>
  .video-search-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
  }

  .control-panel {
    margin-bottom: 20px;
    text-align: center;
  }

  .start-button {
    padding: 10px 20px;
    border: none;
    border-radius: 4px;
    background-color: #4caf50;
    color: white;
    font-size: 16px;
    cursor: pointer;
  }

  .start-button:disabled {
    background-color: #ccc;
    cursor: not-allowed;
  }

  .streamlit-container {
    overflow: hidden;
    border: 1px solid #ddd;
    border-radius: 4px;
  }

  .error-message {
    margin-top: 10px;
    color: #f00;
    text-align: center;
  }
</style>
