<template>
  <div class="shop-container">
    <!-- 轮播图区域 -->
    <el-carousel :interval="2000" arrow="hover" height="300px" class="banner-carousel" v-if="banners.length > 0">
      <el-carousel-item v-for="banner in banners" :key="banner.bannerId">
        <a :href="getValidUrl(banner.bannerHref)" target="_blank" style="display: block; width: 100%; height: 100%;">
          <img :src="banner.imgUrl" alt="轮播图" class="banner-image" />
        </a>
      </el-carousel-item>
    </el-carousel>
    
    <!-- 内容区域 -->
    <div class="content-wrapper">
      <!-- 分类侧边栏 -->
      <el-card shadow="hover" class="category-card">
        <template #header>
          <div class="card-header">
            <span>商品分类</span>
          </div>
        </template>
        <div class="category-list">
          <!-- 简单渲染分类 -->
          <div 
            v-for="category in categories" 
            :key="category.categoryId"
            class="category-item"
            :class="{ 'active': selectedCategory === category.categoryId }"
            @click="handleCategoryClick(category.categoryId)"
            @mouseenter="handleCategoryClick(category.categoryId)"
          >
            <div class="category-name">
              {{ category.categoryName }}
            </div>
          </div>
        </div>
      </el-card>
      
      <!-- 商品列表 -->
      <el-card shadow="hover" class="product-card">
        <template #header>
          <div class="card-header">
            <span>商品列表</span>
            <span class="product-count">{{ products.length }} 件商品</span>
          </div>
        </template>
        <div class="product-list" v-loading="loading">
          <el-card 
            v-for="product in products" 
            :key="product.productId" 
            shadow="hover" 
            class="product-item"
          >
            <template #header>
              <div class="product-title">{{ product.productName }}</div>
            </template>
            <div class="product-content">
              <div class="product-image">
                <img :src="product.productImage || defaultProductImage" alt="商品图片" />
              </div>
              <div class="product-info">
                <div class="product-price">¥{{ product.price }}</div>
                <div class="product-description">{{ product.productDescription || '暂无描述' }}</div>
                <div class="product-stock">库存: {{ product.stock }}</div>
                <el-button type="primary" size="small" @click="addToCart(product)">加入购物车</el-button>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 空状态 -->
        <div v-if="!loading && products.length === 0" class="empty-state">
          <el-empty description="暂无商品" />
        </div>
        
        <!-- 分页组件 -->
        <div v-if="products.length > 0" class="pagination-wrapper">
          <el-pagination
            :current-page="pagination.current"
            :page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import authService from '../services/authService'
import bannerService from '../services/bannerService'
import categoryService from '../services/categoryService'
import productService from '../services/productService'
import cartService from '../services/cartService'


// 路由对象
const router = useRouter()
const route = useRoute()

// 搜索表单
const searchForm = ref({
  keyword: ''
})

// 轮播图数据
const banners = ref([])

// 分类数据
const categories = ref([
  { categoryId: 0, categoryName: '全部' }
])

// 选中的分类
const selectedCategory = ref(0)

// 悬停的分类
const hoveredCategory = ref(null)

// 分类商品数据
const categoryProducts = ref({})

// 商品数据
const products = ref([])

// 加载状态
const loading = ref(false)

// 分页参数
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0
})

// 页面加载时初始化
onMounted(async () => {
  // 从路由参数中获取搜索关键词
  if (route.query.keyword) {
    searchForm.value.keyword = route.query.keyword
  }
  // 并行加载轮播图、分类和商品数据
  await Promise.all([loadBanners(), loadCategories(), loadProducts()])
})

// 监听路由参数变化，更新搜索关键词
watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword) {
    searchForm.value.keyword = newKeyword
    handleSearch()
  }
})

// 处理轮播图跳转链接，确保有协议前缀
const getValidUrl = (url) => {
  if (!url) return '#'
  // 检查是否已经有协议前缀
  if (/^https?:\/\//i.test(url) || /^mailto:/i.test(url) || /^tel:/i.test(url)) {
    return url
  }
  // 没有协议前缀的话，添加http://
  return `http://${url}`
}

