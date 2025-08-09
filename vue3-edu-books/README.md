# Edu-Books 项目介绍

## 项目概述

Edu-Books 是一个基于 Vue 3 的教育类图书管理系统前端项目，采用了现代化的前端技术栈，包括：

- **Vue 3**：前端框架
- **pnpm**: 包管理器
- **Vue Router**：路由管理
- **Pinia**：状态管理
- **Element Plus**：UI组件库
- **ECharts**：数据可视化
- **百度地图 SDK**：地理位置展示

## 技术栈详情

- **Vue 3**：使用 Composition API 编写组件，提供更好的代码组织和复用
- **Pinia**：轻量级状态管理库，替代 Vuex，提供类型安全且易于使用的 API
- **Element Plus**：提供丰富的 UI 组件，加速开发过程
- **ECharts**：用于展示各种图表数据
- **Vite**：下一代前端构建工具，提供极速的开发服务器启动和热更新

## 安装与运行

### 前置要求

- Node.js (建议版本 18+)
- npm 或 yarn 包管理器
- Git (可选)

### 安装步骤

1. **安装依赖**

   ```bash
   npm install
   #或者
   npm i 
   #安装pnpm
   npm i pnpm
   ```

3. **配置环境变量**

   在项目根目录创建 `.env` 文件，根据环境配置不同的变量：

   ```env
   # 开发环境
   VITE_API_BASE_URL=http://localhost:8080/api

   # 生产环境
   # VITE_API_BASE_URL=https://api.yourdomain.com/api
   ```

4. **运行开发服务器**

   ```bash
   npm run dev
   ```
   
   开发服务器通常会在 `http://localhost:5173` 启动

5. **构建生产版本**

   ```bash
   npm run build
   ```
   
   构建结果会生成在 `dist` 目录

6. **预览生产版本**

   ```bash
   npm run preview
   ```

## 请求配置 (request.js)

项目中的 API 请求通过 `axios` 封装在 `request.js` 中，主要配置如下：

### 基地址配置

基地址通过环境变量 `VITE_API_BASE_URL` 配置，在不同环境中可以灵活切换：

```javascript
import axios from 'axios';

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 5000
});

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 可以在这里添加token等
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器
service.interceptors.response.use(
  response => {
    return response.data;
  },
  error => {
    return Promise.reject(error);
  }
);

export default service;
```

### 环境切换说明

1. **开发环境**  
   在 `.env` 文件中配置 `VITE_API_BASE_URL` 为开发服务器地址

2. **测试环境**  
   创建 `.env.test` 文件，配置测试环境 API 地址

3. **生产环境**  
   创建 `.env.production` 文件，配置生产环境 API 地址

Vite 会根据当前命令自动加载对应的环境变量：

- `npm run dev` → `.env`
- `npm run build` → `.env.production`

### 自定义环境

如果需要更多环境，可以在 `package.json` 中添加脚本：

```json
"scripts": {
  "build:test": "vite build --mode test"
}
```

然后创建对应的 `.env.test` 文件。

## 项目结构

```
src/
├── api/               # API 请求封装
├── assets/            # 静态资源
├── components/        # 公共组件
├── composables/       # 组合式函数
├── router/            # 路由配置
├── stores/            # Pinia 状态管理
├── styles/            # 全局样式
├── utils/             # 工具函数
├── views/             # 页面组件
├── App.vue            # 根组件
└── main.js            # 应用入口
```

## 贡献指南

1. 提交 issue 描述问题或建议
2. Fork 项目并创建分支
3. 提交 Pull Request
4. 遵循代码风格 (项目使用 Prettier 格式化)

