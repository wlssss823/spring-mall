<template>
  <div class="category-container">
    <h1>分类管理</h1>
    
    <!-- 搜索和添加按钮 -->
    <el-card shadow="hover" class="search-card">
      <div class="search-wrapper">
        <el-input 
          v-model="searchKeyword" 
          placeholder="请输入分类名称搜索" 
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
        <el-button type="success" @click="handleAdd">添加分类</el-button>
      </div>
    </el-card>
    
    <!-- 分类列表 -->
    <el-card shadow="hover" class="content-card">
      <template #header>
        <div class="card-header">
          <span>分类列表</span>
          <el-button type="danger" @click="handleBatchDelete" :disabled="selectedRows.length === 0">
            批量删除 ({{ selectedRows.length }})
          </el-button>
        </div>
      </template>
      
      <!-- 分类表格 -->
      <el-table 
        :data="categories" 
        stripe 
        style="width: 100%"
        @selection-change="handleSelectionChange"
        v-loading="loading"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="categoryId" label="ID" width="80" />
        <el-table-column prop="categoryName" label="分类名称" min-width="150" />
        <el-table-column prop="categoryLevel" label="分类级别" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.categoryLevel === 1 ? 'primary' : 'success'">
              {{ scope.row.categoryLevel === 1 ? '一级分类' : '二级分类' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="parentId" label="父分类ID" width="100" />
        <el-table-column prop="categoryRank" label="排序" width="100" />
        <el-table-column prop="isDeleted" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isDeleted === 0 ? 'success' : 'danger'">
              {{ scope.row.isDeleted === 0 ? '正常' : '已删除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <div style="display: flex; gap: 8px;">
              <el-button type="primary" @click="handleEdit(scope.row)" size="small">
                编辑
              </el-button>
              <el-button type="danger" @click="handleDelete(scope.row)" size="small">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          :current-page="pagination.current"
          :page-sizes="[5, 10, 20, 50]"
          :page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 添加/编辑分类对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :before-close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类级别" prop="categoryLevel">
          <el-select v-model="form.categoryLevel" placeholder="请选择分类级别">
            <el-option label="一级分类" value="1" />
            <el-option label="二级分类" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="父分类ID" prop="parentId">
          <el-select 
            v-model="form.parentId" 
            placeholder="请选择父分类" 
            :disabled="form.categoryLevel === 1"
          >
            <el-option
              v-for="category in parentCategories"
              :key="category.categoryId"
              :label="category.categoryName"
              :value="category.categoryId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="categoryRank">
          <el-input-number 
            v-model="form.categoryRank" 
            :min="0" 
            :step="1" 
            placeholder="请输入排序值" 
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleDialogClose">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import categoryService from '../services/categoryService'

// 分类列表
const categories = ref([])
const loading = ref(false)
const selectedRows = ref([])

// 搜索条件
const searchKeyword = ref('')

// 父分类列表（用于二级分类选择）
const parentCategories = ref([])

// 分页
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('添加分类')
const formRef = ref(null)
const form = ref({
  categoryId: null,
  categoryName: '',
  categoryLevel: 1,
  parentId: 0,
  categoryRank: 0,
  isDeleted: 0
})

// 表单验证规则
const rules = ref({
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 1, max: 50, message: '分类名称长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  categoryLevel: [
    { required: true, message: '请选择分类级别', trigger: 'change' }
  ],
  parentId: [
    {
      required: (rule, value, callback) => {
        if (form.value.categoryLevel === 2 && value === 0) {
          callback(new Error('二级分类必须选择父分类'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ],
  categoryRank: [
    { required: true, message: '请输入排序值', trigger: 'blur' },
    { type: 'number', min: 0, message: '排序值不能小于 0', trigger: 'blur' }
  ]
})

// 页面加载时初始化
onMounted(() => {
  loadCategories()
})

// 加载分类数据
const loadCategories = async () => {
  try {
    loading.value = true
    // 调用API获取分类数据，添加name模糊查询参数
    const response = await categoryService.getAdminCategories(
      pagination.value.current,
      pagination.value.pageSize,
      searchKeyword.value || undefined
    )
    categories.value = response.data.data
    
    // 正确设置分页总数
    // 检查后端返回的数据结构，设置正确的total值
    pagination.value.total = response.data.total || response.data.data?.total || response.data.data.length * 10
    
    // 更新父分类列表（只包含一级分类）
    parentCategories.value = response.data.data.filter(category => category.categoryLevel === 1)
  } catch (error) {
    ElMessage.error('加载分类失败: ' + (error.response?.data?.message || error.message))
    // 加载失败时使用空数组
    categories.value = []
    pagination.value.total = 0
    parentCategories.value = []
  } finally {
    loading.value = false
  }
}

// 搜索分类
const handleSearch = () => {
  pagination.value.current = 1
  loadCategories()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  pagination.value.current = 1
  loadCategories()
}

// 当前页码改变
const handleCurrentChange = (current) => {
  pagination.value.current = current
  loadCategories()
}

// 选择行变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的分类')
    return
  }
  
  try {
    const ids = selectedRows.value.map(row => row.categoryId)
    // 调用API删除分类
    await categoryService.adminBatchDeleteCategories(ids)
    
    // 重新加载分类列表
    await loadCategories()
    selectedRows.value = []
    ElMessage.success('批量删除成功')
  } catch (error) {
    ElMessage.error('批量删除失败: ' + (error.response?.data?.message || error.message))
  }
}

// 删除单个分类
const handleDelete = async (row) => {
  try {
    // 调用API删除分类
    await categoryService.adminDeleteCategory(row.categoryId)
    
    // 重新加载分类列表
    await loadCategories()
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败: ' + (error.response?.data?.message || error.message))
  }
}

// 添加分类
const handleAdd = () => {
  dialogTitle.value = '添加分类'
  resetForm()
  dialogVisible.value = true
}

// 编辑分类
const handleEdit = (row) => {
  dialogTitle.value = '编辑分类'
  // 深拷贝行数据到表单
  form.value = JSON.parse(JSON.stringify(row))
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  form.value = {
    categoryId: null,
    categoryName: '',
    categoryLevel: 1,
    parentId: 0,
    categoryRank: 0,
    isDeleted: 0
  }
}

// 关闭对话框
const handleDialogClose = () => {
  resetForm()
  dialogVisible.value = false
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.value.categoryId) {
          // 编辑分类
          await categoryService.adminUpdateCategory(form.value)
          ElMessage.success('分类更新成功')
        } else {
          // 添加分类
          await categoryService.adminAddCategory(form.value)
          ElMessage.success('分类添加成功')
        }
        dialogVisible.value = false
        resetForm()
        // 重新加载分类列表
        await loadCategories()
      } catch (error) {
        ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
      }
    }
  })
}
</script>

<style scoped>
.category-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-wrapper {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-input {
  width: 300px;
}

.content-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  text-align: right;
}
</style>