<template>
  <div class="common-layout">
    <el-container style="height: 100vh;">
      <!-- 仅管理员显示侧边栏 -->
      <el-aside v-if="isAuthenticated && isAdmin" width="250px" class="aside-container">
        <div class="menu-container">
          <div class="logo">{{ isAdmin ? '管理后台' : '商城首页' }}</div>
          
          <!-- 普通用户菜单 -->
          <template v-if="!isAdmin">
            <router-link to="/shop" class="menu-item">商城首页</router-link>
            <router-link to="/cart" class="menu-item">购物车</router-link>
            <router-link to="/user-center" class="menu-item">个人中心</router-link>
          </template>
          
          <!-- 管理员菜单 -->
          <template v-else>
            <router-link to="/employee" class="menu-item">员工管理</router-link>
            <router-link to="/product" class="menu-item">商品管理</router-link>
            <router-link to="/category" class="menu-item">分类管理</router-link>
            <router-link to="/carousel" class="menu-item">轮播图管理</router-link>
            <router-link to="/user-center" class="menu-item">用户中心</router-link>
          </template>
          
          <div class="logout-item" @click="handleLogout">退出登录</div>
        </div>
      </el-aside>
      <el-container :class="['main-container', { 'without-aside': !isAuthenticated }]">
        <el-header class="header-container">
          <!-- 管理员后台：只显示logo和欢迎文本 -->
          <template v-if="isAuthenticated && isAdmin">
            <div class="admin-header-left">
              <!-- Logo -->
              <div class="logo-container">
                <img src="http://localhost:8080/banner-img/school.png" alt="莆田学院" class="logo-image" />
              </div>
              <span class="admin-welcome-text">{{ userInfo?.nickName || userInfo?.loginUserName || userInfo?.username || userInfo?.name || '管理员' }}</span>
            </div>
          </template>
          
          <!-- 普通用户界面：显示完整的头部内容 -->
          <template v-else>
            <!-- 左侧区域：logo、搜索框和商城首页链接 -->
            <div class="header-left">
              <!-- Logo -->
              <div class="logo-container">
                <img src="http://localhost:8080/banner-img/school.png" alt="莆田学院" class="logo-image" />
              </div>
              
              <!-- 搜索框 -->
              <div class="search-container">
                <el-input 
                  v-model="searchKeyword" 
                  placeholder="请输入商品名称搜索" 
                  class="search-input"
                  clearable
                  @keyup.enter="handleSearch"
                >
                  <template #append>
                    <el-button type="primary"  @click="handleSearch">
                      <el-icon><Search /></el-icon>
                      <span>搜索</span>
                    </el-button>
                  </template>
                </el-input>
              </div> 
              
              <!-- 商城首页链接 -->
              <router-link to="/shop" class="shop-link">商城首页</router-link>
            </div>
            
            <!-- 右侧区域：用户中心、购物车和登录注册按钮 -->
            <div class="user-info">
              <!-- 购物车按钮 -->
              <el-button 
                type="default" 
                @click="handleCart"
                class="cart-button"
              >
                <el-icon><ShoppingCart /></el-icon>
                <span>我的购物车</span>
              </el-button>
              
              <!-- 登录后显示用户中心和用户名 -->
              <template v-if="isAuthenticated">
                <!-- 用户中心链接 -->
                <router-link to="/user-center" class="user-center-link">
                  <el-button type="default">
                    <el-icon><User /></el-icon>
                    <span>用户中心</span>
                  </el-button>
                </router-link>
                
                <span class="welcome-text">你好，{{ userInfo?.nickName || userInfo?.loginUserName || userInfo?.username || userInfo?.name || '请登录' }}</span>
              </template>
              
              <!-- 未登录时显示登录注册按钮 -->
              <template v-else>
                <el-button type="primary" @click="handleLogin">登录</el-button>
                <el-button @click="handleRegister">免费注册</el-button>
              </template>
            </div>
          </template>
        </el-header>
        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import authService from '../services/authService'
import { ElMessage } from 'element-plus'
import { ShoppingCart, User, Search } from '@element-plus/icons-vue'

