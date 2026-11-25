<template>
  <div class="auth-shell register-shell">
    <section class="auth-hero">
      <div class="hero-copy">
        <span class="hero-badge">Join the Network</span>
        <h1>注册后即可参与校园社团活动，查看公告、报名活动并完成签到。</h1>
        <p>学生注册后将自动进入学生角色，可浏览活动、维护个人资料并查看参与记录。</p>
      </div>
      <div class="hero-points">
        <div>统一入口，覆盖社团活动全流程</div>
        <div>学号、年级、专业等信息一次录入</div>
        <div>蓝色主题视觉与校园活动场景统一</div>
      </div>
    </section>

    <section class="auth-panel register-panel">
      <div class="panel-head">
        <p class="panel-kicker">创建账号</p>
        <h2>学生注册</h2>
        <span>填写基础信息后即可进入系统</span>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" class="auth-form register-form">
        <el-row :gutter="14">
          <el-col :span="12"><el-form-item prop="username"><el-input v-model="form.username" placeholder="用户名" prefix-icon="User" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item prop="studentNo"><el-input v-model="form.studentNo" placeholder="学号" prefix-icon="Postcard" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="14">
          <el-col :span="12"><el-form-item prop="password"><el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password /></el-form-item></el-col>
          <el-col :span="12"><el-form-item prop="confirmPassword"><el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" prefix-icon="Lock" show-password /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="14">
          <el-col :span="12"><el-form-item prop="name"><el-input v-model="form.name" placeholder="姓名" prefix-icon="UserFilled" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item prop="phone"><el-input v-model="form.phone" placeholder="手机号" prefix-icon="Phone" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="14">
          <el-col :span="12">
            <el-form-item prop="gender">
              <el-select v-model="form.gender" placeholder="性别" style="width:100%">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="0" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item prop="grade">
              <el-select v-model="form.grade" placeholder="年级" style="width:100%">
                <el-option label="2021级" value="2021级" />
                <el-option label="2022级" value="2022级" />
                <el-option label="2023级" value="2023级" />
                <el-option label="2024级" value="2024级" />
                <el-option label="2025级" value="2025级" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item prop="major">
          <el-input v-model="form.major" placeholder="专业" prefix-icon="School" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">创建账号</el-button>
        </el-form-item>
      </el-form>

      <div class="auth-footer">
        <span>已有账号？</span>
        <router-link to="/login">返回登录</router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  name: '',
  studentNo: '',
  gender: null,
  grade: '',
  major: '',
  phone: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  grade: [{ required: true, message: '请选择年级', trigger: 'change' }],
  major: [{ required: true, message: '请输入专业', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await request.post('/api/auth/register', {
      username: form.username,
      password: form.password,
      name: form.name,
      studentNo: form.studentNo,
      gender: form.gender,
      grade: form.grade,
      major: form.major,
      phone: form.phone
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
  grid-template-columns: 1.08fr 0.92fr;
  background:
    linear-gradient(135deg, rgba(9, 48, 85, 0.96), rgba(15, 106, 165, 0.9)),
    url('@/assets/auth-theme.svg') center/cover no-repeat;
  font-family: 'Segoe UI Variable Text', 'Microsoft YaHei', sans-serif;
}
.auth-hero {
  padding: 70px 60px;
  color: #f3fbff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.hero-badge {
  display: inline-flex;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.2);
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}
.hero-copy h1 {
  margin: 22px 0 16px;
  max-width: 560px;
  font-size: 44px;
  line-height: 1.2;
}
.hero-copy p {
  max-width: 520px;
  color: rgba(243, 251, 255, 0.8);
  font-size: 17px;
  line-height: 1.74;
}
.hero-points {
  display: grid;
  gap: 12px;
  max-width: 520px;
}
.hero-points div {
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(5, 26, 47, 0.24);
  border: 1px solid rgba(255, 255, 255, 0.12);
}
.auth-panel {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 40px 42px;
  background: rgba(246, 251, 255, 0.97);
  width: 100%;
  max-width: 560px;
  justify-self: end;
}
.register-panel {
  padding-top: 34px;
  padding-bottom: 34px;
}
.panel-head {
  margin-bottom: 24px;
}
.panel-kicker {
  margin: 0 0 8px;
  color: #3f7caf;
  font-size: 13px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}
.panel-head h2 {
  margin: 0;
  font-size: 32px;
  color: #13344f;
}
.panel-head span {
  display: block;
  margin-top: 8px;
  color: #69859b;
}
.register-form :deep(.el-input__wrapper),
.register-form :deep(.el-select__wrapper) {
  min-height: 44px;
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
  margin-top: 8px;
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
    padding: 42px 24px 28px;
  }
  .hero-copy h1 {
    font-size: 32px;
  }
  .auth-panel {
    padding: 26px 18px 32px;
  }
}
</style>
