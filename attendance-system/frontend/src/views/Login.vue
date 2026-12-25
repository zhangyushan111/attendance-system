<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>企业考勤签到系统</h2>
      <p class="sub">基于 Docker 与人脸识别</p>
      <el-form :model="form" label-width="0">
        <el-form-item>
          <el-input v-model="form.username" placeholder="账号" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" style="width: 100%" @click="doLogin">登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function doLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const data = await login(form)
    store.setLogin(data)
    ElMessage.success('登录成功')
    router.push('/checkin')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f3a5f, #2f6690);
}
.login-card { width: 380px; padding: 12px 8px; }
.login-card h2 { text-align: center; margin: 8px 0 4px; color: #1f3a5f; }
.sub { text-align: center; color: #888; margin-bottom: 24px; }
</style>
