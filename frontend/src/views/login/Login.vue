<template>
  <div class="auth-shell login-shell">
    <section class="auth-hero">
      <div class="hero-copy">
        <span class="hero-badge">GKD Campus Clubs</span>
        <h1>广科大社团活动管理系统</h1>
        <p>广科大社团活动管理系统面向管理员、老师、社团负责人和学生，统一管理校内社团活动全流程。</p>
      </div>
      <div class="hero-metrics">
        <div class="metric-card">
          <strong>4 类角色</strong>
          <span>权限和菜单动态分发</span>
        </div>
        <div class="metric-card">
          <strong>全流程闭环</strong>
          <span>申请、审批、报名、签到、复盘</span>
        </div>
      </div>
    </section>

    <section class="auth-panel">
      <div class="panel-head">
        <p class="panel-kicker">欢迎回来</p>
        <h2>登录系统</h2>
        <span>使用账号密码进入工作台</span>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large" class="auth-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="handleLogin">进入系统</el-button>
        </el-form-item>
      </el-form>

      <div class="auth-footer">
        <span>还没有账号？</span>
        <router-link to="/register">前往注册</router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  background:
    linear-gradient(135deg, rgba(10, 59, 104, 0.96), rgba(18, 106, 173, 0.92)),
    url('@/assets/auth-theme.svg') center/cover no-repeat;
  font-family: 'Segoe UI Variable Text', 'Microsoft YaHei', sans-serif;
}
.auth-hero {
  padding: 72px 68px;
  color: #f5fbff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.hero-copy {
  max-width: 560px;
}
.hero-badge {
  display: inline-flex;
  align-items: center;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}
.hero-copy h1 {
  margin: 22px 0 18px;
  font-size: 46px;
  line-height: 1.18;
  font-weight: 700;
}
.hero-copy p {
  max-width: 500px;
  font-size: 17px;
  line-height: 1.75;
  color: rgba(245, 251, 255, 0.82);
}
.hero-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  max-width: 540px;
}
.metric-card {
  padding: 18px 20px;
  border-radius: 20px;
  background: rgba(6, 31, 58, 0.24);
  border: 1px solid rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(12px);
}
.metric-card strong {
  display: block;
  font-size: 18px;
  margin-bottom: 6px;
}
.metric-card span {
  color: rgba(245, 251, 255, 0.72);
  font-size: 13px;
  line-height: 1.6;
}
.auth-panel {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 48px;
  background: rgba(246, 251, 255, 0.96);
  backdrop-filter: blur(16px);
  width: 100%;
  max-width: 480px;
  justify-self: end;
}
.panel-head {
  margin-bottom: 28px;
}
.panel-kicker {
  margin: 0 0 8px;
  font-size: 13px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #3f7caf;
}
.panel-head h2 {
  margin: 0;
  font-size: 34px;
  color: #13344f;
}
.panel-head span {
  display: block;
  margin-top: 10px;
  color: #69859b;
}
.auth-form {
  max-width: 360px;
}
.auth-form :deep(.el-input__wrapper) {
  min-height: 46px;
  border-radius: 16px;
  box-shadow: 0 0 0 1px rgba(31, 92, 145, 0.08) inset;
}
.submit-btn {
  width: 100%;
  min-height: 50px;
  border-radius: 16px;
  border: none;
  background: linear-gradient(135deg, #0f5f98, #1787bf);
}
.auth-footer {
  margin-top: 10px;
  display: flex;
  gap: 8px;
  color: #69859b;
  font-size: 14px;
}
.auth-footer a {
  color: #0f5f98;
  text-decoration: none;
  font-weight: 600;
}
@media (max-width: 980px) {
  .auth-shell {
    grid-template-columns: 1fr;
  }
  .auth-hero {
    min-height: 360px;
    padding: 44px 26px 28px;
  }
  .hero-copy h1 {
    font-size: 34px;
  }
  .hero-metrics {
    grid-template-columns: 1fr;
  }
  .auth-panel {
    padding: 28px 20px 32px;
  }
}
</style>
