# 新闻热点推荐系统 (News Recommend)

基于 **Spring Boot 3.2 + Vue 3 + Redis + MySQL** 的新闻热点推荐系统，支持个性化推荐、分类浏览、实时热榜、评论互动和后台管理。

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.2.0 |
| ORM | MyBatis (Spring Boot Starter) | 3.0.3 |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis (Lettuce) | 7.0+ |
| 认证 | JWT (HMAC256) | Auth0 java-jwt 4.4 |
| 密码哈希 | BCrypt | Hutool 5.8 |
| 工具库 | Hutool, Lombok, Jackson | - |
| 前端框架 | Vue 3 (Composition API) | 3.4 |
| 路由 | Vue Router | 4.2 |
| UI 库 | Element Plus | 2.4 |
| HTTP 客户端 | Axios | 1.6 |
| 构建工具 | Vite | 4.5 |

## 项目结构

```
news-project/
├── news-recommend/          # Spring Boot 后端
│   ├── src/main/java/com/news/recommend/
│   │   ├── config/          # 配置 (CORS, Redis, Admin初始化)
│   │   ├── controller/      # REST 控制器
│   │   ├── service/         # 业务逻辑层
│   │   │   └── impl/        # 服务实现
│   │   ├── mapper/          # MyBatis Mapper 接口
│   │   ├── pojo/            # 数据对象 (实体, 分页, 响应)
│   │   ├── exception/       # 全局异常处理
│   │   └── utils/           # 工具类 (JWT, 密码)
│   ├── src/main/resources/
│   │   ├── application.yaml # 主配置
│   │   ├── mapper/          # MyBatis XML 映射文件
│   │   └── db/              # 数据库初始化脚本
│   └── pom.xml
├── news-recommend-web/      # Vue 3 前端
│   ├── src/
│   │   ├── api/             # API 请求封装
│   │   ├── components/      # 公共组件
│   │   ├── router/          # 路由配置
│   │   ├── stores/          # Pinia 状态管理
│   │   ├── utils/           # 工具函数
│   │   └── views/           # 页面组件
│   ├── vite.config.js
│   └── package.json
├── docs/                    # 设计文档
├── docker-compose.yml       # 本地开发环境
└── README.md
```

## 功能特性

- **用户系统**: 注册、登录、个人信息管理、头像上传
- **新闻浏览**: 分类浏览、关键词搜索、新闻详情
- **交互功能**: 点赞、评论(含回复)、收藏、分享
- **热度算法**: 基于浏览/点赞/评论/收藏/分享 + 时间衰减的综合热度计算
- **推荐系统**: 热门推荐、个性化推荐(基于用户行为偏好)、分类推荐
- **Redis 缓存**: 热榜缓存、用户偏好缓存、分类缓存
- **后台管理**: 新闻管理、用户管理、评论管理、数据指标修改

## 快速启动

### 前置要求

- JDK 17+
- Maven 3.6+
- Node.js 18+
- MySQL 8.0+
- Redis 7.0+

### 1. 启动依赖服务

```bash
docker compose up -d
```

### 2. 初始化数据库

```bash
mysql -u root -p < news-recommend/src/main/resources/db/init.sql
```

### 3. 配置环境变量 (可选)

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_password
export JWT_SECRET=your_jwt_secret
export ADMIN_DEFAULT_PASSWORD=your_admin_password
```

### 4. 启动后端

```bash
cd news-recommend
mvn spring-boot:run
```

应用启动后访问 http://localhost:8080

### 5. 启动前端开发服务器

```bash
cd news-recommend-web
npm install
npm run dev
```

前端开发服务器运行在 http://localhost:5173，自动代理 `/api` 请求到后端。

### 默认管理员账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 由 `ADMIN_DEFAULT_PASSWORD` 环境变量配置 |

首次启动后请立即修改默认密码。

## API 概览

| 模块 | 基础路径 | 说明 |
|------|----------|------|
| 用户 | `/api/user` | 注册、登录、信息修改、头像上传 |
| 新闻 | `/api/news` | 列表、详情、搜索、点赞/收藏/分享 |
| 评论 | `/api/comment` | 发表、删除、点赞、列表 |
| 分类 | `/api/category` | 分类列表 |
| 收藏 | `/api/favorite` | 收藏/取消收藏、收藏列表 |
| 推荐 | `/api/recommend` | 热门推荐、个性化推荐 |
| 用户行为 | `/api/behavior` | 行为记录、偏好更新 |
| 管理 | `/api/admin` | 新闻/用户/评论管理 |

## 架构亮点

1. **分层清晰**: Controller → Service → Mapper 三层架构，职责明确
2. **缓存策略**: Redis 缓存热榜、用户偏好、分类新闻，30分钟过期
3. **热度算法**: 多维度加权 (浏览×1 + 点赞×3 + 评论×5 + 收藏×4 + 分享×2) × 时间衰减
4. **软删除**: 评论和分类使用状态标记软删除，保留数据可追溯
5. **统一响应**: `Result<T>` 统一封装 API 响应 (code, message, data)
6. **全局异常处理**: `@RestControllerAdvice` 统一异常拦截
7. **JWT 认证**: HMAC256 签名，24小时过期，BCrypt 密码哈希
