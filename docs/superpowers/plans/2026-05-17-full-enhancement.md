# 全站增强实施计划

> **For agentic workers:** Use `superpowers:dispatching-parallel-agents` for independent batches, `superpowers:subagent-driven-development` for sequential tasks within each area.

**Goal:** 将新闻推荐项目从"好看"提升到"面试级别的完美项目"——动效、移动端、测试、SEO/PWA、暗黑模式、性能优化全方面覆盖。

**Architecture:** 基于现有 Vue 3 + Vite + Element Plus + Pinia 前端架构，通过模块化增强实现零侵入式升级。每个增强方向独立可测，最终集成验证。

**Tech Stack:** Vue 3.4, Vite 4.5, GSAP (ScrollTrigger), Vitest, Cypress, Workbox (Vite PWA plugin)

---

## File Structure Changes

### 新增文件
- `news-recommend-web/src/composables/useGsapAnimation.js` — GSAP 滚动动画组合式函数
- `news-recommend-web/src/composables/useDarkMode.js` — 暗黑模式状态管理
- `news-recommend-web/src/composables/useLazyLoad.js` — 图片懒加载
- `news-recommend-web/src/components/TransitionWrapper.vue` — 页面过渡包装器
- `news-recommend-web/src/components/MetaTags.vue` — SEO meta 标签动态管理
- `news-recommend-web/vite.config.js` → 修改（PWA 配置、性能优化）
- `news-recommend-web/vitest.config.js` — Vitest 测试配置
- `news-recommend-web/cypress.config.js` — Cypress E2E 配置
- `news-recommend-web/src/__tests__/` — Vitest 测试目录
- `news-recommend-web/cypress/e2e/` — Cypress E2E 测试目录
- `news-recommend-web/public/robots.txt` — 搜索引擎爬虫规则
- `news-recommend-web/public/manifest.json` — PWA 清单
- `news-recommend-web/public/icons/` — PWA 图标
- `news-recommend-web/src/styles/dark-theme.css` — 暗黑模式样式覆盖

### 修改文件
- `news-recommend-web/package.json` — 添加依赖
- `news-recommend-web/src/main.js` — 注册全局组件、初始化暗黑模式
- `news-recommend-web/src/App.vue` — 页面过渡、暗黑模式 class
- `news-recommend-web/src/router/index.js` — 路由懒加载优化、滚动行为
- `news-recommend-web/src/styles/design-system.css` — 添加 CSS 变量、暗黑变量
- `news-recommend-web/index.html` — meta 标签、theme-color、manifest 链接
- `news-recommend-web/src/views/Home.vue` — GSAP 滚动动画
- `news-recommend-web/src/components/NewsCard.vue` — 懒加载、悬停动效
- `news-recommend-web/src/components/NavBar.vue` — 移动端汉堡菜单
- `news-recommend-web/src/views/NewsDetail.vue` — 视差效果
- 所有视图文件 — 移动端响应式断点修复

---

## Task Batches

### Batch A: 动效增强 (GSAP + Transitions)
**Goal:** 让页面动起来，有杂志级阅读体验

- [ ] **Step A1: 安装 GSAP**
  Run: `cd news-recommend-web && npm install gsap`
  
- [ ] **Step A2: 创建 useGsapAnimation 组合式函数**
  File: `news-recommend-web/src/composables/useGsapAnimation.js`
  封装 ScrollTrigger 的 fade-up, stagger, parallax 常用动画模式。

- [ ] **Step A3: 创建 TransitionWrapper 组件**
  File: `news-recommend-web/src/components/TransitionWrapper.vue`
  Vue `<Transition>` 包装器，实现页面切换的淡入+轻微位移。

- [ ] **Step A4: 集成到 App.vue**
  修改 `App.vue`：用 `<TransitionWrapper>` 包裹 `<router-view>`。

- [ ] **Step A5: Home.vue 滚动动画**
  修改 `views/Home.vue`：使用 GSAP ScrollTrigger 实现 hero 区域视差、新闻卡片 stagger 入场。

- [ ] **Step A6: NewsDetail.vue 视差**
  修改 `views/NewsDetail.vue`：封面图视差滚动、内容区块 fade-up。

- [ ] **Step A7: NewsCard.vue 悬停动效**
  修改 `components/NewsCard.vue`：图片 scale + 阴影增强的流畅悬停。

- [ ] **Step A8: 提交**
  ```bash
  git add -A
  git commit -m "feat(animation): GSAP scroll animations, page transitions, parallax effects"
  ```

### Batch B: 移动端适配审计
**Goal:** 所有页面在手机 (<768px) 上完美显示

