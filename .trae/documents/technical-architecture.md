## 1. 架构设计

```mermaid
flowchart TD
    "用户浏览器" --> "静态资源服务器(Spring Boot)"
    "静态资源服务器(Spring Boot)" --> "index.html(主入口)"
    "index.html(主入口)" --> "CSS 样式层"
    "index.html(主入口)" --> "JS 框架层"
    "JS 框架层" --> "路由系统(Router)"
    "路由系统(Router)" --> "页面渲染器(PageRenderer)"
    "页面渲染器(PageRenderer)" --> "页面模块"
    "页面模块" --> "API 调用层"
    "API 调用层" --> "后端 API(Spring Boot)"
```

## 2. 技术描述

- **前端**：纯原生 HTML5 + CSS3 + JavaScript (ES6+)
- **构建工具**：无需构建，直接由 Spring Boot 托管静态资源
- **后端**：现有 Spring Boot API
- **依赖**：无第三方依赖，纯原生实现

## 3. 文件结构

```
src/main/resources/static/
├── index.html              # 主入口页面
├── css/
│   └── app.css             # 全局样式
├── js/
│   ├── app.js              # 应用入口（初始化路由、布局）
│   ├── router.js           # 路由系统
│   └── layout.js           # 布局组件（侧边栏、顶栏）
└── pages/
    ├── home.html           # 首页仪表盘
    ├── users.html          # 用户管理
    ├── orders.html         # 订单管理
    └── settings.html       # 设置页
```

## 4. 路由定义

| 路由 | 页面 | 说明 |
|------|------|------|
| `#/home` | home.html | 首页仪表盘（默认路由） |
| `#/users` | users.html | 用户管理 |
| `#/orders` | orders.html | 订单管理 |
| `#/settings` | settings.html | 系统设置 |

## 5. API 对接定义

### 5.1 用户相关
```javascript
// GET /api/users?page=0&size=10 - 分页查询用户
// GET /api/users/{id} - 查询单个用户
// POST /api/users - 创建用户
// PUT /api/users/{id} - 更新用户
// DELETE /api/users/{id} - 删除用户
```

### 5.2 订单相关
```javascript
// GET /api/orders/user/{userId} - 查询用户订单
// GET /api/orders/orderNo/{orderNo} - 根据订单号查询
// POST /api/orders - 创建订单
// PUT /api/orders/{id} - 更新订单
// DELETE /api/orders/{id} - 删除订单
```

## 6. 架构核心设计

### 6.1 路由系统 (Router)
- 基于 `window.onhashchange` 事件监听
- 支持路由参数传递
- 支持路由守卫（检查登录状态）
- 默认重定向到 `#/home`

### 6.2 页面渲染器 (PageRenderer)
- 通过 `fetch` 加载页面 HTML 片段
- 页面加载时显示加载动画
- 支持页面进入/离开过渡动画
- 页面加载完成后执行页面脚本

### 6.3 布局系统 (Layout)
- 侧边栏：深色背景，固定宽度 240px，折叠后 64px
- 顶部栏：浅色背景，面包屑 + 用户信息
- 内容区：自动填充剩余空间
- 所有布局在 index.html 中定义，页面片段只包含内容

## 7. 数据流

```mermaid
flowchart LR
    "用户操作" --> "触发 hash 变更"
    "触发 hash 变更" --> "Router 匹配路由"
    "Router 匹配路由" --> "PageRenderer 加载页面"
    "PageRenderer 加载页面" --> "页面初始化"
    "页面初始化" --> "调用 API"
    "调用 API" --> "渲染数据到 DOM"
    "渲染数据到 DOM" --> "用户交互"
    "用户交互" --> "触发 hash 变更"
```