// 分类鼠标悬停事件
const handleCategoryMouseEnter = async (categoryId, event) => {
  if (categoryId === 0) return // 忽略"全部"分类
  
  hoveredCategory.value = categoryId
  
  // 如果没有该分类的商品数据，加载数据
  if (!categoryProducts.value[categoryId] || categoryProducts.value[categoryId].length === 0) {
    await loadCategoryProducts(categoryId)
  }
}

// 分类鼠标离开事件
const handleCategoryMouseLeave = (categoryId) => {
  hoveredCategory.value = null
}

// 加载分类商品数据
const loadCategoryProducts = async (categoryId) => {
  try {
    // 调用API获取该分类下的商品数据
    const response = await productService.getProducts(1, 10, categoryId, '')
    if (response.data && response.data.data) {
      const formattedData = response.data.data.map(item => ({
        productId: item.goodsId,
        productName: item.goodsName,
        productImage: item.goodsCoverImg,
        price: item.sellingPrice,
        stock: item.stockNum
      }))
      categoryProducts.value[categoryId] = formattedData
    } else {
      categoryProducts.value[categoryId] = []
    }
  } catch (error) {
    console.error(`加载分类${categoryId}商品数据失败:`, error)
    categoryProducts.value[categoryId] = []
  }
}

// 加载轮播图数据
const loadBanners = async () => {
  try {
    const bannerData = await bannerService.getBanners(1, 10)
    banners.value = bannerData.records || []
  } catch (error) {
    console.error('加载轮播图数据失败:', error)
    ElMessage.error('加载轮播图数据失败')
  }
}

// 加载分类数据
const loadCategories = async () => {
  try {
    // 使用categoryService获取所有分类
    const categoryList = await categoryService.getLevel1Categories(1, 100)
    const categoriesData = categoryList.data.data || []
    
    // 添加"全部"分类，并合并从接口获取的分类数据
    categories.value = [
      { categoryId: 0, categoryName: '全部' },
      ...categoriesData.map(category => ({
        categoryId: category.categoryId,
        categoryName: category.categoryName
      }))
    ]
  } catch (error) {
    console.error('加载分类数据失败:', error)
    ElMessage.error('加载分类数据失败')
  }
}

// 加载商品数据
const loadProducts = async () => {
  try {
    loading.value = true
    
    // 1. 先调用count接口获取商品总数
    const productCount = await productService.getProductCount(
      selectedCategory.value === 0 ? null : selectedCategory.value
    )
    
    // 设置分页总数
    pagination.value.total = productCount
    
    // 2. 调用API获取商品数据，带上分类id、关键词和分页参数
    const response = await productService.getProducts(
      pagination.value.current,
      pagination.value.pageSize,
      selectedCategory.value === 0 ? '' : selectedCategory.value,
      searchForm.value.keyword
    )
    
    // 将后端数据转换为前端需要的格式
    const formattedData = response.data.data.map(item => ({
      productId: item.goodsId,
      productName: item.goodsName,
      productDescription: item.goodsDetailContent || item.goodsIntro || '暂无描述',
      price: item.sellingPrice,
      stock: item.stockNum,
      categoryId: item.goodsCategoryId,
      productImage: item.goodsCoverImg
    }))
    products.value = formattedData
    
  } catch (error) {
    console.error('加载商品数据失败:', error)
    ElMessage.error('加载商品数据失败')
    products.value = []
    pagination.value.total = 0
  } finally {
    loading.value = false
  }
}

// 搜索商品
const handleSearch = () => {
  // 重置分页到第一页
  pagination.value.current = 1
  loadProducts()
}

// 分类点击
const handleCategoryClick = (categoryId) => {
  selectedCategory.value = categoryId
  // 重置分页到第一页
  pagination.value.current = 1
  loadProducts()
}

// 添加到购物车
const addToCart = async (product) => {
  // 检查用户是否已登录
  if (!authService.isAuthenticated()) {
    // 未登录，跳转到登录页面
    router.push('/login')
    ElMessage.warning('请先登录后再添加购物车')
    return
  }
  
  try {
    // 调用API添加到购物车
    const cartItem = {
      goodsId: product.productId,
      goodsNum: 1,
      goodsPrice: product.price
    }
    const response = await cartService.addCart(cartItem)
    if (response.code === 200) {
      ElMessage.success(`${product.productName} 已添加到购物车`)
    } else {
      ElMessage.error('添加购物车失败')
    }
  } catch (error) {
    console.error('添加购物车失败:', error)
    ElMessage.error('添加购物车失败')
  }
}

