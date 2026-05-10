<template>
  <div class="carousel-container">
    <h1>轮播图管理</h1>
    <el-card shadow="hover" class="content-card">
      <template #header>
        <div class="card-header">
          <span>轮播图列表</span>
          <el-button type="primary" @click="handleAdd">添加轮播图</el-button>
        </div>
      </template>
      
      <!-- 轮播图列表 -->
      <el-table :data="banners" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="imgUrl" label="轮播图URL" min-width="200" />
        <el-table-column prop="bannerHref" label="跳转链接" min-width="200" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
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
    </el-card>
    
    <!-- 添加/编辑轮播图对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :before-close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="轮播图名称" prop="bannerName">
          <el-input v-model="form.bannerName" placeholder="请输入轮播图名称" />
        </el-form-item>
        <el-form-item label="轮播图URL" prop="imgUrl">
          <el-upload
            class="upload-demo"
            :action="uploadUrl"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :file-list="fileList"
            accept="image/*"
            list-type="picture"
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                只能上传jpg/png/jpeg文件，且不超过10MB
              </div>
            </template>
          </el-upload>
          <!-- 隐藏的输入框，用于存储上传后的URL -->
          <el-input v-model="form.imgUrl" type="hidden" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" placeholder="请输入轮播图描述" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number 
            v-model="form.sort" 
            :min="0" 
            :step="1" 
            placeholder="请输入排序值" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="跳转链接" prop="bannerHref">
          <el-input v-model="form.bannerHref" placeholder="请输入跳转链接" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
          <span style="margin-left: 10px;">{{ form.status === 1 ? '正常' : '停用' }}</span>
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
import bannerService from '../services/bannerService'

// 轮播图列表
const banners = ref([])
const loading = ref(false)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('添加轮播图')
const formRef = ref(null)
const form = ref({
  bannerId: null,
  bannerName: '',
  imgUrl: '',
  description: '',
  bannerHref: '',
  sort: 0,
  status: 1,
  isDel: 0
})

// 表单验证规则
const rules = ref({
  bannerName: [
    { required: true, message: '请填写轮播图名称', trigger: 'blur' }
  ],
  imgUrl: [
    { required: true, message: '请上传轮播图', trigger: 'change' }
  ],
  sort: [
    { required: true, message: '请输入排序值', trigger: 'blur' },
    { type: 'number', min: 0, message: '排序值不能小于 0', trigger: 'blur' }
  ]
})

// 上传相关配置
const uploadUrl = ref('/common/admin/upload')
const fileList = ref([])

// 页面加载时初始化
onMounted(() => {
  loadBanners()
})

// 加载轮播图数据
const loadBanners = async () => {
  try {
    loading.value = true
    // 调用bannerService获取轮播图数据
    const bannerData = await bannerService.getBanners(1, 10)
    // 处理不同接口返回的数据结构
    banners.value = bannerData.records || bannerData || []
  } catch (error) {
    ElMessage.error('加载轮播图失败: ' + (error.response?.data?.message || error.message))
  } finally {
    loading.value = false
  }
}

// 上传前验证
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('上传图片大小不能超过 10MB!')
    return false
  }
  return true
}

// 上传成功处理
const handleUploadSuccess = (response, file, fileList) => {
  if (response && response.data) {
    form.value.imgUrl = response.data
    fileList.value = fileList
    ElMessage.success('轮播图上传成功!')
  } else {
    ElMessage.error('轮播图上传失败!')
  }
}

// 上传失败处理
const handleUploadError = (error, file, fileList) => {
  ElMessage.error('文件上传失败，请重试!')
}

// 添加轮播图
const handleAdd = () => {
  dialogTitle.value = '添加轮播图'
  resetForm()
  dialogVisible.value = true
}

// 编辑轮播图
const handleEdit = (row) => {
  dialogTitle.value = '编辑轮播图'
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
    bannerId: null,
    bannerName: '',
    imgUrl: '',
    description: '',
    bannerHref: '',
    sort: 0,
    status: 1,
    isDel: 0
  }
  // 重置文件列表
  fileList.value = []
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
        if (form.value.id) {
          // 编辑轮播图
          await bannerService.updateBanner(form.value)
          ElMessage.success('轮播图更新成功')
        } else {
          // 添加轮播图
          await bannerService.addBanner(form.value)
          ElMessage.success('轮播图添加成功')
        }
        dialogVisible.value = false
        resetForm()
        // 重新加载轮播图列表
        loadBanners()
      } catch (error) {
        ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
      }
    }
  })
}

// 删除轮播图
const handleDelete = async (row) => {
  try {
    // 调用bannerService删除轮播图
    await bannerService.deleteBanner(row.id)
    
    // 重新加载轮播图列表
    loadBanners()
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败: ' + (error.response?.data?.message || error.message))
  }
}
</script>

<style scoped>
.carousel-container {
  padding: 20px;
}

.content-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  text-align: right;
}
</style>