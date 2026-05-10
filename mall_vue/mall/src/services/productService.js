import { apiClient, API } from './api.js'

// 商品服务对象
const productService = {
  // 获取商品列表
  async getProducts(page = 1, size = 10, categoryId = '', name = '') {
    try {
      const response = await apiClient.get(API.product.list, {
        params: { page, size, categoryId, name }
      })
      return response
    } catch (error) {
      console.error('获取商品列表失败:', error)
      return { data: { data: [] } }
    }
  },

  // 获取商品数量
  async getProductCount(categoryId = null) {
    try {
      const response = await apiClient.get(API.product.count, {
        params: { categoryId }
      })
      return response.data.data || 0
    } catch (error) {
      console.error('获取商品数量失败:', error)
      return 0
    }
  },

  // 管理员获取商品数量
  async adminGetProductCount(categoryId = null) {
    try {
      const response = await apiClient.get(API.product.admin.count, {
        params: { categoryId }
      })
      return response.data.data || 0
    } catch (error) {
      console.error('获取商品数量失败:', error)
      return 0
    }
  },

  // 管理员获取商品列表
  async getAdminProducts(page = 1, size = 10, name = '') {
    try {
      const response = await apiClient.get(API.product.admin.list, {
        params: { page, size, name }
      })
      return response.data.data || []
    } catch (error) {
      console.error('管理员获取商品列表失败:', error)
      return []
    }
  },

  // 管理员删除商品
  async adminDeleteProduct(id) {
    try {
      const response = await apiClient.post(API.product.admin.delete, [id])
      return response.data
    } catch (error) {
      console.error('管理员删除商品失败:', error)
      return { code: 500, message: '删除商品失败' }
    }
  },

  // 管理员批量删除商品
  async adminBatchDeleteProducts(ids) {
    try {
      const response = await apiClient.post(API.product.admin.delete, ids)
      return response.data
    } catch (error) {
      console.error('管理员批量删除商品失败:', error)
      return { code: 500, message: '批量删除商品失败' }
    }
  },

  // 管理员更新商品
  async adminUpdateProduct(product) {
    try {
      const response = await apiClient.post(API.product.admin.update, product)
      return response.data
    } catch (error) {
      console.error('管理员更新商品失败:', error)
      return { code: 500, message: '更新商品失败' }
    }
  },

  // 管理员添加商品
  async adminAddProduct(product) {
    try {
      const response = await apiClient.post(API.product.admin.insert, product)
      return response.data
    } catch (error) {
      console.error('管理员添加商品失败:', error)
      return { code: 500, message: '添加商品失败' }
    }
  },

  // 管理员批量上架商品
  async adminBatchUpProducts(ids) {
    try {
      const response = await apiClient.post(API.product.admin.updateByIds1, ids)
      return response.data
    } catch (error) {
      console.error('管理员批量上架商品失败:', error)
      return { code: 500, message: '批量上架商品失败' }
    }
  },

  // 管理员批量下架商品
  async adminBatchDownProducts(ids) {
    try {
      const response = await apiClient.post(API.product.admin.updateByIds2, ids)
      return response.data
    } catch (error) {
      console.error('管理员批量下架商品失败:', error)
      return { code: 500, message: '批量下架商品失败' }
    }
  },

  // 根据ID获取商品详情
  async getProductById(id) {
    try {
      const response = await apiClient.get(API.product.detail(id))
      return response.data.data
    } catch (error) {
      console.error('获取商品详情失败:', error)
      return null
    }
  },

  // 添加商品
  async addProduct(product) {
    try {
      const response = await apiClient.post(API.product.insert, product)
      return response.data
    } catch (error) {
      console.error('添加商品失败:', error)
      return { code: 500, message: '添加商品失败' }
    }
  },

  // 更新商品
  async updateProduct(product) {
    try {
      const response = await apiClient.post(API.product.update, product)
      return response.data
    } catch (error) {
      console.error('更新商品失败:', error)
      return { code: 500, message: '更新商品失败' }
    }
  },

  // 删除商品
  async deleteProducts(ids) {
    try {
      const response = await apiClient.post(API.product.delete, ids)
      return response.data
    } catch (error) {
      console.error('删除商品失败:', error)
      return { code: 500, message: '删除商品失败' }
    }
  }
}

export default productService