// 分页大小改变
const handleSizeChange = (newSize) => {
  pagination.value.pageSize = newSize
  pagination.value.current = 1 // 重置到第一页
  loadProducts()
}

// 当前页改变
const handleCurrentChange = (newPage) => {
  pagination.value.current = newPage
  loadProducts()
}
</script>

<style scoped>
.shop-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 搜索框样式已移至 header，此处移除 */

/* 轮播图样式 */
.banner-carousel {
  margin-bottom: 20px;
  overflow: hidden;
  border-radius: 8px;
  max-width: 900px; /* 减小轮播图的最大宽度 */
  margin: 0 auto 20px; /* 居中显示 */
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.content-wrapper {
  display: flex;
  gap: 20px;
  height: calc(100vh - 200px); /* 轮播图高度减小，内容区域高度相应调整 */
  margin-top: 20px;
}

.category-card {
  width: 200px;
  height: 100%;
  overflow-y: auto;
}

.product-card {
  flex: 1;
  height: 100%;
  overflow-y: auto;
}

/* 自定义滚动条样式 */
.category-card::-webkit-scrollbar,
.product-card::-webkit-scrollbar {
  width: 8px;
}

.category-card::-webkit-scrollbar-track,
.product-card::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.category-card::-webkit-scrollbar-thumb,
.product-card::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

.category-card::-webkit-scrollbar-thumb:hover,
.product-card::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-count {
  font-size: 14px;
  color: #666;
}

.category-list {
  padding: 10px 0;
}

.category-item {
  padding: 10px 15px;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.3s ease;
  margin-bottom: 5px;
  position: relative;
}

.category-item:hover {
  background-color: #f0f0f0;
}

.category-item.active {
  background-color: #007bff;
  color: white;
}

/* 分类弹出层样式 */
.category-popup {
  position: absolute;
  top: 0;
  left: 100%;
  width: 300px;
  height: auto;
  background-color: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  padding: 10px;
  border: 1px solid #f0f0f0;
  overflow-y: auto;
}

.category-detail h3 {
  margin: 0 0 10px 0;
  padding: 5px 0;
  border-bottom: 1px solid #f0f0f0;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.grid-item {
  text-align: center;
  padding: 5px;
  border: 1px solid #f0f0f0;
  border-radius: 4px;
  background-color: #fafafa;
  cursor: pointer;
  transition: all 0.3s ease;
}

.grid-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.grid-item img {
  width: 80px;
  height: 80px;
  object-fit: contain;
  margin-bottom: 5px;
}

.grid-item div {
  font-size: 12px;
  margin-bottom: 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 分类名称样式 */
.category-name {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-name {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.expand-icon {
  font-size: 12px;
  margin-left: 5px;
  cursor: pointer;
}

.has-children .category-name:hover {
  background-color: rgba(240, 240, 240, 0.5);
}

.subcategory-list {
  margin-left: 20px;
  margin-top: 5px;
}

.subcategory-item {
  padding: 8px 15px;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.3s ease;
  font-size: 14px;
}

.subcategory-item:hover {
  background-color: #f0f0f0;
}

.subcategory-item.active {
  background-color: #007bff;
  color: white;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
}

.product-item {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 10px;
}

.product-title {
  font-size: 14px;
  font-weight: bold;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.3s ease;
}

.product-title:hover {
  color: #ff4d4f;
}

.product-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 5px 0;
}

.product-image {
  width: 150px;
  height: 150px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.product-image img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.product-info {
  width: 100%;
  text-align: center;
}

.product-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff4d4f;
  margin-bottom: 8px;
}

.product-description {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
  cursor: pointer;
  transition: color 0.3s ease;
}

.product-description:hover {
  color: #ff4d4f;
}

.product-stock {
  font-size: 11px;
  color: #999;
  margin-bottom: 10px;
}

.empty-state {
  text-align: center;
  padding: 50px 0;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>