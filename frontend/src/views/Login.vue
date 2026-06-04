<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { http } from '../api/http'

const router = useRouter()
const form = reactive({ username: 'admin', password: 'admin123', captcha: '1234', remember: true })

async function login() {
  const data = await http.post('/api/auth/login', form)
  localStorage.setItem('token', data.token)
  localStorage.setItem('user', JSON.stringify(data.user))
  router.push('/dashboard')
}
</script>

<template>
  <main class="login">
    <section class="login-box">
      <h1>FileManager Pro</h1>
      <p class="muted">企业级安全文件管理平台</p>
      <el-form :model="form" label-position="top">
        <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-form-item label="验证码"><el-input v-model="form.captcha" /></el-form-item>
        <el-checkbox v-model="form.remember">记住密码</el-checkbox>
        <el-button type="primary" class="login-button" @click="login">登录</el-button>
      </el-form>
    </section>
  </main>
</template>

<style scoped>
.login {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #eef2ff, #f8fafc 48%, #ecfeff);
}
.login-box {
  width: min(400px, calc(100vw - 32px));
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 28px;
  box-shadow: 0 18px 50px rgba(15, 23, 42, .12);
}
h1 { margin: 0 0 6px; }
.login-button { width: 100%; margin-top: 18px; }
</style>
