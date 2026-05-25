<template>
  <div class="face-result-card">
    <!-- 人脸图像 + 标注框 -->
    <div class="face-image-section">
      <div class="face-image-box">
        <img :src="imageBase64" alt="face" />
        <!-- 模拟人脸检测框（实际应从API获取bbox） -->
        <div class="face-bbox" v-if="showBbox">
          <span class="bbox-label">Face {{ bboxWidth }}×{{ bboxHeight }}</span>
        </div>
      </div>
      <div class="pipeline-badge" :class="stageClass">
        {{ stageLabel }}
      </div>
    </div>

    <!-- 指标面板 -->
    <div class="metrics-panel">
      <!-- 置信度环形进度条 -->
      <div class="metric-item">
        <div class="metric-ring" :style="ringStyle">
          <svg width="70" height="70" viewBox="0 0 70 70">
            <circle cx="35" cy="35" r="30" fill="none" stroke="#ebeef5" stroke-width="6"/>
            <circle cx="35" cy="35" r="30" fill="none" :stroke="confColor" stroke-width="6"
              stroke-linecap="round" :stroke-dasharray="circumference"
              :stroke-dashoffset="dashOffset" transform="rotate(-90 35 35)"
              style="transition: stroke-dashoffset 1s ease;"/>
          </svg>
          <span class="ring-value">{{ confidencePercent }}%</span>
        </div>
        <span class="metric-label">置信度</span>
      </div>

      <!-- 距离 -->
      <div class="metric-item">
        <div class="metric-number">{{ distanceText }}</div>
        <span class="metric-label">余弦距离</span>
      </div>

      <!-- 质量分 -->
      <div class="metric-item">
        <div class="metric-number" :style="{color: qualityColor}">{{ qualityText }}</div>
        <span class="metric-label">识别质量</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  imageBase64: String,
  confidence: { type: Number, default: 0 },
  distance: { type: Number, default: 0 },
  stage: { type: Number, default: 1 },
  showBbox: { type: Boolean, default: true },
  bboxWidth: { type: Number, default: 156 },
  bboxHeight: { type: Number, default: 196 }
})

const circumference = 2 * Math.PI * 30

const confidencePercent = computed(() => (props.confidence * 100).toFixed(1))
const distanceText = computed(() => props.distance.toFixed(4))
const qualityText = computed(() => {
  const q = props.confidence * 100
  if (q >= 95) return '优秀'
  if (q >= 85) return '良好'
  if (q >= 70) return '一般'
  return '较低'
})

const confColor = computed(() => {
  const c = props.confidence * 100
  if (c >= 95) return '#67c23a'
  if (c >= 85) return '#409eff'
  if (c >= 70) return '#e6a23c'
  return '#f56c6c'
})

const qualityColor = computed(() => {
  const q = props.confidence * 100
  if (q >= 95) return '#67c23a'
  if (q >= 85) return '#409eff'
  if (q >= 70) return '#e6a23c'
  return '#f56c6c'
})

const dashOffset = computed(() => circumference * (1 - props.confidence))

const ringStyle = computed(() => ({ '--conf': props.confidence }))

const stageLabel = computed(() => {
  if (props.stage === 1) return 'Stage 1 · 快速比对'
  return 'Stage 2 · 全精度'
})

const stageClass = computed(() => props.stage === 1 ? 'stage-fast' : 'stage-accurate')
</script>

<style scoped>
.face-result-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
}
.face-image-section {
  position: relative;
  background: #1a1a2e;
  padding: 16px;
  display: flex;
  justify-content: center;
}
.face-image-box {
  position: relative;
  width: 200px;
  height: 250px;
  overflow: hidden;
  border-radius: 8px;
}
.face-image-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.face-bbox {
  position: absolute;
  top: 25px;
  left: 22px;
  width: 156px;
  height: 196px;
  border: 2px solid #00ff88;
  border-radius: 4px;
  animation: bboxPulse 2s infinite;
}
.bbox-label {
  position: absolute;
  top: -24px;
  left: 0;
  background: #00ff88;
  color: #1a1a2e;
  font-size: 11px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 3px;
  white-space: nowrap;
}
@keyframes bboxPulse {
  0%, 100% { border-color: #00ff88; box-shadow: 0 0 8px rgba(0,255,136,0.3); }
  50% { border-color: #00dd66; box-shadow: 0 0 16px rgba(0,255,136,0.5); }
}
.pipeline-badge {
  position: absolute;
  bottom: 8px;
  right: 16px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
}
.stage-fast { background: linear-gradient(135deg, #409eff, #66b1ff); }
.stage-accurate { background: linear-gradient(135deg, #e6a23c, #f5c842); }

.metrics-panel {
  display: flex;
  justify-content: space-around;
  padding: 16px 12px;
}
.metric-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}
.metric-ring {
  position: relative;
  width: 70px;
  height: 70px;
}
.ring-value {
  position: absolute;
  top: 50%; left: 50%;
  transform: translate(-50%, -50%);
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}
.metric-number {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}
.metric-label {
  font-size: 11px;
  color: #909399;
}
</style>
