<template>
  <div class="product-container">
    <h1>商品管理</h1>
    
    <!-- 搜索和添加按钮 -->
    <el-card shadow="hover" class="search-card">
      <div class="search-wrapper">
        <el-input 
          v-model="searchKeyword" 
          placeholder="请输入商品名称搜索" 
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
        <el-button type="success" @click="handleAdd">添加商品</el-button>
      </div>
    </el-card>
    
    <!-- 商品列表 -->
    <el-card shadow="hover" class="content-card">
      <template #header>
        <div class="card-header">
          <span>商品列表</span>
          <div class="batch-actions">
            <el-button 
              type="primary" 
              @click="handleBatchUp" 
              :disabled="selectedRows.length === 0"
            >
              批量上架 ({{ selectedRows.length }})
            </el-button>
            <el-button 
              type="warning" 
              @click="handleBatchDown" 
              :disabled="selectedRows.length === 0"
            >
              批量下架 ({{ selectedRows.length }})
            </el-button>
            <el-button 
              type="danger" 
              @click="handleBatchDelete" 
              :disabled="selectedRows.length === 0"
            >
              批量删除 ({{ selectedRows.length }})
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 商品表格 -->
      <el-table 
        :data="products" 
        stripe 
        style="width: 100%"
        @selection-change="handleSelectionChange"
        v-loading="loading"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="goodsId" label="ID" width="80" />
        <el-table-column prop="goodsName" label="商品名称" min-width="180" />
        <el-table-column prop="goodsCategoryId" label="分类ID" width="100" />
        <el-table-column prop="sellingPrice" label="售价" width="100">
          <template #default="scope">
            ¥{{ scope.row.sellingPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="原价" width="100">
          <template #default="scope">
            ¥{{ scope.row.originalPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="stockNum" label="库存" width="100" />
        <el-table-column prop="goodsSellStatus" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.goodsSellStatus === 1 ? 'success' : 'danger'">
              {{ scope.row.goodsSellStatus === 1 ? '上架' : '下架' }}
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
          :current-page="pagination.currentPage"
          :page-sizes="[5, 10, 20, 50]"
          :page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 添加/编辑商品对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      :before-close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品简介" prop="goodsIntro">
          <el-input 
            v-model="form.goodsIntro" 
            type="textarea" 
            placeholder="请输入商品简介" 
            rows="2"
          />
        </el-form-item>
        <el-form-item label="分类ID" prop="goodsCategoryId">
          <el-select v-model="form.goodsCategoryId" placeholder="请选择商品分类">
            <el-option
              v-for="category in categories"
              :key="category.categoryId"
              :label="category.categoryName"
              :value="category.categoryId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品主图" prop="goodsCoverImg">
          <el-upload
            class="upload-demo"
            :action="uploadUrl"
            :on-success="handleCoverUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeCoverUpload"
            :file-list="coverFileList"
            accept="image/*"
            list-type="picture"
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                只能上传jpg/png/jpeg文件，且不超过2MB
              </div>
            </template>
          </el-upload>
          <!-- 隐藏的输入框，用于存储上传后的URL -->
          <el-input v-model="form.goodsCoverImg" type="hidden" />
        </el-form-item>
        <el-form-item label="商品原价" prop="originalPrice">
          <el-input-number 
            v-model="form.originalPrice" 
            :min="0" 
            :step="1" 
            placeholder="请输入商品原价"
          />
        </el-form-item>
        <el-form-item label="商品售价" prop="sellingPrice">
          <el-input-number 
            v-model="form.sellingPrice" 
            :min="0" 
            :step="1" 
            placeholder="请输入商品售价"
          />
        </el-form-item>
        <el-form-item label="商品库存" prop="stockNum">
          <el-input-number 
            v-model="form.stockNum" 
            :min="0" 
            :step="1" 
            placeholder="请输入商品库存"
          />
        </el-form-item>
        <el-form-item label="商品标签" prop="tag">
          <el-input v-model="form.tag" placeholder="请输入商品标签" />
        </el-form-item>
        <el-form-item label="商品详情" prop="goodsDetailContent">
          <el-input 
            v-model="form.goodsDetailContent" 
            type="textarea" 
            placeholder="请输入商品详情" 
            rows="6"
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
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import productService from '../services/productService'
import categoryService from '../services/categoryService'

// 商品列表
const products = ref([])
const loading = ref(false)
const selectedRows = ref([])

// 搜索条件
const searchKeyword = ref('')

// 分类列表
const categories = ref([])

// 分页
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('添加商品')
const formRef = ref(null)
const form = ref({
  goodsId: null,
  goodsName: '',
  goodsIntro: '',
  goodsCategoryId: '',
  goodsCoverImg: '',
  goodsCarousel: '',
  goodsDetailContent: '',
  originalPrice: 0,
  sellingPrice: 0,
  stockNum: 0,
  tag: '',
  goodsSellStatus: 1
})

// 上传相关配置
const uploadUrl = ref('/common/admin/upload')
const coverFileList = ref([])

// 表单验证规则
const rules = ref({
  goodsName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 100, message: '商品名称长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  goodsCategoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  originalPrice: [
    { required: true, message: '请输入商品原价', trigger: 'blur' },
    { type: 'number', min: 0, message: '商品原价不能小于 0', trigger: 'blur' }
  ],
  sellingPrice: [
    { required: true, message: '请输入商品售价', trigger: 'blur' },
    { type: 'number', min: 0, message: '商品售价不能小于 0', trigger: 'blur' }
  ],
  stockNum: [
    { required: true, message: '请输入商品库存', trigger: 'blur' },
    { type: 'number', min: 0, message: '商品库存不能小于 0', trigger: 'blur' }
  ],
  goodsIntro: [
    { required: true, message: '请输入商品简介', trigger: 'blur' }
  ],
  goodsCoverImg: [
    { required: true, message: '请上传商品主图', trigger: 'change' }
  ]
})

// 上传前验证
const beforeCoverUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

// 商品主图上传成功处理
const handleCoverUploadSuccess = (response, file, fileList) => {
  if (response && response.data) {
    form.value.goodsCoverImg = response.data
    // 轮播图使用与主图相同的地址
    form.value.goodsCarousel = response.data
    coverFileList.value = fileList
    ElMessage.success('商品主图上传成功!')
  } else {
    ElMessage.error('商品主图上传失败!')
  }
}

// 上传失败处理
const handleUploadError = (error, file, fileList) => {
  ElMessage.error('文件上传失败，请重试!')
}

// 页面加载时初始化
onMounted(() => {
  loadCategories()
  loadProducts()
})

// 加载分类数据
const loadCategories = async () => {
  try {
    // 实际调用API获取分类数据
    const categoriesData = await categoryService.getAllCategories()
    categories.value = categoriesData
  } catch (error) {
    ElMessage.error('加载分类失败: ' + (error.response?.data?.message || error.message))
    // 加载失败时使用空数组
    categories.value = []
  }
}

// 加载商品数据
const loadProducts = async () => {
  try {
    loading.value = true
    // 1. 先调用count接口获取商品总数
    const productCount = await productService.adminGetProductCount()
    
    // 设置分页总数
    pagination.value.total = productCount || 0
    
    // 2. 调用API获取商品数据
    const productsData = await productService.getAdminProducts(
      pagination.value.currentPage,
      pagination.value.pageSize,
      searchKeyword.value // 添加搜索参数
    )
    products.value = productsData
  } catch (error) {
    ElMessage.error('加载商品失败: ' + (error.response?.data?.message || error.message))
    // 加载失败时使用空数组
    products.value = []
    pagination.value.total = 0
  } finally {
    loading.value = false
  }
}

// 搜索商品
const handleSearch = () => {
  pagination.value.currentPage = 1
  loadProducts()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  pagination.value.currentPage = 1
  loadProducts()
}

// 当前页码改变
const handleCurrentChange = (current) => {
  pagination.value.currentPage = current
  loadProducts()
}

// 选择行变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的商品')
    return
  }
  
  try {
    const ids = selectedRows.value.map(row => row.goodsId)
    // 调用API删除商品
    await productService.adminBatchDeleteProducts(ids)
    
    // 重新加载商品列表
    await loadProducts()
    selectedRows.value = []
    ElMessage.success('批量删除成功')
  } catch (error) {
    ElMessage.error('批量删除失败: ' + (error.response?.data?.message || error.message))
  }
}

// 删除商品
const handleDelete = async (row) => {
  try {
    // 调用API删除商品
    await productService.adminDeleteProduct(row.goodsId)
    
    // 重新加载商品列表
    await loadProducts()
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败: ' + (error.response?.data?.message || error.message))
  }
}

// 添加商品
const handleAdd = () => {
  dialogTitle.value = '添加商品'
  resetForm()
  dialogVisible.value = true
}

// 编辑商品
const handleEdit = (row) => {
  dialogTitle.value = '编辑商品'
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
    goodsId: null,
    goodsName: '',
    goodsIntro: '',
    goodsCategoryId: '',
    goodsCoverImg: '',
    goodsCarousel: '',
    goodsDetailContent: '',
    originalPrice: 0,
    sellingPrice: 0,
    stockNum: 0,
    tag: '',
    goodsSellStatus: 1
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
        if (form.value.goodsId) {
          // 编辑商品
          await productService.adminUpdateProduct(form.value)
          ElMessage.success('商品更新成功')
        } else {
          // 添加商品
          await productService.adminAddProduct(form.value)
          ElMessage.success('商品添加成功')
        }
        dialogVisible.value = false
        resetForm()
        // 重新加载商品列表
        await loadProducts()
      } catch (error) {
        ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
      }
    }
  })
}

// 批量上架
const handleBatchUp = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要上架的商品')
    return
  }
  
  try {
    const ids = selectedRows.value.map(row => row.goodsId)
    // 调用API批量上架商品
    await productService.adminBatchUpProducts(ids)
    
    // 重新加载商品列表
    await loadProducts()
    selectedRows.value = []
    ElMessage.success('批量上架成功')
  } catch (error) {
    ElMessage.error('批量上架失败: ' + (error.response?.data?.message || error.message))
  }
}

// 批量下架
const handleBatchDown = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要下架的商品')
    return
  }
  
  try {
    const ids = selectedRows.value.map(row => row.goodsId)
    // 调用API批量下架商品
    await productService.adminBatchDownProducts(ids)
    
    // 重新加载商品列表
    await loadProducts()
    selectedRows.value = []
    ElMessage.success('批量下架成功')
  } catch (error) {
    ElMessage.error('批量下架失败: ' + (error.response?.data?.message || error.message))
  }
}
</script>

<style scoped>
.product-container {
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

.batch-actions {
  display: flex;
  gap: 10px;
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