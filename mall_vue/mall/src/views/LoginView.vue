<template>
  <div class="login-container">
    <el-card shadow="hover" class="login-card">
      <template #header>
        <div class="card-header">
          <span>用户登录</span>
        </div>
      </template>
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="80px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入手机号或用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="验证码" prop="verifyCode">
          <div class="captcha-container">
            <el-input v-model="loginForm.verifyCode" placeholder="请输入验证码" class="captcha-input" />
            <img :src="captchaUrl" alt="验证码" class="captcha-image" @click="refreshCaptcha" />
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading">登录</el-button>
          <el-button @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import authService from '../services/authService'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)
const loginForm = ref({
  username: '12345678902',
  password: '123456',
  verifyCode: '33'
})

// 验证码图片URL
const captchaUrl = ref('')

// 刷新验证码
const refreshCaptcha = () => {
  // 添加时间戳防止缓存
  captchaUrl.value = `/common/captcha?t=${Date.now()}`
}

// 页面加载时获取验证码
onMounted(() => {
  refreshCaptcha()
})

const loginRules = ref({
  username: [
    { required: true, message: '请输入手机号或用户名', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        // 验证是否为手机号格式或用户名格式
        const phonePattern = /^1[3-9]\d{9}$/;
        const usernamePattern = /^[a-zA-Z0-9_]{3,20}$/;
        if (phonePattern.test(value) || usernamePattern.test(value)) {
          callback();
        } else {
          callback(new Error('请输入正确的手机号或用户名(3-20位字母、数字或下划线)'));
        }
      },
      trigger: 'blur'
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  verifyCode: [
    { required: false, message: '请输入验证码', trigger: 'blur' }
  ]
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate((valid) => {
    if (valid) {
        loading.value = true
        
        // 发送登录请求
        authService.login(loginForm.value.username, loginForm.value.password, loginForm.value.verifyCode)
          .then(response => {
          if (response.data.code === 200) {
            ElMessage.success('登录成功')
            let userInfo = response.data.data
            // 处理后端返回的用户信息格式
            if (typeof userInfo === 'string') {
              // 后端直接返回角色字符串的情况
              userInfo = { role: userInfo }
            }
            // 确保token被正确保存，检查response.data中是否有token
            if (response.data.token) {
              userInfo.token = response.data.token
            }
            // 使用authService保存用户信息，确保存储格式一致性
            authService.saveUserInfo(userInfo)
            // 根据用户角色重定向到不同页面
            if (userInfo.role === 'admin' || userInfo.role === 'ADMIN') {
              router.push('/employee')
            } else {
              router.push('/shop')
            }
          } else {
            ElMessage.error('登录失败: ' + response.data.message)
          }
        })
        .catch(error => {
          ElMessage.error('登录失败: ' + (error.response?.data?.message || error.message))
        })
        .finally(() => {
          loading.value = false
        })
    }
  })
}

const handleRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f7fa;
}

.login-card {
  width: 400px;
  padding: 20px;
}

.card-header {
  text-align: center;
  font-size: 20px;
  font-weight: bold;
}

.captcha-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

.captcha-input {
  flex: 1;
}

.captcha-image {
  width: 100px;
  height: 40px;
  cursor: pointer;
  border-radius: 4px;
}
</style>