const router = useRouter()
const userInfo = ref(null)
const searchKeyword = ref('')

// 计算是否已登录
const isAuthenticated = computed(() => {
  return authService.isAuthenticated()
})

// 计算是否为管理员
const isAdmin = computed(() => {
  return authService.isAdmin()
})

// 获取用户信息
onMounted(async () => {
  // 先检查本地存储的用户信息
  userInfo.value = authService.getUserInfo()
  // 无论本地是否有用户信息，都尝试从后端验证登录状态
  try {
    await authService.isLogin()
    // 更新用户信息
    userInfo.value = authService.getUserInfo()
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
})

// 处理登录
const handleLogin = () => {
  router.push('/login')
}

// 处理注册
const handleRegister = () => {
  router.push('/register')
}

// 处理登出
const handleLogout = async () => {
  try {
    await authService.logout()
    // 登出后重新获取用户信息
    userInfo.value = authService.getUserInfo()
    
    // 管理员退出登录后跳转到商城首页
    if (isAdmin.value) {
      window.location.href = '/shop'
    } else {
      // 普通用户保持刷新页面行为
      window.location.reload()
    }
  } catch (error) {
    ElMessage.error('退出登录失败: ' + (error.response?.data?.message || error.message))
  }
}

// 处理搜索
const handleSearch = () => {
  // 跳转到商城首页并携带搜索关键词
  router.push({
    path: '/shop',
    query: { keyword: searchKeyword.value }
  })
}

// 处理购物车点击
const handleCart = () => {
  // 检查用户是否已登录
  if (!authService.isAuthenticated()) {
    // 未登录，跳转到登录页面
    router.push('/login')
    ElMessage.warning('请先登录后再查看购物车')
    return
  }
  // 已登录，跳转到购物车页面
  router.push('/cart')
}
</script>

<style scoped>
.common-layout {
  height: 100%;
}

.aside-container {
  background-color: #2e3b4e;
  color: white;
}

.menu-container {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.logo {
  font-size: 20px;
  font-weight: bold;
  color: white;
  margin-bottom: 30px;
  text-align: center;
}

.menu-item {
  display: block;
  padding: 12px 15px;
  margin-bottom: 8px;
  color: #b0b7c3;
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.logout-item {
  margin-top: auto;
  padding: 12px 15px;
  color: #b0b7c3;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.3s ease;
  text-align: center;
}

.logout-item:hover {
  background-color: #1f2d3d;
  color: white;
}

.menu-item:hover {
  background-color: #1f2d3d;
  color: white;
}

.menu-item.router-link-active {
  background-color: #007bff;
  color: white;
}

.main-container {
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.main-container.without-aside {
  margin-left: 0;
}

.header-container {
  background-color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  height: 100px;
}

/* 左侧区域样式 */
.header-left {
  display: flex;
  align-items: center;
  gap: 25px;
  height: 100%;
}

/* Logo 样式 */
.logo-container {
  display: flex;
  align-items: center;
  height: 100%;
}

.logo-image {
  width: 80px;
  height: 80px;
  object-fit: contain;
}

/* 搜索框样式 */
.search-container {
  display: flex;
  align-items: center;
}

.search-input {
  width: 300px;
}

/* 商城首页链接样式 */
.shop-link {
  color: #333;
  text-decoration: none;
  font-size: 16px;
  font-weight: bold;
  transition: all 0.3s ease;
}

.shop-link:hover {
  color: #007bff;
}

.user-info {
  font-size: 14px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 购物车按钮样式 */
.cart-button {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 用户中心链接样式 */
.user-center-link {
  text-decoration: none;
}

/* 欢迎文本样式 */
.welcome-text {
  margin-right: 10px;
  color: #666;
}

.el-main {
  padding: 20px;
  flex: 1;
  overflow-y: auto;
}

/* 管理员头部左侧区域样式 */
.admin-header-left {
  display: flex;
  align-items: center;
  gap: 15px;
  height: 100%;
  width: 100%;
}

/* 管理员欢迎文本样式 */
.admin-welcome-text {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}
</style>