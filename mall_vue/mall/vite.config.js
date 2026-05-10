import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  server: {
    proxy: {
      // 代理API请求
      '/user': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true,
        rewrite: (path) => path
      },
      // 代理验证码请求
      '/common': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true,
        rewrite: (path) => path
      },
      // 代理商品API请求
      '/product': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true,
        rewrite: (path) => path
      },
      // 代理分类API请求
      '/category': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true,
        rewrite: (path) => path
      },
      // 代理商品图片请求
      '/goods-img': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/banner-img': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true,
        rewrite: (path) => path
      },
      // 代理轮播图API请求
      '/banner': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true,
        rewrite: (path) => path
      },
      // 代理购物车API请求
      '/cart': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true,
        rewrite: (path) => path
      }
      
    },
    // 配置SPA路由处理，解决刷新页面404问题
    historyApiFallback: {
      rewrites: [
        // 所有非API请求都返回index.html
        { from: /^\/(?!user|common|product|category|goods-img|banner-img|banner|cart).*/, to: '/index.html' }
      ]
    }
  }
})
