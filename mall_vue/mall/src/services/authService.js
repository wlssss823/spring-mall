import { apiClient, API } from './api.js'
import { ElMessage } from 'element-plus'

// 认证服务对象
const authService = {
  // 登录
  login(username, password, verifyCode) {
    // 转换登录参数为multipart/form-data格式
    const formData = new FormData();
    formData.append('password', password);
    formData.append('verifyCode', verifyCode);
    // 根据输入内容自动判断是手机号还是用户名登录
    if (/^1[3-9]\d{9}$/.test(username)) {
      formData.append('phone', username);
    } else {
      formData.append('userName', username);
    }
    
    return apiClient.post(API.user.login, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  // 注册
  register(username, name, phone, password, password2, verifyCode) {
    // 使用JSON格式发送注册请求，注意字段名称要与后端AdminUser实体类匹配
    const requestData = {
      loginUserName: username,
      loginPassword: password,
      nickName: name,
      phone,
      verifyCode
    };
    
    return apiClient.post(API.user.register, requestData, {
      headers: {
        'Content-Type': 'application/json'
      }
    })
  },
  
  // 登出
  logout() {
    return apiClient.get(API.user.logout)
      .then(() => {
        // 清除本地存储的用户信息
        this.clearUserInfo()
        // 清除cookie
        this.clearCookie()
        ElMessage.success('登出成功')
      })
      .catch(error => {
        console.error('登出失败:', error)
        // 即使API调用失败，也清除本地存储和cookie
        this.clearUserInfo()
        this.clearCookie()
        ElMessage.success('登出成功')
      })
  },

  // 清除cookie
  clearCookie() {
    // 获取所有cookie
    const cookies = document.cookie.split(';')
    
    // 遍历所有cookie并清除
    for (let cookie of cookies) {
      const eqPos = cookie.indexOf('=')
      const name = eqPos > -1 ? cookie.substr(0, eqPos) : cookie
      // 设置过期时间为过去的时间，清除cookie
      document.cookie = name + '=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;'
    }
  },
  
  // 检查用户是否已登录（后端验证）
  async isLogin() {
    try {
      const response = await apiClient.get(API.user.isLogin)
      if (response.data.code === 200) {
        // 如果已登录，更新本地用户信息
        if (response.data.data) {
          let userInfo = response.data.data
          // 确保token被正确保存，检查response.data中是否有token
          if (response.data.token) {
            userInfo.token = response.data.token
          }
          this.saveUserInfo(userInfo)
        }
      } else {
        // 如果未登录，清除本地用户信息
        this.clearUserInfo()
      }
      return response.data
    } catch (error) {
      console.error('验证登录状态失败:', error)
      // 网络错误或其他错误，清除本地用户信息
      this.clearUserInfo()
      return { code: 500, message: '验证失败', data: null }
    }
  },
  
  // 保存用户信息到会话存储和token到localStorage
  saveUserInfo(userInfo) {
    sessionStorage.setItem('userInfo', JSON.stringify(userInfo))
    // 如果有token，也保存到localStorage
    if (userInfo.token) {
      localStorage.setItem('token', userInfo.token)
    }
  },
  
  // 获取会话存储的用户信息
  getUserInfo() {
    const userInfoStr = sessionStorage.getItem('userInfo')
    if (userInfoStr) {
      try {
        return JSON.parse(userInfoStr)
      } catch (e) {
        console.error('解析用户信息失败:', e)
        return null
      }
    }
    return null
  },
  
  // 清除会话存储的用户信息和localStorage的token
  clearUserInfo() {
    sessionStorage.removeItem('userInfo')
    localStorage.removeItem('token')
  },
  
  // 检查是否已登录（本地检查）
  isAuthenticated() {
    return !!this.getUserInfo()
  },
  
  // 检查是否已登录（后端检查并更新本地状态）
  async checkLoginStatus() {
    const result = await this.isLogin()
    return result.code === 200
  },
  
  // 获取用户角色
  getRole() {
    const userInfo = this.getUserInfo()
    return (userInfo?.role || 'user').toLowerCase()
  },
  
  // 检查是否为管理员
  isAdmin() {
    const role = this.getRole()
    return role === 'admin'
  },
  
  // 检查是否为员工
  isEmployee() {
    const role = this.getRole()
    return role === 'employee' // 已经在getRole()中转换为小写，直接检查即可
  },
  
  // 检查是否为普通用户
  isUser() {
    const role = this.getRole()
    return role === 'user' || role === '' || !this.isAdmin() && !this.isEmployee()
  },

  // 修改密码
  changePassword(originalPassword, newPassword) {
    // 转换修改密码参数为multipart/form-data格式
    const formData = new FormData()
    formData.append('originalPassword', originalPassword)
    formData.append('newPassword', newPassword)
    
    return apiClient.post(API.user.changePassword, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 修改昵称
  changeUsername(nickName, userInfo) {
    // 转换修改昵称参数为multipart/form-data格式
    const formData = new FormData()
    formData.append('nickName', nickName)
    // 添加用户ID，根据接口返回的字段名
    if (userInfo.loginUserId) {
      formData.append('loginUserId', userInfo.loginUserId)
    }
    // 兼容不同的用户ID字段名
    if (userInfo.adminUserId) {
      formData.append('adminUserId', userInfo.adminUserId)
    }
    
    return apiClient.post(API.user.changeUsername, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}

export default authService