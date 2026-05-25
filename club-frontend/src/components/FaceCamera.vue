<template>
  <div class="face-camera">
    <div class="camera-container" :class="{ active: streamActive }">
      <div v-if="!capturedImage" class="camera-placeholder">
        <div v-if="!streamActive" class="placeholder-content">
          <el-icon :size="64"><Camera /></el-icon>
          <p>点击下方按钮开启摄像头</p>
        </div>
        <video
          v-show="streamActive"
          ref="videoRef"
          autoplay
          playsinline
          width="400"
          height="300"
        ></video>
      </div>
      <div v-else class="captured-preview">
        <img :src="capturedImage" alt="Captured" width="400" height="300" />
      </div>
    </div>

    <div class="camera-controls">
      <el-button
        v-if="!streamActive && !capturedImage"
        type="primary"
        :icon="VideoCamera"
        :disabled="disabled"
        @click="startCamera"
      >
        开启摄像头
      </el-button>

      <el-button
        v-if="streamActive && !capturedImage"
        type="success"
        :icon="Camera"
        :disabled="disabled"
        @click="capture"
      >
        拍照
      </el-button>

      <el-button
        v-if="streamActive && !capturedImage"
        :icon="Close"
        @click="stopCamera"
      >
        关闭摄像头
      </el-button>

      <el-button
        v-if="capturedImage"
        type="warning"
        :icon="Refresh"
        @click="retake"
      >
        重拍
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Camera, VideoCamera, Close, Refresh } from '@element-plus/icons-vue'

const props = defineProps({
  disabled: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['captured'])

const videoRef = ref(null)
const streamActive = ref(false)
const capturedImage = ref(null)
let mediaStream = null

const startCamera = async () => {
  capturedImage.value = null

  // In production, use getUserMedia
  // For demo: simulate camera with a countdown and generate a placeholder
  try {
    if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
      mediaStream = await navigator.mediaDevices.getUserMedia({ video: true })
      if (videoRef.value) {
        videoRef.value.srcObject = mediaStream
      }
    }
    streamActive.value = true

    // If no real camera, show placeholder indication
    if (!mediaStream) {
      // Simulated mode - this is a fallback
    }
  } catch (err) {
    console.warn('无法访问摄像头，使用模拟模式:', err)
    streamActive.value = true
    // In simulation mode, show the grey placeholder with a different message
  }
}

const stopCamera = () => {
  if (mediaStream) {
    mediaStream.getTracks().forEach(track => track.stop())
    mediaStream = null
  }
  streamActive.value = false
}

const capture = () => {
  if (videoRef.value && mediaStream) {
    // Real capture from video
    const canvas = document.createElement('canvas')
    canvas.width = 400
    canvas.height = 300
    const ctx = canvas.getContext('2d')
    ctx.drawImage(videoRef.value, 0, 0, 400, 300)
    capturedImage.value = canvas.toDataURL('image/jpeg', 0.9)
  } else {
    // Simulated capture: generate a placeholder image
    const canvas = document.createElement('canvas')
    canvas.width = 400
    canvas.height = 300
    const ctx = canvas.getContext('2d')
    // Grey background
    ctx.fillStyle = '#e0e0e0'
    ctx.fillRect(0, 0, 400, 300)
    // Face-like oval placeholder
    ctx.fillStyle = '#c0c0c0'
    ctx.beginPath()
    ctx.ellipse(200, 140, 60, 80, 0, 0, 2 * Math.PI)
    ctx.fill()
    // Eyes
    ctx.fillStyle = '#666'
    ctx.beginPath()
    ctx.arc(180, 120, 6, 0, 2 * Math.PI)
    ctx.arc(220, 120, 6, 0, 2 * Math.PI)
    ctx.fill()
    // Mouth
    ctx.beginPath()
    ctx.arc(200, 155, 15, 0.1 * Math.PI, 0.9 * Math.PI)
    ctx.stroke()
    // Label
    ctx.fillStyle = '#999'
    ctx.font = '14px sans-serif'
    ctx.textAlign = 'center'
    ctx.fillText('模拟人脸图像', 200, 260)
    capturedImage.value = canvas.toDataURL('image/jpeg', 0.9)
  }

  stopCamera()
  emit('captured', capturedImage.value)
}

const retake = () => {
  capturedImage.value = null
}

const reset = retake

defineExpose({ capture, retake, reset, startCamera, stopCamera })
</script>

<style scoped>
.face-camera {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.camera-container {
  width: 400px;
  height: 300px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.camera-container.active {
  border-color: #409eff;
  border-style: solid;
}

.camera-placeholder,
.captured-preview {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.captured-preview img {
  object-fit: cover;
  width: 100%;
  height: 100%;
}

.placeholder-content {
  text-align: center;
  color: #999;
}

.placeholder-content p {
  margin-top: 12px;
  font-size: 14px;
}

.camera-controls {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: center;
}
</style>
