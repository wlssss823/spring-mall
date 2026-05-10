import { apiClient, API } from './api.js'

// 轮播图服务对象
const bannerService = {
  // 获取轮播图列表
  async getBanners(page = 1, size = 10) {
    try {
      // 添加管理员专用接口路径（如果后端提供）
      const response = await apiClient.get('/banner/admin/list', {
        params: { page, size }
      })
      return response.data.data || []
    } catch (error) {
      // 如果管理员接口不存在，回退到普通接口
      console.error('使用管理员轮播图接口失败，回退到普通接口:', error)
      try {
        const response = await apiClient.get(API.banner.list, {
          params: { page, size }
        })
        return response.data.data || []
      } catch (error) {
        console.error('获取轮播图列表失败:', error)
        return []
      }
    }
  },

  // 管理员更新轮播图
  async updateBanner(banner) {
    try {
      const response = await apiClient.post(API.banner.admin.update, banner)
      return response.data
    } catch (error) {
      console.error('更新轮播图失败:', error)
      return { code: 500, message: '更新轮播图失败' }
    }
  },

  // 管理员添加轮播图
  async addBanner(banner) {
    try {
      const response = await apiClient.post(API.banner.admin.insert, banner)
      return response.data
    } catch (error) {
      console.error('添加轮播图失败:', error)
      return { code: 500, message: '添加轮播图失败' }
    }
  },

  // 管理员删除轮播图
  async deleteBanner(id) {
    try {
      const response = await apiClient.post(API.banner.admin.delete, [id])
      return response.data
    } catch (error) {
      console.error('删除轮播图失败:', error)
      return { code: 500, message: '删除轮播图失败' }
    }
  }
}

export default bannerService