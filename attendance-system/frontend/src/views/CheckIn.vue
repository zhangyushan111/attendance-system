<template>
  <div class="page">
    <el-row :gutter="24">
      <el-col :span="14">
        <el-card>
          <template #header>人脸打卡</template>
          <FaceCamera @captured="onCaptured" ref="cameraRef" />
          <div v-if="result" class="result">
            <el-alert :title="result.title" :type="result.type" :closable="false" show-icon />
            <p v-if="result.similarity" class="sim">本次比对相似度：{{ result.similarity }}</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card>
          <template #header>今日状态</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ store.realName }}</el-descriptions-item>
            <el-descriptions-item label="签到时间">{{ today.checkInTime || '未签到' }}</el-descriptions-item>
            <el-descriptions-item label="签退时间">{{ today.checkOutTime || '未签退' }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ statusText(today.status) }}</el-descriptions-item>
          </el-descriptions>
          <p class="tip">提示：当天第一次刷脸为签到，第二次刷脸为签退。</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import FaceCamera from '../components/FaceCamera.vue'
import { checkinByFace, getMyRecords } from '../api'
import { useUserStore } from '../store/user'

const store = useUserStore()
const cameraRef = ref(null)
const records = ref([])
const result = ref(null)
const today = reactive({ checkInTime: '', checkOutTime: '', status: '' })

const todayStr = computed(() => new Date().toISOString().slice(0, 10))

function statusText(status) {
  const map = { NORMAL: '正常', LATE: '迟到', EARLY: '早退', LATE_EARLY: '迟到且早退', MISS: '缺卡' }
  return map[status] || '无记录'
}

async function loadToday() {
  records.value = await getMyRecords(new Date().toISOString().slice(0, 7))
  const row = records.value.find(r => r.workDate === todayStr.value)
  if (row) {
    today.checkInTime = row.checkInTime || ''
    today.checkOutTime = row.checkOutTime || ''
    today.status = row.status || ''
  }
}

async function onCaptured(image) {
  try {
    const data = await checkinByFace(image)
    result.value = {
      title: data.checkOutTime ? '签退成功' : '签到成功',
      type: 'success',
      similarity: data.similarity
    }
    ElMessage.success('打卡成功')
    await loadToday()
  } catch (e) {
    result.value = { title: e.message || '打卡失败', type: 'error' }
  }
}

onMounted(loadToday)
</script>

<style scoped>
.page { padding: 8px; }
.result { margin-top: 16px; text-align: center; }
.sim { color: #666; margin-top: 8px; }
.tip { color: #999; font-size: 12px; margin-top: 12px; }
</style>
