import { apiClient, API } from './api.js'

// 购物车服务对象
const cartService = {
  // 获取购物车列表
  async getCartList(page = 1, size = 10) {
    try {
      const response = await apiClient.get('/cart/list', {
        params: { page, size }
      })
      return response.data || []
    } catch (error) {
      console.error('获取购物车列表失败:', error)
      return []
    }
  },
  
  // 获取购物车数量
  async getCartCount() {
    try {
      const response = await apiClient.get('/cart/count')
      return response.data || 0
    } catch (error) {
      console.error('获取购物车数量失败:', error)
      return 0
    }
  },

  // 更新购物车
  async updateCart(cart) {
    try {
      const response = await apiClient.post('/cart/update', cart)
      return response.data
    } catch (error) {
      console.error('更新购物车失败:', error)
      return { code: 500, message: '更新购物车失败' }
    }
  },

  // 删除购物车
  async deleteCart(ids) {
    try {
      // 确保传递的数据是ID数组格式
      const cartIds = Array.isArray(ids) ? ids : [ids]
      // 后端接口期望接收一个ID列表的JSON格式
      const response = await apiClient.post('/cart/delete', cartIds)
      return response.data
    } catch (error) {
      console.error('删除购物车失败:', error)
      return { code: 500, message: '删除购物车失败' }
    }
  },

  // 添加购物车
  async addCart(cart) {
    try {
      const response = await apiClient.post('/cart/insert', cart)
      return response.data
    } catch (error) {
      console.error('添加购物车失败:', error)
      return { code: 500, message: '添加购物车失败' }
    }
  }
}

export default cartService