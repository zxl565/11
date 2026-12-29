<template>
  <div class="profile-page">
    <el-row :gutter="18">
      <!-- 左侧：个人资料与头像 -->
      <el-col :span="10">
        <el-card shadow="never" v-loading="loading">
          <template #header><span>个人资料</span></template>

          <div class="avatar-box">
            <el-avatar :size="88" :src="userStore.avatar || undefined" class="avatar-img">
              {{ userStore.username.charAt(0).toUpperCase() }}
            </el-avatar>
            <el-upload
              :show-file-list="false"
              :http-request="handleAvatarUpload"
              accept="image/*"
            >
              <el-button type="primary" size="small" :loading="uploading">更换头像</el-button>
            </el-upload>
            <span class="tip">支持 jpg/jpeg/png/gif/webp，不超过 5MB</span>
          </div>

          <el-form label-width="70px">
            <el-form-item label="账号">
              <el-input :model-value="userStore.username" disabled />
            </el-form-item>
            <el-form-item label="角色">
              <el-tag :type="userStore.isAdmin ? 'danger' : 'info'">{{ userStore.role }}</el-tag>
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" maxlength="100" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 右侧：修改密码 -->
      <el-col :span="14">
        <el-card shadow="never">
          <template #header><span>修改密码</span></template>
          <el-form
            ref="pwdFormRef"
            :model="pwdForm"
            :rules="pwdRules"
            label-width="90px"
            style="max-width: 420px"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="6-20 位" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="changing" @click="submitPassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { fetchProfileApi, updateProfileApi, uploadAvatarApi, updatePasswordApi } from '@/api/user'

const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const changing = ref(false)

// 个人资料表单
const profileForm = reactive({ email: '' })

// 修改密码表单与校验规则
const pwdFormRef = ref()
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度需为 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

// 页面加载：拉取资料回填，并同步头像到全局状态
onMounted(async () => {
  loading.value = true
  try {
    const data = await fetchProfileApi()
    profileForm.email = data.email || ''
    if (data.avatar) userStore.setAvatar(data.avatar)
  } finally {
    loading.value = false
  }
})

// 保存个人资料
async function saveProfile() {
  const email = profileForm.email.trim()
  if (!email) {
    ElMessage.warning('请输入邮箱')
    return
  }
  if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)) {
    ElMessage.warning('邮箱格式不正确')
    return
  }
  saving.value = true
  try {
    await updateProfileApi({ email })
    ElMessage.success('个人资料保存成功')
  } finally {
    saving.value = false
  }
}

// 自定义头像上传：前端先做类型与大小校验，再调用上传接口
async function handleAvatarUpload(options) {
  const file = options.file
  if (!file.type || !file.type.startsWith('image/')) {
    ElMessage.error('只允许上传图片文件')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('头像图片不能超过 5MB')
    return
  }
  uploading.value = true
  try {
    const data = await uploadAvatarApi(file)
    userStore.setAvatar(data.avatar)
    ElMessage.success('头像上传成功')
  } finally {
    uploading.value = false
  }
}

// 提交修改密码
async function submitPassword() {
  await pwdFormRef.value.validate()
  if (pwdForm.newPassword === pwdForm.oldPassword) {
    ElMessage.warning('新密码不能与原密码相同')
    return
  }
  changing.value = true
  try {
    await updatePasswordApi({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，下次登录请使用新密码')
    pwdFormRef.value.resetFields()
  } finally {
    changing.value = false
  }
}
</script>

<style scoped>
.profile-page {
  padding: 4px;
}
.avatar-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  margin-bottom: 18px;
}
.avatar-img {
  background: #409eff;
  font-size: 30px;
}
.tip {
  font-size: 12px;
  color: #909399;
}
</style>
