<template>
  <el-card>
    <template #header>请假 / 加班 / 补卡申请</template>
    <el-form :model="form" inline label-width="80px">
      <el-form-item label="类型">
        <el-select v-model="form.type" style="width: 140px">
          <el-option label="请假" value="LEAVE" />
          <el-option label="加班" value="OVERTIME" />
          <el-option label="补卡" value="FIX" />
        </el-select>
      </el-form-item>
      <el-form-item label="开始时间">
        <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" />
      </el-form-item>
      <el-form-item label="结束时间">
        <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" />
      </el-form-item>
      <el-form-item label="理由" style="width: 320px">
        <el-input v-model="form.reason" placeholder="请填写申请理由" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submit">提交申请</el-button>
      </el-form-item>
    </el-form>

    <el-divider />

    <el-table :data="list" border stripe>
      <el-table-column label="类型" width="100">
        <template #default="{ row }">{{ typeText(row.type) }}</template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="180" />
      <el-table-column prop="endTime" label="结束时间" width="180" />
      <el-table-column prop="reason" label="理由" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 'APPROVED' ? 'success' : row.status === 'REJECTED' ? 'danger' : 'info'">
            {{ statusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="approveRemark" label="审批意见" width="180" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyApplies, submitApply } from '../api'

const list = ref([])
const form = reactive({ type: 'LEAVE', startTime: '', endTime: '', reason: '' })

function typeText(t) {
  return { LEAVE: '请假', OVERTIME: '加班', FIX: '补卡' }[t] || t
}
function statusText(s) {
  return { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }[s] || s
}

async function load() {
  list.value = await getMyApplies()
}

async function submit() {
  if (!form.startTime || !form.endTime) {
    ElMessage.warning('请选择起止时间')
    return
  }
  await submitApply(form)
  ElMessage.success('提交成功，等待主管审批')
  form.reason = ''
  await load()
}

onMounted(load)
</script>
