<template>
  <div class="user-center-container">
    <h1>用户中心</h1>
    <div class="content-wrapper">
      <!-- 修改密码 -->
      <el-card shadow="hover" class="content-card">
        <template #header>
          <div class="card-header">
            <span>修改密码</span>
          </div>
        </template>
        <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="120px">
          <el-form-item label="原密码" prop="originalPassword">
            <el-input v-model="passwordForm.originalPassword" type="password" placeholder="请输入原密码" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleChangePassword" :loading="passwordLoading">保存修改</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 修改昵称 -->
      <el-card shadow="hover" class="content-card" style="margin-top: 20px;">
        <template #header>
          <div class="card-header">
            <span>修改昵称</span>
          </div>
        </template>
        <el-form :model="nameForm" :rules="nameRules" ref="nameFormRef" label-width="120px">
          <el-form-item label="昵称" prop="nickName">
            <el-input v-model="nameForm.nickName" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleChangeName" :loading="nameLoading">保存修改</el-button>
          </el-form-item>
        </el-form>
      </el-card>
      
      <!-- 退出登录 -->
      <el-card shadow="hover" class="content-card" style="margin-top: 20px;">
        <template #header>
          <div class="card-header">
            <span>安全设置</span>
          </div>
        </template>
        <el-form label-width="120px">
          <el-form-item>
            <el-button type="danger" @click="handleLogout">退出登录</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import authService from '../services/authService'

// 修改密码表单
const passwordFormRef = ref(null)
const passwordLoading = ref(false)
const passwordForm = ref({
  originalPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 修改昵称表单
const nameFormRef = ref(null)
const nameLoading = ref(false)
const nameForm = ref({
  nickName: ''
})

// 验证确认密码
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.value.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

// 修改密码表单验证规则
const passwordRules = ref({
  originalPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
})

// 修改昵称表单验证规则
const nameRules = ref({
  nickName: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur' }
  ]
})

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate((valid) => {
    if (valid) {
      passwordLoading.value = true
      
      // 发送修改密码请求
      authService.changePassword(passwordForm.value.originalPassword, passwordForm.value.newPassword)
        .then(response => {
          if (response.data.code === 200) {
            ElMessage.success('密码修改成功')
            // 清空表单
            passwordForm.value = {
              originalPassword: '',
              newPassword: '',
              confirmPassword: ''
            }
          } else {
            ElMessage.error('密码修改失败: ' + response.data.message)
          }
        })
        .catch(error => {
          ElMessage.error('密码修改失败: ' + (error.response?.data?.message || error.message))
        })
        .finally(() => {
          passwordLoading.value = false
        })
    }
  })
}

// 页面加载时获取用户信息
const loadUserInfo = () => {
  const userInfo = authService.getUserInfo()
  if (userInfo) {
    // 处理昵称，接口返回中可能没有nickName，使用用户名相关字段作为默认值
    nameForm.value.nickName = userInfo.nickName || userInfo.name || userInfo.loginUserName || userInfo.username || ''
  }
}

// 组件挂载时加载用户信息
onMounted(() => {
  loadUserInfo()
})

// 修改昵称
const handleChangeName = async () => {
  if (!nameFormRef.value) return
  await nameFormRef.value.validate((valid) => {
    if (valid) {
      nameLoading.value = true
      
      // 获取当前用户信息，用于构造请求参数
      const userInfo = authService.getUserInfo()
      
      // 发送修改昵称请求
      authService.changeUsername(nameForm.value.nickName, userInfo)
        .then(response => {
          if (response.data.code === 200) {
            ElMessage.success('昵称修改成功')
            // 更新本地用户信息
            const updatedUserInfo = authService.getUserInfo()
            if (updatedUserInfo) {
              // 更新昵称
              updatedUserInfo.nickName = nameForm.value.nickName
              authService.saveUserInfo(updatedUserInfo)
            }
          } else {
            ElMessage.error('昵称修改失败: ' + response.data.message)
          }
        })
        .catch(error => {
          ElMessage.error('昵称修改失败: ' + (error.response?.data?.message || error.message))
        })
        .finally(() => {
          nameLoading.value = false
        })
    }
  })
}

// 退出登录
const handleLogout = async () => {
  try {
    // 调用authService的logout方法
    await authService.logout()
    // 跳转到商城首页
    window.location.href = '/shop'
  } catch (error) {
    ElMessage.error('退出登录失败: ' + (error.response?.data?.message || error.message))
  }
}
</script>

<style scoped>
.user-center-container {
  padding: 20px;
}

.content-wrapper {
  max-width: 800px;
}

.content-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>