# 用户端新闻发布（HTML富文本 + 媒体上传）

**日期**: 2026-05-17
**状态**: approved

## 概述

为用户端和管理端添加HTML富文本新闻发布功能，支持图片和视频上传。

## 编辑器

选用 @wangeditor/editor (WangEditor v5)，轻量、中文友好、内置图片/视频上传工具栏。

## 后端

- 新增 `FileController.java`：`POST /api/upload/image`、`POST /api/upload/video`
- 存储路径：`static/upload/images/` 和 `static/upload/videos/`
- 图片限制5MB，视频限制50MB
- 返回可访问URL

## 前端

### 新增
- `views/NewsPublish.vue` — 用户端发布页（WangEditor富文本）
- 安装 `@wangeditor/editor` + `@wangeditor/editor-for-vue`

### 修改
- `views/admin/NewsUpload.vue` — 升级为富文本编辑器
- `router/index.js` — 新增 `/news/publish` 路由
- `components/NavBar.vue` — 添加"发布新闻"入口
- `package.json` — 新增依赖

### NavBar 入口
- 用户端：所有登录用户可见"发布新闻"
- 管理端：管理员可见"管理"和"上传新闻"（升级为富文本）
