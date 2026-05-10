import axios from 'axios'
import JSONBig from 'json-bigint'

// 创建axios实例
const apiClient = axios.create({
  // 这里可以配置基础URL、超时时间等
  // baseURL: process.env.VUE_APP_API_BASE_URL || '/',
  timeout: 10000,
  // 使用JSONBig处理大数字ID
  transformResponse: [function (data) {
    try {
      // 尝试使用JSONBig解析JSON字符串
      return JSONBig({ storeAsString: true }).parse(data)
    } catch (e) {
      // 如果解析失败，返回原始数据
      return data
    }
  }]
})

// 请求拦截器
apiClient.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      // 如果token存在，添加到请求头
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    // 处理请求错误
    return Promise.reject(error)
  }
)

// 响应拦截器
apiClient.interceptors.response.use(
  response => {
    // 2xx 范围内的状态码都会触发该函数
    return response
  },
  error => {
    // 非2xx 范围内的状态码都会触发该函数
    if (error.response) {
      switch (error.response.status) {
        case 401:
          // 401 未授权
          console.error('未授权访问，清除登录信息并跳转到登录页')
          // 清除sessionStorage中的用户信息和localStorage中的token
          sessionStorage.removeItem('userInfo')
          localStorage.removeItem('token')
          // 跳转到登录页
          window.location.href = '/login'
          break
        case 403:
          // 403 禁止访问（无权限）
          console.error('无权限访问该资源')
          break
        case 404:
          // 404 资源不存在
          console.error('请求的资源不存在')
          break
        case 500:
          // 500 服务器错误
          console.error('服务器内部错误')
          break
        default:
          console.error(`请求错误，状态码：${error.response.status}`)
      }
    } else if (error.request) {
      // 请求已发送但没有收到响应
      console.error('网络错误，未收到响应')
    } else {
      // 在设置请求时发生错误
      console.error('请求配置错误：', error.message)
    }
    return Promise.reject(error)
  }
)

// 定义所有API接口
const API = {
  // 用户认证相关
  user: {
    login: '/user/login',
    register: '/user/reg',
    logout: '/user/logout',
    isLogin: '/user/isLogin',
    changePassword: '/user/change_password',
    changeUsername: '/user/change_username'
  },

  // 商品相关
  product: {
    list: '/product/list',
    detail: (id) => `/product/${id}`,
    insert: '/product/insert',
    update: '/product/update',
    delete: '/product/delete',
    count: '/product/count',
    admin: {
      list: '/product/admin/list_1',
      delete: '/product/admin/delete',
      update: '/product/admin/update',
      insert: '/product/admin/insert',
      count: '/product/admin/count',
      updateByIds1: '/product/admin/updateByIds_1',
      updateByIds2: '/product/admin/updateByIds_2'
    }
  },

  // 分类相关
  category: {
    listLevel1: '/category/list',
    listLevel2: '/category/list',
    list: '/category/list',
    admin: {
      delete: '/category/admin/delete',
      update: '/category/admin/update',
      insert: '/category/admin/insert'
    }
  },

  // 轮播图相关
  banner: {
    list: '/banner/list',
    admin: {
      update: '/banner/admin/update',
      insert: '/banner/admin/insert',
      delete: '/banner/admin/delete'
    }
  },

  // 员工管理相关
  admin: {
    list: '/user/admin/list',
    delete: '/user/admin/delete',
    detail: (id) => `/user/admin/${id}`,
    update: '/user/admin/update'
  }
}

// 导出API配置和axios实例
export { API, apiClient }