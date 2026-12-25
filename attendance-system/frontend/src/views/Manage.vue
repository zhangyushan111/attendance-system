<template>
  <el-card>
    <el-tabs v-model="tab">
      <!-- 员工管理 -->
      <el-tab-pane label="员工管理" name="user">
        <div class="toolbar">
          <el-input v-model="newUser.username" placeholder="登录账号" style="width: 150px" />
          <el-input v-model="newUser.realName" placeholder="姓名" style="width: 120px" />
          <el-select v-model="newUser.deptId" placeholder="部门" style="width: 140px">
            <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
          <el-select v-model="newUser.role" style="width: 140px">
            <el-option label="员工" value="employee" />
            <el-option label="部门主管" value="supervisor" />
            <el-option label="人事管理员" value="hr" />
            <el-option label="系统管理员" value="admin" />
          </el-select>
          <el-button type="primary" @click="createUser">新增</el-button>
        </div>

        <el-table :data="users" border stripe>
          <el-table-column prop="username" label="账号" width="150" />
          <el-table-column prop="realName" label="姓名" width="120" />
          <el-table-column label="角色" width="120">
            <template #default="{ row }">{{ roleText(row.role) }}</template>
          </el-table-column>
          <el-table-column label="部门" width="120">
            <template #default="{ row }">{{ deptName(row.deptId) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button size="small" @click="toggle(row)">{{ row.status === 1 ? '停用' : '启用' }}</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 部门管理 -->
      <el-tab-pane label="部门管理" name="dept">
        <div class="toolbar">
          <el-input v-model="newDept.name" placeholder="部门名称" style="width: 180px" />
          <el-button type="primary" @click="createDept">新增部门</el-button>
        </div>
        <el-table :data="depts" border stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="部门名称" />
        </el-table>
      </el-tab-pane>

      <!-- 人脸审核 -->
      <el-tab-pane label="人脸审核" name="face">
        <el-table :data="faces" border stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="userId" label="用户ID" width="100" />
          <el-table-column prop="createTime" label="提交时间" width="180" />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button size="small" type="success" @click="audit(row, true)">通过</el-button>
              <el-button size="small" type="danger" @click="audit(row, false)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addDept, addUser, auditFace, listDepts, listPendingFaces, listUsers, updateUserStatus } from '../api'

const tab = ref('user')
const users = ref([])
const depts = ref([])
const faces = ref([])
const newUser = reactive({ username: '', realName: '', deptId: null, role: 'employee' })
const newDept = reactive({ name: '' })

function roleText(r) {
  return { employee: '员工', supervisor: '部门主管', hr: '人事管理员', admin: '系统管理员' }[r] || r
}
function deptName(id) {
  return (depts.value.find(d => d.id === id) || {}).name || '-'
}

async function loadAll() {
  depts.value = await listDepts()
  users.value = await listUsers()
  faces.value = await listPendingFaces()
}

async function createUser() {
  if (!newUser.username || !newUser.realName) {
    ElMessage.warning('请填写账号和姓名')
    return
  }
  await addUser(newUser)
  ElMessage.success('新增成功（默认密码 123456）')
  newUser.username = ''
  newUser.realName = ''
  await loadAll()
}

async function toggle(row) {
  await updateUserStatus(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('已更新状态')
  await loadAll()
}

async function createDept() {
  if (!newDept.name) return
  await addDept({ name: newDept.name })
  newDept.name = ''
  await loadAll()
}

async function audit(row, pass) {
  let remark = ''
  if (!pass) {
    const { value } = await ElMessageBox.prompt('请填写驳回原因', '驳回人脸', { inputValue: '' }).catch(() => ({ value: null }))
    if (value === null) return
    remark = value
  }
  await auditFace(row.id, pass, remark)
  ElMessage.success('审核完成')
  await loadAll()
}

onMounted(loadAll)
</script>

<style scoped>
.toolbar { display: flex; gap: 8px; margin-bottom: 12px; }
</style>
