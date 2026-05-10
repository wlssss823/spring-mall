import { apiClient, API } from './api.js'

// 员工管理服务对象
const employeeService = {
  // 获取管理员列表
  async getAdmins(page = 1, size = 10) {
    try {
      const response = await apiClient.get(API.admin.list, {
        params: { page, size }
      })
      return response.data.data || []
    } catch (error) {
      console.error('获取管理员列表失败:', error)
      return []
    }
  },

  // 删除管理员
  async deleteAdmin(id) {
    try {
      const response = await apiClient.post(API.admin.delete, [id])
      return response.data
    } catch (error) {
      console.error('删除管理员失败:', error)
      return { code: 500, message: '删除管理员失败' }
    }
  },

  // 批量删除管理员
  async batchDeleteAdmins(ids) {
    try {
      const response = await apiClient.post(API.admin.delete, ids)
      return response.data
    } catch (error) {
      console.error('批量删除管理员失败:', error)
      return { code: 500, message: '批量删除管理员失败' }
    }
  },

  // 获取管理员详情
  async getAdminById(id) {
    try {
      const response = await apiClient.get(API.admin.detail(id))
      return response.data.data
    } catch (error) {
      console.error('获取管理员详情失败:', error)
      return null
    }
  },

  // 更新管理员
  async updateAdmin(admin) {
    try {
      const response = await apiClient.post(API.admin.update, admin)
      return response.data
    } catch (error) {
      console.error('更新管理员失败:', error)
      return { code: 500, message: '更新管理员失败' }
    }
  }
}

export default employeeService