<template>
  <div class="face-camera">
    <video ref="videoRef" autoplay playsinline muted class="video"></video>
    <div class="actions">
      <el-button type="primary" :loading="starting" @click="start">打开摄像头</el-button>
      <el-button type="success" :disabled="!started" @click="capture">拍照识别</el-button>
      <el-button :disabled="!started" @click="stop">关闭摄像头</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

// 摄像头组件：打开 → 拍照 → 输出 base64（去掉 data: 前缀）
const emit = defineEmits(['captured'])
const videoRef = ref(null)
const started = ref(false)
const starting = ref(false)
let stream = null

async function start() {
  starting.value = true
  try {
    stream = await navigator.mediaDevices.getUserMedia({ video: { width: 640, height: 480 }, audio: false })
    videoRef.value.srcObject = stream
    started.value = true
  } catch (e) {
    ElMessage.error('无法打开摄像头，请检查浏览器授权或改用 HTTPS 访问')
  } finally {
    starting.value = false
  }
}

function capture() {
  const video = videoRef.value
  const canvas = document.createElement('canvas')
  canvas.width = video.videoWidth || 640
  canvas.height = video.videoHeight || 480
  canvas.getContext('2d').drawImage(video, 0, 0, canvas.width, canvas.height)
  const dataUrl = canvas.toDataURL('image/jpeg', 0.8)
  emit('captured', dataUrl.split(',')[1])
}

function stop() {
  if (stream) {
    stream.getTracks().forEach(t => t.stop())
    stream = null
  }
  started.value = false
}

defineExpose({ stop })
</script>

<style scoped>
.face-camera { text-align: center; }
.video {
  width: 400px;
  height: 300px;
  background: #000;
  border-radius: 8px;
}
.actions { margin-top: 16px; }
</style>