- [ ] **Step B1: 创建移动端断点工具**
  File: `news-recommend-web/src/composables/useMobile.js`
  基于 `window.matchMedia` 的响应式断点检测。

- [ ] **Step B2: NavBar.vue 移动端汉堡菜单**
  修改 `components/NavBar.vue`：小屏幕下折叠为汉堡菜单 + 底部导航栏。

- [ ] **Step B3: Home.vue 移动端布局**
  修改 `views/Home.vue`：单列布局、减小字体、调整间距。

- [ ] **Step B4: NewsDetail.vue 移动端**
  修改 `views/NewsDetail.vue`：全宽图片、可读字体大小、评论区折叠。

- [ ] **Step B5: 批量修复其他页面**
  修改 `views/Search.vue`, `views/Profile.vue`, `views/Favorites.vue`, `views/Categories.vue`, `views/Category.vue`, `views/Login.vue`, `views/Register.vue`：添加移动端媒体查询。

- [ ] **Step B6: Admin 页面移动端**
  修改 `views/Admin.vue`, `views/admin/*.vue`：表格横向滚动、简化布局。

- [ ] **Step B7: 提交**
  ```bash
  git add -A
  git commit -m "feat(mobile): full responsive audit, hamburger nav, mobile-first breakpoints"
  ```

### Batch C: 测试体系 (Vitest + Cypress)
**Goal:** 可运行的测试覆盖核心业务逻辑

- [ ] **Step C1: 安装测试依赖**
  Run: `cd news-recommend-web && npm install -D vitest @vue/test-utils jsdom cypress @cypress/vue`

- [ ] **Step C2: Vitest 配置**
  File: `news-recommend-web/vitest.config.js`
  配置 Vue 测试环境、别名解析。

- [ ] **Step C3: Cypress 配置**
  File: `news-recommend-web/cypress.config.js`
  配置 E2E 测试基础 URL、录制。

- [ ] **Step C4: 编写单元测试 — formatters.js**
  File: `news-recommend-web/src/__tests__/formatters.test.js`
  测试 `stripHtml` 函数。

- [ ] **Step C5: 编写单元测试 — auth store**
  File: `news-recommend-web/src/__tests__/auth.test.js`
  测试 Pinia auth store 的登录/登出逻辑。

- [ ] **Step C6: 编写 E2E 测试 — 登录流程**
  File: `news-recommend-web/cypress/e2e/login.cy.js`
  测试完整的登录、跳转、登出流程。

- [ ] **Step C7: 编写 E2E 测试 — 新闻浏览**
  File: `news-recommend-web/cypress/e2e/news.cy.js`
  测试首页加载、新闻点击、详情页显示。

- [ ] **Step C8: 添加测试脚本到 package.json**
  修改 `package.json`：添加 `"test": "vitest"`, `"test:e2e": "cypress open"`。

- [ ] **Step C9: 提交**
  ```bash
  git add -A
  git commit -m "test: Vitest unit tests + Cypress E2E for auth and news flow"
  ```

### Batch D: SEO & PWA
**Goal:** 可被搜索引擎索引，可安装为 PWA

- [ ] **Step D1: 修改 index.html meta 标签**
  修改 `news-recommend-web/index.html`：添加 description, keywords, author, theme-color, og:title, og:description, og:image, twitter:card。

- [ ] **Step D2: 创建 MetaTags.vue 组件**
  File: `news-recommend-web/src/components/MetaTags.vue`
  基于路由动态更新 meta 信息（vue-meta 替代方案，用原生 document.title + meta）。

- [ ] **Step D3: 创建 robots.txt**
  File: `news-recommend-web/public/robots.txt`
  Allow 所有，指向 sitemap。

- [ ] **Step D4: 创建 PWA manifest**
  File: `news-recommend-web/public/manifest.json`
  name, short_name, icons, theme_color, background_color, display: standalone。

- [ ] **Step D5: 添加 PWA icons**
  在 `news-recommend-web/public/icons/` 下生成/放置 192x192 和 512x512 图标（可用简单的 SVG 内联生成 PNG 或用在线工具，这里用 SVG 占位）。

- [ ] **Step D6: Vite PWA 配置**
  修改 `news-recommend-web/vite.config.js`：添加 `vite-plugin-pwa` 或手动 Workbox 配置。
  实际上 Vite 可以直接用 manifest.json，不需要额外插件。
  修改 `vite.config.js` 的 build 配置优化。

- [ ] **Step D7: 提交**
  ```bash
  git add -A
  git commit -m "feat(seo+pwa): meta tags, Open Graph, manifest, robots.txt, theme-color"
  ```

