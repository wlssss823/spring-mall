<template>
  <div class="employee-management-root">
    <div class="employee-container">
      <h1>员工管理</h1>
      <el-card shadow="hover" class="content-card">
        <template #header>
          <div class="card-header">
            <span>员工列表</span>
            <el-button type="danger" @click="handleBatchDelete" :disabled="selectedRows.length === 0">
              批量删除 ({{ selectedRows.length }})
            </el-button>
          </div>
        </template>
        
        <!-- 搜索和分页 -->
        <div class="search-pagination">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :page-sizes="[5, 10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
        
        <!-- 员工列表表格 -->
        <el-table :data="userList" style="width: 100%" v-loading="loading" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" />
          <el-table-column prop="adminUserId" label="ID" width="80" />
          <el-table-column prop="phone" label="手机号" />
          <el-table-column prop="nickName" label="昵称" />
          <el-table-column prop="loginUserName" label="用户名" />
          <el-table-column prop="role" label="角色" />
          <el-table-column prop="locked" label="状态" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.locked === 0 ? 'success' : 'danger'">
                {{ scope.row.locked === 0 ? '正常' : '锁定' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
              <el-button type="primary" @click="handleEdit(scope.row)" size="small">
                编辑
              </el-button>
              <el-button type="danger" @click="handleDelete(scope.row)" size="small">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
    <!-- 编辑对话框 -->
    <el-dialog
      title="编辑用户"
      v-model="editDialogVisible"
      width="500px"
    >
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickName" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="editForm.locked" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeEditDialog">取消</el-button>
          <el-button type="primary" @click="saveEdit">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import employeeService from '../services/employeeService'

// 表格数据
const userList = ref([])
// 加载状态
const loading = ref(false)
// 分页数据
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
// 选中的行
const selectedRows = ref([])
// 编辑对话框
const editDialogVisible = ref(false)// 编辑对话框
const editForm = ref({
  adminUserId: '',
  nickName: '',
  phone: '',
  locked: 0
})

// 获取用户列表
const getUserList = async () => {
  loading.value = true
  try {
    const admins = await employeeService.getAdmins(currentPage.value, pageSize.value)
    
    // 处理响应数据
    let data = admins
    
    // 检查返回的数据是数组还是对象
    if (Array.isArray(data)) {
      // 直接返回数组的情况
      userList.value = data
      total.value = data.length
    } else if (data && typeof data === 'object') {
      // 检查是否有code和data字段
      if (data.code === 200 && data.data) {
        if (Array.isArray(data.data)) {
          userList.value = data.data
          total.value = data.data.length
        } else if (data.data && typeof data.data === 'object') {
          // 如果返回的是单个对象，转换为数组
          userList.value = [data.data]
          total.value = 1
        } else {
          userList.value = []
          total.value = 0
        }
      } else {
        // 直接返回对象的情况
        userList.value = [data]
        total.value = 1
      }
    } else {
      userList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('请求失败:', error)
    userList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  getUserList()
})

// 处理分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  getUserList()
}

// 处理当前页码变化
const handleCurrentChange = (val) => {
  currentPage.value = val
  getUserList()
}

// 处理表格选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 处理批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要删除的用户')
    return
  }

  try {
    await ElMessageBox.confirm('确定要删除选中的用户吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const ids = selectedRows.value.map(row => row.adminUserId)
    const response = await employeeService.batchDeleteAdmins(ids)

    if (response.code === 200) {
      ElMessage.success('删除成功')
      getUserList() // 重新加载数据
      selectedRows.value = [] // 清空选择
    } else {
      ElMessage.error('删除失败: ' + response.message)
    }
  } catch (error) {
    if (error.response) {
      ElMessage.error('删除失败: ' + error.response.data.message)
    } else if (error.name !== 'ElMessageBoxCancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 处理单个删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await employeeService.deleteAdmin(row.adminUserId)

    if (response.code === 200) {
      ElMessage.success('删除成功')
      getUserList() // 重新加载数据
    } else {
      ElMessage.error('删除失败: ' + response.message)
    }
  } catch (error) {
    if (error.response) {
      ElMessage.error('删除失败: ' + error.response.data.message)
    } else if (error.name !== 'ElMessageBoxCancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 处理编辑
const handleEdit = async (row) => {
  try {
    // 获取单个用户信息
    const admin = await employeeService.getAdminById(row.adminUserId)
    
    if (admin) {
      editForm.value = admin
      editDialogVisible.value = true
    } else {
      ElMessage.error('获取用户信息失败')
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  }
}

// 关闭编辑对话框
const closeEditDialog = () => {
  editDialogVisible.value = false
}

// 保存编辑
const saveEdit = async () => {
  try {
    const response = await employeeService.updateAdmin({
      adminUserId: editForm.value.adminUserId,
      nickName: editForm.value.nickName,
      phone: editForm.value.phone,
      locked: editForm.value.locked
    })

    if (response.code === 200) {
      ElMessage.success('修改成功')
      editDialogVisible.value = false
      getUserList() // 重新加载数据
    } else {
      ElMessage.error('修改失败: ' + response.message)
    }
  } catch (error) {
    if (error.response) {
      ElMessage.error('修改失败: ' + error.response.data.message)
    } else {
      ElMessage.error('修改失败')
    }
  }
}
</script>

<style scoped>
.employee-container {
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

.search-pagination {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>