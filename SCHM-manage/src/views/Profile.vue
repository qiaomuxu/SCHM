<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span>个人信息</span></template>
          <div class="profile-center">
            <el-avatar :size="80" :icon="UserFilled" />
            <h3>{{ authStore.user?.realName || authStore.user?.username }}</h3>
            <el-tag>{{ authStore.user?.userType === 'ADMIN' ? '管理员' : authStore.user?.userType }}</el-tag>
          </div>
          <el-divider />
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户名">{{ authStore.user?.username }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ authStore.user?.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ authStore.user?.realName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ GENDER_MAP[authStore.user?.gender] || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="hover" style="margin-bottom: 20px;">
          <template #header><span>修改个人信息</span></template>
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px" style="max-width: 450px;">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="infoForm.realName" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="infoForm.phone" />
            </el-form-item>
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="infoForm.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
                <el-radio :value="0">未知</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="infoSaving" @click="handleSaveInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="hover">
          <template #header><span>修改密码</span></template>
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 450px;">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="pwdSaving" @click="handleChangePwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth.js'
import { updateUserInfo, updatePassword, getUserInfo } from '@/api/auth.js'
import { GENDER_MAP } from '@/utils/index.js'
import { ElMessage } from 'element-plus'

const authStore = useAuthStore()
const infoFormRef = ref(null)
const pwdFormRef = ref(null)
const infoSaving = ref(false)
const pwdSaving = ref(false)

const infoForm = ref({
  realName: '',
  phone: '',
  gender: 0
})

const pwdForm = ref({
  oldPassword: '',
  newPassword: ''
})

const infoRules = {}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }]
}

onMounted(() => {
  const u = authStore.user
  if (u) {
    infoForm.value = { realName: u.realName || '', phone: u.phone || '', gender: u.gender ?? 0 }
  }
})

async function handleSaveInfo() {
  const valid = await infoFormRef.value.validate().catch(() => false)
  if (!valid) return
  infoSaving.value = true
  try {
    await updateUserInfo(infoForm.value)
    ElMessage.success('个人信息已更新')
    // 刷新用户信息
    const userRes = await getUserInfo()
    authStore.user = userRes.data
    localStorage.setItem('admin_user', JSON.stringify(authStore.user))
  } finally {
    infoSaving.value = false
  }
}

async function handleChangePwd() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  pwdSaving.value = true
  try {
    await updatePassword(pwdForm.value)
    ElMessage.success('密码修改成功')
    pwdForm.value = { oldPassword: '', newPassword: '' }
  } finally {
    pwdSaving.value = false
  }
}
</script>

<style scoped>
.profile-center {
  text-align: center;
  padding: 20px 0;
}
.profile-center h3 {
  margin: 12px 0 8px;
}
</style>