### Batch E: 暗黑模式
**Goal:** 基于 Botanical 设计系统的深色主题

- [ ] **Step E1: 扩展 design-system.css 添加暗黑变量**
  修改 `news-recommend-web/src/styles/design-system.css`：在 `:root` 同级添加 `[data-theme="dark"]` 变量覆盖。
  深色主题色板：深绿 `#1A2420` 背景、暖白 `#E8E4DD` 文字、柔和鼠尾草 `#A8B5A0` 强调。

- [ ] **Step E2: 创建 dark-theme.css**
  File: `news-recommend-web/src/styles/dark-theme.css`
  Element Plus 暗黑覆盖、特定组件深色样式。

- [ ] **Step E3: 创建 useDarkMode composable**
  File: `news-recommend-web/src/composables/useDarkMode.js`
  localStorage 持久化、系统偏好检测、`data-theme` attribute 切换。

- [ ] **Step E4: 集成到 main.js**
  修改 `main.js`：导入 `dark-theme.css`，初始化暗黑模式。

- [ ] **Step E5: NavBar.vue 添加主题切换按钮**
  修改 `components/NavBar.vue`：添加太阳/月亮图标切换按钮。

- [ ] **Step E6: App.vue 适配**
  修改 `App.vue`：确保 body 背景色跟随主题。

- [ ] **Step E7: 提交**
  ```bash
  git add -A
  git commit -m "feat(dark-mode): botanical dark theme, system preference, toggle in navbar"
  ```

### Batch F: 性能优化
**Goal:** Lighthouse 90+ 分

- [ ] **Step F1: 图片懒加载 composable**
  File: `news-recommend-web/src/composables/useLazyLoad.js`
  基于 IntersectionObserver 的图片懒加载。

- [ ] **Step F2: NewsCard.vue 集成懒加载**
  修改 `components/NewsCard.vue`：新闻图片使用懒加载，添加 skeleton/模糊占位。

- [ ] **Step F3: 路由预加载**
  修改 `router/index.js`：添加 `router.beforeResolve` 预加载下一页数据。

- [ ] **Step F4: Vite 构建优化**
  修改 `vite.config.js`：
  - 代码分割 `manualChunks`
  - 压缩 CSS
  - 资源内联阈值
  - `build.target: 'es2020'`

- [ ] **Step F5: 字体加载优化**
  修改 `index.html`：Google Fonts 添加 `display=swap`。

- [ ] **Step F6: 打包分析（可选但推荐）**
  Run: `npm install -D rollup-plugin-visualizer`
  修改 `vite.config.js` 添加 visualizer，运行后查看报告。

- [ ] **Step F7: 提交**
  ```bash
  git add -A
  git commit -m "perf: lazy loading, route prefetch, code splitting, font optimization"
  ```

---

## Integration & Final Verification

- [ ] **Step I1: 完整构建测试**
  Run: `npm run build`
  Expected: 0 errors, 0 warnings

- [ ] **Step I2: 运行单元测试**
  Run: `npm test`
  Expected: all pass

- [ ] **Step I3: 开发服务器验证**
  Run: `npm run dev`
  Verify: 暗黑模式切换、移动端布局、GSAP 动画、PWA 安装提示

- [ ] **Step I4: 部署到 Gitee**
  ```bash
  git push news-project codex/RSS
  ```

- [ ] **Step I5: 最终提交**
  ```bash
  git commit -m "release: v1.1.0 — animation, mobile, tests, SEO/PWA, dark mode, performance"
  ```

---

## Spec Coverage Check

| 要求 | 对应 Batch | 状态 |
|---|---|---|
| GSAP 滚动动画 | A | ✅ |
| 页面过渡效果 | A | ✅ |
| 视差效果 | A | ✅ |
| 移动端汉堡菜单 | B | ✅ |
| 移动端响应式布局 | B | ✅ |
| Vitest 单元测试 | C | ✅ |
| Cypress E2E 测试 | C | ✅ |
| Meta / Open Graph | D | ✅ |
| PWA manifest | D | ✅ |
| 暗黑模式 toggle | E | ✅ |
| 系统偏好检测 | E | ✅ |
| 图片懒加载 | F | ✅ |
| 路由预加载 | F | ✅ |
| 代码分割 | F | ✅ |

---

**Execution Strategy:**
- Batches A, D, E, F 可以**并行**启动（不同文件，无冲突）
- Batch B 依赖 Batch A 的动画效果（避免移动端和动效冲突），建议 A 完成后启动
- Batch C 测试依赖所有功能完成，建议最后启动
- Batch D 的 MetaTags 组件需要在 Batch A 的页面结构确定后集成，但基础 meta 可以先行
