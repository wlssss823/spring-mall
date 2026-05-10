# Spring Mall

基于 Spring Boot + Vue 3 的前后端分离商城系统。

## 技术栈

**后端**
- Spring Boot 3.5.7
- Java 17
- MyBatis-Plus 3.5.9
- MySQL 8.0
- Lombok
- EasyCaptcha（验证码）

**前端**
- Vue 3
- Element Plus
- Axios

## 项目结构

```
├── mall/                # 后端 Spring Boot 项目
│   ├── controller/      # 接口层
│   ├── dao/             # 数据访问层
│   ├── entity/          # 实体类
│   ├── config/          # 配置类
│   ├── Interceptor/     # 拦截器
│   └── common/          # 公共类
├── mall_vue/            # 前端 Vue 项目
├── mall_sql.txt         # 数据库建表脚本
└── uploads/             # 上传文件目录
```

## 功能模块

- **用户管理**: 登录、注册、修改密码、修改用户名
- **商品管理**: 商品增删改查、上下架、按分类筛选
- **分类管理**: 三级分类体系，支持增删改查
- **购物车**: 添加、修改数量、删除、数量统计
- **轮播图管理**: Banner 增删改查
- **后台管理**: 管理员与员工角色，权限控制
- **文件上传**: 图片上传，支持商品图和轮播图
- **验证码**: 登录验证码校验

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Node.js 16+

### 数据库

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE mall DEFAULT CHARACTER SET utf8mb4;"

# 导入建表脚本
mysql -u root -p mall < mall_sql.txt
```

### 后端启动

```bash
cd mall

# 修改数据库配置 (src/main/resources/application.yml)
# spring.datasource.username / password / url

mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`。

### 前端启动

```bash
cd mall_vue/mall

npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`。

## API 概览

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 用户 | `/user` | 登录、注册、个人信息 |
| 商品 | `/product` | 商品列表、详情、管理 |
| 分类 | `/category` | 分类列表、管理 |
| 购物车 | `/cart` | 购物车操作 |
| 轮播图 | `/banner` | Banner 管理 |
| 管理员 | `/user/admin` | 后台用户管理 |
| 文件 | `/common` | 文件上传、验证码 |
