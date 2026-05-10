import { apiClient, API } from './api.js'

// 分类服务
export default {
  // 获取一级分类列表
  getLevel1Categories(page = 1, size = 10) {
    return apiClient.get(API.category.listLevel1, {
      params: { page, size }
    })
  },
  
  // 获取下级分类列表
  getChildCategories(categoryId, page = 1, size = 10) {
    return apiClient.get(API.category.listLevel2, {
      params: { page, size, categoryId }
    })
  },
  
  // 获取完整的多级分类树
  async getCategoryTree() {
    try {
      // 首先获取所有一级分类
      const level1Response = await this.getLevel1Categories(1, 100) // 获取足够多的一级分类
      const level1Categories = level1Response.data.data || []
      
      // 递归获取所有级别的子分类
      const buildCategoryTree = async (categories) => {
        return await Promise.all(
          categories.map(async category => {
            // 获取当前分类的子分类
            const childResponse = await this.getChildCategories(category.categoryId, 1, 100)
            const children = childResponse.data.data || []
            
            // 如果有子分类，继续递归获取子分类的子分类
            if (children.length > 0) {
              return {
                ...category,
                children: await buildCategoryTree(children)
              }
            } else {
              return {
                ...category,
                children: []
              }
            }
          })
        )
      }
      
      // 构建完整的分类树
      const categoriesWithChildren = await buildCategoryTree(level1Categories)
      
      return categoriesWithChildren
    } catch (error) {
      console.error('获取分类树失败:', error)
      return []
    }
  },

  // 获取所有分类列表
  async getAllCategories() {
    try {
      const response = await apiClient.get(API.category.list)
      return response.data.data || []
    } catch (error) {
      console.error('获取所有分类列表失败:', error)
      return []
    }
  },

  // 管理员获取分类列表（带分页和搜索）
  async getAdminCategories(page = 1, size = 10, name = '') {
    try {
      // 添加管理员专用接口路径（如果后端提供）
      const response = await apiClient.get('/category/admin/list', {
        params: { page, size, name }
      })
      return response
    } catch (error) {
      // 如果管理员接口不存在，回退到普通接口
      console.error('使用管理员分类接口失败，回退到普通接口:', error)
      try {
        const response = await apiClient.get(API.category.list, {
          params: { page, size, name }
        })
        return response
      } catch (error) {
        console.error('管理员获取分类列表失败:', error)
        return { data: { data: [], total: 0 } }
      }
    }
  },

  // 管理员删除分类
  async adminDeleteCategory(id) {
    try {
      // 确保传递的数据是ID数组格式
      const categoryIds = Array.isArray(id) ? id : [id]
      // 后端接口期望接收一个ID列表的JSON格式
      const response = await apiClient.post(API.category.admin.delete, categoryIds)
      return response.data
    } catch (error) {
      console.error('管理员删除分类失败:', error)
      return { code: 500, message: '删除分类失败' }
    }
  },

  // 管理员批量删除分类
  async adminBatchDeleteCategories(ids) {
    try {
      const response = await apiClient.post(API.category.admin.delete, ids)
      return response.data
    } catch (error) {
      console.error('管理员批量删除分类失败:', error)
      return { code: 500, message: '批量删除分类失败' }
    }
  },

  // 管理员更新分类
  async adminUpdateCategory(category) {
    try {
      const response = await apiClient.post(API.category.admin.update, category)
      return response.data
    } catch (error) {
      console.error('管理员更新分类失败:', error)
      return { code: 500, message: '更新分类失败' }
    }
  },

  // 管理员添加分类
  async adminAddCategory(category) {
    try {
      const response = await apiClient.post(API.category.admin.insert, category)
      return response.data
    } catch (error) {
      console.error('管理员添加分类失败:', error)
      return { code: 500, message: '添加分类失败' }
    }
  }
}
