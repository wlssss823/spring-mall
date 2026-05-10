<template>
  <div class="cart-container">
    <h1>购物车</h1>
    
    <!-- 购物车列表 -->
    <el-card shadow="hover" class="cart-card">
      <template #header>
        <div class="card-header">
          <span>购物车商品</span>
          <span class="cart-count">{{ cartItems.length }} 件商品</span>
        </div>
      </template>
      
      <!-- 购物车内容 -->
      <div v-if="cartItems.length > 0" class="cart-content">
        <el-table :data="cartItems" stripe style="width: 100%" v-loading="loading" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="购物车ID" min-width="200">
            <template #default="scope">
              <span>{{ scope.row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column label="商品名称" min-width="200">
            <template #default="scope">
              <div class="product-info">
                <img :src="getImageUrl(scope.row.goodsCoverImg)" alt="商品图片" class="product-image" />
                <div>
                  <div>{{ scope.row.goodsName }}</div>
                  <div style="font-size: 12px; color: #999;">商品ID: {{ scope.row.goodsId }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="goodsPrice" label="单价" width="100">
            <template #default="scope">
              ¥{{ scope.row.goodsPrice }}
            </template>
          </el-table-column>
          <el-table-column prop="goodsNum" label="数量" width="120">
            <template #default="scope">
              <el-input-number 
                v-model="scope.row.goodsNum" 
                :min="1" 
                size="small" 
                class="quantity-input"
                @change="handleQuantityChange(scope.$index)"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="100">
            <template #default="scope">
              <span class="total-price">¥{{ (parseFloat(scope.row.goodsPrice || 0) * parseInt(scope.row.goodsNum || 0)).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button 
                type="danger" 
                size="small" 
                @click="handleDelete(scope.$index)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 购物车底部 -->
        <div class="cart-footer">
          <div class="cart-total">
            <span class="total-label">合计：</span>
            <span class="total-amount">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="cart-actions">
            <!-- 分页组件 -->
            <div class="custom-pagination" v-if="pagination.total > pagination.pageSize">
              <el-button 
                type="primary"
                :disabled="pagination.currentPage === 1"
                @click="changePage(pagination.currentPage - 1)"
              >上一页</el-button>
              <el-button 
                type="primary"
                :disabled="pagination.currentPage === Math.ceil(pagination.total / pagination.pageSize)"
                @click="changePage(pagination.currentPage + 1)"
              >下一页</el-button>
            </div>
            <el-button @click="handleClearCart">清空购物车</el-button>
            <el-button type="primary" @click="handleCheckout">结算</el-button>
          </div>
        </div>
      </div>
      
      <!-- 空购物车 -->
      <div v-else class="empty-cart">
        <el-empty description="购物车是空的" />
        <el-button type="primary" @click="goToShop">去购物</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import cartService from '../services/cartService'

const router = useRouter()

// 默认商品图片
const defaultProductImage = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="100" height="100" viewBox="0 0 100 100"%3E%3Crect width="100" height="100" fill="%23f5f7fa"/%3E%3Ctext x="50%25" y="50%25" font-size="12" text-anchor="middle" fill="%23909399" dy=".3em"%3E商品图片%3C/text%3E%3C/svg%3E'

// 购物车商品
const cartItems = ref([])
const loading = ref(false)
const selectedItems = ref([])

// 分页参数
const pagination = ref({
  currentPage: 1,
  pageSize: 5, // 每页显示5条
  total: 0
})

// 计算总金额
const totalAmount = computed(() => {
  // 只有当有商品被选中时，才计算选中商品的总价
  // 默认情况下（没有选中任何商品），总价为0
  if (selectedItems.value.length > 0) {
    return selectedItems.value.reduce((total, item) => {
      // 使用后端返回的字段名goodsPrice和goodsNum计算总金额
      const price = parseFloat(item.goodsPrice || 0)
      const quantity = parseInt(item.goodsNum || 0)
      return total + (price * quantity)
    }, 0)
  } else {
    // 默认全不选，总价为0
    return 0
  }
})

// 处理商品图片URL
const getImageUrl = (imgUrl) => {
  if (!imgUrl) return defaultProductImage
  // 检查是否已经是完整URL
  if (/^https?:\/\//i.test(imgUrl)) {
    return imgUrl
  }
  // 否则，添加后端服务器地址
  return `http://localhost:8080${imgUrl}`
}

// 加载购物车数量
const loadCartCount = async () => {
  try {
    const response = await cartService.getCartCount()
    if (response.code === 200 && response.data) {
      pagination.value.total = response.data
    } else {
      pagination.value.total = 0
    }
  } catch (error) {
    console.error('获取购物车数量失败:', error)
    pagination.value.total = 0
  }
}

// 处理选择事件
const handleSelectionChange = (selection) => {
  selectedItems.value = selection
}

// 加载购物车数据
const loadCartItems = async () => {
  try {
    loading.value = true
    
    // 先获取购物车数量
    await loadCartCount()
    
    // 再获取购物车列表，支持分页
    const response = await cartService.getCartList(pagination.value.currentPage, pagination.value.pageSize)
    if (response.code === 200 && response.data) {
      cartItems.value = response.data
      selectedItems.value = [] // 重置选择项
    } else {
      cartItems.value = []
      ElMessage.error('获取购物车数据失败')
    }
  } catch (error) {
    console.error('获取购物车数据失败:', error)
    cartItems.value = []
    ElMessage.error('获取购物车数据失败')
  } finally {
    loading.value = false
  }
}

// 分页切换
const handlePageChange = (page) => {
  pagination.value.currentPage = page
  loadCartItems()
}

// 页大小切换
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  pagination.value.currentPage = 1 // 重置到第一页
  loadCartItems()
}

// 页面切换
const changePage = (page) => {
  pagination.value.currentPage = page
  loadCartItems()
}

// 页面加载时获取购物车数据
onMounted(() => {
  loadCartItems()
})   

// 减少数量
const handleDecrease = (index) => {
  if (cartItems.value[index].goodsNum > 1) {
    cartItems.value[index].goodsNum--
    updateCartItem(index)
  } 
}

// 增加数量
const handleIncrease = (index) => {
  // 后端没有提供stock字段，暂时不做上限限制
  cartItems.value[index].goodsNum++
  updateCartItem(index)
}

// 数量变化
const handleQuantityChange = (index) => {
  updateCartItem(index)
}

// 更新购物车商品
const updateCartItem = async (index) => {
  try {
    const cartItem = cartItems.value[index]
    const response = await cartService.updateCart(cartItem)
    
    // 检查后端返回的状态
    if (response && (response.code === 200 || response.success)) {
      ElMessage.success('购物车已更新')
    } else {
      ElMessage.error('更新购物车失败')
      // 恢复原数量
      await loadCartItems()
    }
  } catch (error) {
    console.error('更新购物车失败:', error)
    ElMessage.error('更新购物车失败')
    // 恢复原数量
    await loadCartItems()
  }
}

// 删除商品
const handleDelete = async (index) => {
  try {
    const cartItem = cartItems.value[index]
    const response = await cartService.deleteCart(cartItem.id)
    
    // 检查后端返回的状态
    if (response && (response.code === 200 || response.success)) {
      // 从购物车列表中移除
      cartItems.value.splice(index, 1)
      // 从选中商品中移除
      selectedItems.value = selectedItems.value.filter(item => item.id !== cartItem.id)
      ElMessage.success('商品已删除')
    } else {
      ElMessage.error('删除商品失败')
    }
  } catch (error) {
    console.error('删除商品失败:', error)
    ElMessage.error('删除商品失败')
    // 重新加载购物车数据
    await loadCartItems()
  }
}

// 清空购物车
const handleClearCart = async () => {
  if (cartItems.value.length === 0) {
    ElMessage.warning('购物车已为空')
    return
  }
  
  try {
    // 获取所有购物车ID
    const cartIds = cartItems.value.map(cartItem => cartItem.id)
    // 批量删除购物车商品
    const response = await cartService.deleteCart(cartIds)
    
    // 检查后端返回的状态
    if (response && (response.code === 200 || response.success)) {
      cartItems.value = []
      selectedItems.value = [] // 重置选中商品
      ElMessage.success('购物车已清空')
    } else {
      ElMessage.error('清空购物车失败')
    }
  } catch (error) {
    console.error('清空购物车失败:', error)
    ElMessage.error('清空购物车失败')
    // 重新加载购物车数据
    await loadCartItems()
  }
}

// 去购物
const goToShop = () => {
  router.push('/shop')
}

// 结算
const handleCheckout = async () => {
  // 只有选中的商品才能结算
  const checkoutItems = selectedItems.value
  if (checkoutItems.length > 0) {
    try {
      // 获取所有要结算的商品ID
      const checkoutIds = checkoutItems.map(item => item.id)
      // 批量删除选中的商品
      const response = await cartService.deleteCart(checkoutIds)
      
      // 检查后端返回的状态
      if (response && (response.code === 200 || response.success)) {
        // 从购物车列表中移除已结算的商品
        cartItems.value = cartItems.value.filter(item => 
          !checkoutItems.some(checkoutItem => checkoutItem.id === item.id)
        )
        
        // 清空选中商品列表
        selectedItems.value = []
        
        console.log('结算商品:', checkoutItems)
        ElMessage.success(`已结算 ${checkoutItems.length} 件商品`)    
        
        // 实际项目中跳转到结算页面
        // router.push('/checkout')
      } else {
        ElMessage.error('结算失败')
      }
    } catch (error) {
      console.error('结算失败:', error)
      ElMessage.error('结算失败')
    }
  } else {
    ElMessage.warning('请选择要结算的商品')
  }
}
</script>

<style scoped>
.cart-container {
  padding: 20px;
}

.cart-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-count {
  font-size: 14px;
  color: #666;
}

.product-info {
  display: flex;
  align-items: center;
}

.product-image {
  width: 60px;
  height: 60px;
  margin-right: 10px;
  border-radius: 4px;
  object-fit: contain;
}

.quantity-control {
  display: flex;
  align-items: center;
}

.quantity-input {
  width: 80px;
  margin: 0 5px;
}

.total-price {
  font-weight: bold;
  color: #ff4d4f;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.cart-total {
  display: flex;
  align-items: center;
}

.total-label {
  font-size: 16px;
  font-weight: bold;
  margin-right: 10px;
}

.total-amount {
  font-size: 24px;
  font-weight: bold;
  color: #ff4d4f;
}

.cart-actions {
  display: flex;
  gap: 10px;
}

.empty-cart {
  text-align: center;
  padding: 80px 0;
}

.empty-cart .el-button {
  margin-top: 20px;
}

/* 自定义分页样式 */
.custom-pagination {
  display: flex;
  gap: 10px;
  align-items: center;
}

.custom-pagination .el-button {
  border-radius: 4px;
  min-width: 80px;
  text-align: center;
  margin-top: 0;
}
</style>