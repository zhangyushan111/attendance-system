<template>
  <el-card>
    <template #header>
      <div class="header">
        <span>我的考勤记录</span>
        <el-date-picker v-model="month" type="month" value-format="YYYY-MM" placeholder="选择月份" @change="load" />
      </div>
    </template>
    <el-table :data="records" border stripe>
      <el-table-column prop="workDate" label="日期" width="120" />
      <el-table-column prop="checkInTime" label="签到时间" width="180" />
      <el-table-column prop="checkOutTime" label="签退时间" width="180" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="tagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="source" label="打卡方式" width="120">
        <template #default="{ row }">{{ row.source === 'MANUAL' ? '补卡' : '人脸打卡' }}</template>
      </el-table-column>
      <el-table-column prop="similarity" label="比对相似度" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getMyRecords } from '../api'

const month = ref('')
const records = ref([])

function statusText(status) {
  const map = { NORMAL: '正常', LATE: '迟到', EARLY: '早退', LATE_EARLY: '迟到且早退', MISS: '缺卡' }
  return map[status] || '无记录'
}

function tagType(status) {
  if (status === 'NORMAL') return 'success'
  if (status === 'MISS') return 'danger'
  return 'warning'
}

async function load() {
  records.value = await getMyRecords(month.value || undefined)
}

onMounted(load)
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
