<template>
  <el-card>
    <template #header>
      <div class="header">
        <span>月度考勤统计</span>
        <div>
          <el-date-picker v-model="month" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 160px" />
          <el-button type="primary" style="margin-left: 8px" @click="load">查询</el-button>
        </div>
      </div>
    </template>
    <el-table :data="rows" border stripe show-summary>
      <el-table-column prop="realName" label="姓名" width="140" />
      <el-table-column prop="days" label="出勤天数" width="110" />
      <el-table-column prop="normal" label="正常" width="100" />
      <el-table-column prop="late" label="迟到次数" width="110" />
      <el-table-column prop="early" label="早退次数" width="110" />
      <el-table-column prop="miss" label="缺卡次数" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getReport } from '../api'

const month = ref('')
const rows = ref([])

async function load() {
  rows.value = await getReport(month.value || undefined)
}

onMounted(load)
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
