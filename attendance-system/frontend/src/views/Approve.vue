<template>
  <el-card>
    <template #header>审批中心（本部门员工申请）</template>
    <el-table :data="list" border stripe>
      <el-table-column label="类型" width="90">
        <template #default="{ row }">{{ typeText(row.type) }}</template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="180" />
      <el-table-column prop="endTime" label="结束时间" width="180" />
      <el-table-column prop="reason" label="理由" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'APPROVED' ? 'success' : row.status === 'REJECTED' ? 'danger' : 'info'">
            {{ statusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <template v-if="row.status === 'PENDING'">
            <el-button size="small" type="success" @click="handle(row, true)">通过</el-button>
            <el-button size="small" type="danger" @click="handle(row, false)">驳回</el-button>
          </template>
          <span v-else>已处理</span>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { approveApply, getPendingApplies } from '../api'

const list = ref([])

function typeText(t) {
  return { LEAVE: '请假', OVERTIME: '加班', FIX: '补卡' }[t] || t
}
function statusText(s) {
  return { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }[s] || s
}

async function load() {
  list.value = await getPendingApplies()
}

async function handle(row, pass) {
  const { value } = await ElMessageBox.prompt(pass ? '请输入审批意见（可留空）' : '请填写驳回原因', '审批', {
    inputValue: pass ? '同意' : '',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).catch(() => ({ value: null }))
  if (value === null) return
  await approveApply(row.id, { pass, remark: value })
  ElMessage.success('审批完成')
  await load()
}

onMounted(load)
</script>
