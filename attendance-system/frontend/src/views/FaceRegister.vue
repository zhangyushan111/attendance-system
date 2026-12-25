<template>
  <el-card>
    <template #header>人脸信息录入</template>
    <el-alert
      type="info"
      :closable="false"
      title="请正对镜头、光线均匀时拍摄；提交后需人事管理员审核通过才能用于打卡。"
      style="margin-bottom: 16px"
    />
    <FaceCamera @captured="onCaptured" />
    <p v-if="msg" class="msg">{{ msg }}</p>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import FaceCamera from '../components/FaceCamera.vue'
import { registerFace } from '../api'

const msg = ref('')

async function onCaptured(image) {
  try {
    await registerFace(image)
    msg.value = '已提交，等待人事管理员审核'
    ElMessage.success('人脸信息已提交')
  } catch (e) {
    msg.value = e.message || '录入失败，请重新拍摄'
  }
}
</script>

<style scoped>
.msg { margin-top: 12px; color: #666; }
</style>
