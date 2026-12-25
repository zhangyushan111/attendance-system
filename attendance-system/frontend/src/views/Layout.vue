<template>
  <el-container class="layout">
    <el-aside width="200px" class="aside">
      <div class="logo">考勤系统</div>
      <el-menu :default-active="activePath" router background-color="#1f3a5f" text-color="#d6e2ee" active-text-color="#ffd04b">
        <el-menu-item v-for="m in menus" :key="m.path" :index="'/' + m.path">{{ m.title }}</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="title">{{ currentTitle }}</span>
        <span class="user">
          {{ store.realName }}（{{ roleText }}）
          <el-button link type="primary" @click="logout">退出</el-button>
        </span>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const store = useUserStore()
const route = useRoute()
const router = useRouter()

const allMenus = [
  { path: 'checkin', title: '刷脸打卡', roles: ['employee', 'supervisor', 'hr', 'admin'] },
  { path: 'face', title: '人脸录入', roles: ['employee', 'supervisor', 'hr', 'admin'] },
  { path: 'records', title: '我的考勤', roles: ['employee', 'supervisor', 'hr', 'admin'] },
  { path: 'leave', title: '请假与加班', roles: ['employee', 'supervisor', 'hr', 'admin'] },
  { path: 'approve', title: '审批中心', roles: ['supervisor', 'hr'] },
  { path: 'report', title: '考勤报表', roles: ['supervisor', 'hr', 'admin'] },
  { path: 'manage', title: '员工与组织', roles: ['hr', 'admin'] }
]

const menus = computed(() => allMenus.filter(m => m.roles.includes(store.role)))
const activePath = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '考勤系统')
const roleText = computed(() => ({ employee: '员工', supervisor: '部门主管', hr: '人事管理员', admin: '系统管理员' }[store.role] || '用户'))

function logout() {
  store.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100%; }
.aside { background: #1f3a5f; }
.logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 18px; font-weight: 600; letter-spacing: 2px; }
.aside :deep(.el-menu) { border-right: none; }
.header { background: #fff; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #eee; }
.header .title { font-size: 16px; font-weight: 600; color: #1f3a5f; }
.header .user { color: #666; }
</style>
