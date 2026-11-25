<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 左侧头像卡片 -->
      <el-col :span="8">
        <div class="profile-card">
          <div class="avatar-wrap">
            <el-avatar :size="100" :src="userInfo?.avatar" />
            <el-upload
              action="/api/file/upload/image"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="onAvatarSuccess"
              accept="image/*"
              class="avatar-upload"
            >
              <el-button size="small" type="primary">更换头像</el-button>
            </el-upload>
          </div>
          <h3>{{ userInfo?.name || userInfo?.username }}</h3>
          <p class="role-tag">
            <el-tag>{{ userInfo?.roleName || userInfo?.roleCode }}</el-tag>
          </p>
          <div class="info-list">
            <div class="info-item"><el-icon><User /></el-icon> 用户名：{{ userInfo?.username }}</div>
            <div class="info-item"><el-icon><Phone /></el-icon> 手机号：{{ userInfo?.phone || '未设置' }}</div>
            <div class="info-item"><el-icon><Message /></el-icon> 邮箱：{{ userInfo?.email || '未设置' }}</div>
            <div class="info-item"><el-icon><Clock /></el-icon> 注册时间：{{ formatTime(userInfo?.createTime) }}</div>
          </div>
        </div>
      </el-col>
      <!-- 右侧操作区 -->
      <el-col :span="16">
        <el-card>
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width:500px">
                <el-form-item label="昵称" prop="name">
                  <el-input v-model="infoForm.name" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="infoForm.email" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateInfo">保存</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width:500px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleChangePwd">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const activeTab = ref('info')
const infoRef = ref()
const pwdRef = ref()
const uploadHeaders = { Authorization: localStorage.getItem('token') || '' }

const infoForm = reactive({ name: '', phone: '', email: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const infoRules = {
  name: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) callback(new Error('两次密码不一致'))
  else callback()
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

watch(
  () => userInfo.value,
  (value) => {
    if (!value) return
    infoForm.name = value.name || ''
    infoForm.phone = value.phone || ''
    infoForm.email = value.email || ''
  },
  { immediate: true }
)

async function onAvatarSuccess(res) {
  if (res.code === 200) {
    await request.put('/api/user/avatar', { avatar: res.data })
    userStore.updateAvatar(res.data)
    ElMessage.success('头像更新成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

async function handleUpdateInfo() {
  const valid = await infoRef.value.validate().catch(() => false)
  if (!valid) return
  await request.put('/api/user/profile', infoForm)
  ElMessage.success('信息更新成功')
  await userStore.fetchUserInfo()
}

async function handleChangePwd() {
  const valid = await pwdRef.value.validate().catch(() => false)
  if (!valid) return
  await request.put('/api/user/password', { oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
  ElMessage.success('密码修改成功')
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
}
</script>

<style scoped>
.profile-page { padding: 0; }
.profile-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px 20px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,.06);
}
.avatar-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.profile-card h3 { margin-bottom: 8px; }
.role-tag { margin-bottom: 20px; }
.info-list { text-align: left; }
.info-item { padding: 8px 0; display: flex; align-items: center; gap: 8px; font-size: 14px; color: #606266; border-bottom: 1px solid #f0f0f0; }
</style>
