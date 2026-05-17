# Code Audit Fixes Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix all CRITICAL, HIGH, and MEDIUM issues found in the code audit across frontend and backend.

**Architecture:** Fix issues in dependency order — data layer first, then backend logic, then frontend. Security/auth interceptor added as a cross-cutting concern. Each task is independent where possible.

**Tech Stack:** Spring Boot (Java 23), Vue 3 + Element Plus, MyBatis, Redis, MySQL

---

## Summary Table

| Task | Severity | Description |
|------|----------|-------------|
| 1 | CRITICAL | Fix FavoriteMapper column mapping bug |
| 2 | CRITICAL | Add JWT auth interceptor + admin role check |
| 3 | CRITICAL | Fix frontend missing icon imports (4 files) |
| 4 | CRITICAL | Fix CommentSection hardcoded localhost + null avatar |
| 5 | CRITICAL | Add missing source_url column in init.sql |
| 6 | HIGH | Fix double error messages in Axios interceptor |
| 7 | HIGH | Fix Profile.vue password change localStorage cleanup |
| 8 | HIGH | Fix router admin guard + root redirect |
| 9 | HIGH | Fix RssFetchService (poster URL, XSS, keywords, DI) |
| 10 | MEDIUM | Remove duplicate WebMvcConfig resource handler |
| 11 | MEDIUM | Fix NewsDetail share clipboard + route watch |
| 12 | MEDIUM | Remove ineffective keep-alive |
| 13 | HIGH | Externalize secrets in application.yaml |
| 14 | MEDIUM | Add proper 404 page |
| 15 | - | Rebuild + verify + final commit |

**Execution order:** Tasks 1-5 are CRITICAL and should be done first. Tasks 6-9 are HIGH. Tasks 10-14 are MEDIUM. Task 15 is final verification.

---

## File Structure

### Backend Files
- **CREATE** `JwtAuthInterceptor.java` — JWT authentication interceptor
- **CREATE** `AdminInterceptor.java` — Admin role check interceptor
- **DELETE** `WebMvcConfig.java` — duplicate resource handler
- **CREATE** `NotFound.vue` — 404 page
- **MODIFY** `WebConfig.java` — register interceptors, add /upload/ handler
- **MODIFY** `RssFetchService.java` — fix poster URL, XSS, keywords, DI
- **MODIFY** `FavoriteMapper.xml` — fix newsId column mapping
- **MODIFY** `init.sql` — add source_url column
- **MODIFY** `application.yaml` — externalize secrets
- **MODIFY** `application-dev.yml` — fix comment

### Frontend Files
- **MODIFY** `NewsDetail.vue` — add icons, share clipboard, route watch
- **MODIFY** `Register.vue` — add TrendCharts import
- **MODIFY** `Favorites.vue` — add missing icons
- **MODIFY** `Profile.vue` — add Camera import, fix localStorage cleanup
- **MODIFY** `CommentSection.vue` — fix hardcoded localhost, use getAvatarUrl
- **MODIFY** `request.js` — remove ElMessage from interceptor
- **MODIFY** `router/index.js` — admin guard on upload route, root redirect, 404 page
- **MODIFY** `NavBar.vue` — guard 上传新闻 with admin check
- **MODIFY** `App.vue` — remove keep-alive

---

## Task 1: Fix FavoriteMapper.xml column mapping (CRITICAL)

**Files:**
- Modify: `news-recommend/src/main/resources/mapper/FavoriteMapper.xml`

- [ ] **Fix FavoriteResultMap to use `news_id` column**

Change line 8 from `<result property="newsId" column="fav_news_id"/>` to `<result property="newsId" column="news_id"/>`.

Change line 15 from `<result property="newsId" column="fav_news_id"/>` to `<result property="newsId" column="news_id"/>`.

- [ ] **Fix findByUserIdWithNews query — rename column alias for news.id**

In the SQL (around line 55), change `f.news_id as fav_news_id` to `f.news_id`, and change `n.id as news_id` to `n.id as news_entity_id`.

Update the `FavoriteWithNewsResultMap` association to use `<id property="id" column="news_entity_id"/>` instead of `<id property="id" column="news_id"/>`.

- [ ] **Verify and commit**

```bash
git add news-recommend/src/main/resources/mapper/FavoriteMapper.xml
git commit -m "fix: FavoriteMapper newsId column mapping bug"
```

---

## Task 2: Add JWT Auth Interceptor (CRITICAL)

**Files:**
- Create: `news-recommend/src/main/java/com/news/recommend/config/JwtAuthInterceptor.java`
- Create: `news-recommend/src/main/java/com/news/recommend/config/AdminInterceptor.java`
- Modify: `news-recommend/src/main/java/com/news/recommend/config/WebConfig.java`
- Delete: `news-recommend/src/main/java/com/news/recommend/config/WebMvcConfig.java`

- [ ] **Create JwtAuthInterceptor.java**

```java
package com.news.recommend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.news.recommend.pojo.Result;
import com.news.recommend.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                if (jwtUtil.validateToken(token)) {
                    request.setAttribute("userId", jwtUtil.getUserId(token));
                    request.setAttribute("username", jwtUtil.getUsername(token));
                    return true;
                }
            } catch (Exception ignored) {
            }
        }

        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(401);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, "未登录或登录已过期")));
        return false;
    }
}
```

- [ ] **Create AdminInterceptor.java**

```java
package com.news.recommend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.news.recommend.pojo.Result;
import com.news.recommend.pojo.Admin;
import com.news.recommend.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Autowired
    private AdminService adminService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(401);
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, "未登录")));
            return false;
        }

        String username = (String) request.getAttribute("username");
        Admin admin = adminService.findByUsername(username);
        if (admin == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(403);
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(403, "无管理员权限")));
            return false;
        }

        request.setAttribute("isAdmin", true);
        return true;
    }
}
```

- [ ] **Rewrite WebConfig.java** — register interceptors, add `/upload/` handler, remove duplicate:

```java
package com.news.recommend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-path:./uploads/avatars}")
    private String uploadPath;

    @Autowired
    private JwtAuthInterceptor jwtAuthInterceptor;

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/user/login",
                        "/api/user/register",
                        "/api/news/list",
                        "/api/news/detail/**",
                        "/api/news/hot",
                        "/api/news/search",
                        "/api/category/**",
                        "/api/recommend/**"
                );

        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/api/admin/**");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String projectDir = System.getProperty("user.dir");
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/");
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + projectDir + "/upload/");
    }
}
```

- [ ] **Delete WebMvcConfig.java**

Delete `news-recommend/src/main/java/com/news/recommend/config/WebMvcConfig.java`.

- [ ] **Commit**

```bash
git add -A
git commit -m "feat: add JWT auth interceptor and admin role check"
```

---

## Task 3: Fix frontend icon imports (CRITICAL)

**Files:**
- Modify: `news-recommend-web/src/views/NewsDetail.vue`
- Modify: `news-recommend-web/src/views/Register.vue`
- Modify: `news-recommend-web/src/views/Favorites.vue`
- Modify: `news-recommend-web/src/views/Profile.vue`

- [ ] **NewsDetail.vue** — add `User, Calendar, View` to icon import on line 78:

```js
import { Star, StarFilled, Share, Link, TopRight, User, Calendar, View } from '@element-plus/icons-vue'
```

- [ ] **Register.vue** — add `TrendCharts` import:

```js
import { TrendCharts } from '@element-plus/icons-vue'
```

- [ ] **Favorites.vue** — change line 88 icon import to:

```js
import { Delete, Compass, User, View, Star } from '@element-plus/icons-vue'
```

- [ ] **Profile.vue** — add Camera import:

```js
import { Camera } from '@element-plus/icons-vue'
```

- [ ] **Commit**

```bash
git add news-recommend-web/src/views/
git commit -m "fix: add missing icon imports in NewsDetail, Register, Favorites, Profile"
```

---

## Task 4: Fix CommentSection.vue (CRITICAL)

**Files:**
- Modify: `news-recommend-web/src/components/CommentSection.vue`

- [ ] **Add imports** — add `getAvatarUrl` from formatters and `useAuthStore`:

```js
import { getAvatarUrl } from '../utils/formatters'
import { useAuthStore } from '../stores/auth'
```

- [ ] **Replace hardcoded avatar logic** (lines 142-146):

```js
const currentUserId = ref(localStorage.getItem('userId'))
const authStore = useAuthStore()
const currentUserAvatar = computed(() => getAvatarUrl(authStore.avatar))
```

- [ ] **Delete local `getAvatarUrl` function** (lines 280-285). The imported one will be used instead.

- [ ] **Commit**

```bash
git add news-recommend-web/src/components/CommentSection.vue
git commit -m "fix: replace hardcoded localhost URLs with getAvatarUrl utility"
```

---

## Task 5: Add missing source_url column in init.sql (CRITICAL)

**Files:**
- Modify: `news-recommend/src/main/resources/db/init.sql`

- [ ] **Add `source_url` column to news CREATE TABLE** — after `cover_image` line:

```sql
`source_url` VARCHAR(500) COMMENT '原文链接',
```

- [ ] **Commit**

```bash
git add news-recommend/src/main/resources/db/init.sql
git commit -m "fix: add missing source_url column to news table init.sql"
```

---

## Task 6: Fix double error messages (HIGH)

**Files:**
- Modify: `news-recommend-web/src/utils/request.js`

- [ ] **Remove ElMessage from interceptor** — rewrite entire file:

```js
import axios from 'axios'
import { useAuthStore } from '../stores/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(
  config => {
    const authStore = useAuthStore()
    const headers = authStore.getAuthHeaders()
    if (headers.Authorization) {
      config.headers.Authorization = headers.Authorization
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      if (res.code === 401) {
        const authStore = useAuthStore()
        authStore.clearAuth()
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    if (error.response?.status === 401) {
      const authStore = useAuthStore()
      authStore.clearAuth()
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default request
```

Key changes: removed `ElMessage` import, removed `ElMessage.error()` calls from both success and error handlers.

- [ ] **Commit**

```bash
git add news-recommend-web/src/utils/request.js
git commit -m "fix: remove duplicate error messages from axios interceptor"
```

---

## Task 7: Fix Profile.vue localStorage cleanup (HIGH)

**Files:**
- Modify: `news-recommend-web/src/views/Profile.vue`

- [ ] **Replace manual localStorage removal with `authStore.clearAuth()`** (lines 408-413):

```js
setTimeout(() => {
  authStore.clearAuth()
  window.location.href = '/login'
}, 1500)
```

- [ ] **Remove dead `login-success` event dispatches** — find and remove all `window.dispatchEvent(new CustomEvent('login-success'))` lines in Profile.vue.

- [ ] **Commit**

```bash
git add news-recommend-web/src/views/Profile.vue
git commit -m "fix: use authStore.clearAuth() on password change and remove dead events"
```

---

## Task 8: Fix router admin guard + root redirect (HIGH)

**Files:**
- Modify: `news-recommend-web/src/router/index.js`
- Modify: `news-recommend-web/src/components/NavBar.vue`

- [ ] **Add `requiresAdmin` meta to upload route** (line 15):

```js
{ path: '/admin/news/upload', name: 'NewsUpload', component: () => import('../views/admin/NewsUpload.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
```

- [ ] **Change root redirect** from `/login` to `/home` (line 4):

```js
{ path: '/', name: 'Root', redirect: '/home' },
```

- [ ] **In NavBar.vue**, add `v-if="authStore.isAdmin"` to the 上传新闻 menu item so only admins see it.

- [ ] **Commit**

```bash
git add news-recommend-web/src/router/index.js news-recommend-web/src/components/NavBar.vue
git commit -m "fix: restrict upload route to admins, fix root redirect"
```

---

## Task 9: Fix RssFetchService (HIGH)

**Files:**
- Modify: `news-recommend/src/main/java/com/news/recommend/service/RssFetchService.java`

- [ ] **Remove hardcoded poster URL** — in `buildHtmlContent`, remove the `poster` attribute from the video tag. Remove the entire line:
```java
html.append("poster=\"https://p5.img.cctvpic.com/fmspic/2026/05/17/").append(videoGuid).append("-1.jpg\" ");
```

- [ ] **Fix DI to use interface** — change `RecommendServiceImpl` to `RecommendService`:
```java
@Autowired
private RecommendService recommendService;
```
Add import: `import com.news.recommend.service.RecommendService;`

- [ ] **Remove duplicate keyword** — in CATEGORY_KEYWORDS, category 5 has `"制裁"` listed twice. Remove one.

- [ ] **Add XSS sanitization** — add `sanitizeHtml` method and call it in `buildHtmlContent` before appending `body`, and in `buildSummary` before truncating:

```java
private String sanitizeHtml(String html) {
    if (html == null) return null;
    html = html.replaceAll("(?i)<script[^>]*>.*?</script>", "");
    html = html.replaceAll("(?i)<iframe[^>]*>.*?</iframe>", "");
    html = html.replaceAll("(?i)<script[^>]*/>", "");
    html = html.replaceAll("(?i)<iframe[^>]*/>", "");
    html = html.replaceAll("(?i)\\s+on\\w+\\s*=\\s*\"[^\"]*\"", "");
    html = html.replaceAll("(?i)\\s+on\\w+\\s*=\\s*'[^']*'", "");
    html = html.replaceAll("(?i)\\s+on\\w+\\s*=\\s*[^\\s>]+", "");
    return html;
}
```

In `buildHtmlContent`, change `html.append(body);` to `html.append(sanitizeHtml(body));`.

In `buildSummary`, change `desc = stripTags(desc);` to `desc = stripTags(sanitizeHtml(desc));`.

- [ ] **Commit**

```bash
git add news-recommend/src/main/java/com/news/recommend/service/RssFetchService.java
git commit -m "fix: RSS poster URL, XSS sanitization, interface DI, duplicate keyword"
```

---

## Task 10: Remove duplicate WebMvcConfig (MEDIUM)

This is already covered by Task 2 (delete WebMvcConfig.java and consolidate resource handlers in WebConfig.java).

- [ ] **Already done in Task 2** — WebMvcConfig.java is deleted, WebConfig.java has both `/uploads/` and `/upload/` handlers.

---

## Task 11: Fix NewsDetail.vue share + route watch (MEDIUM)

**Files:**
- Modify: `news-recommend-web/src/views/NewsDetail.vue`

- [ ] **Fix share button to actually copy link**: Replace `handleShare` function:

```js
const handleShare = async () => {
  const prevCount = news.value.shareCount
  news.value.shareCount++
  try {
    await shareNews(news.value.id)
    const url = window.location.origin + '/news/' + news.value.id
    try {
      await navigator.clipboard.writeText(url)
      ElMessage.success('分享链接已复制')
    } catch {
      ElMessage.success('分享成功')
    }
  } catch (e) {
    news.value.shareCount = prevCount
    ElMessage.error('分享失败')
  }
}
```

- [ ] **Add route watch** — after `onMounted`, add:

```js
watch(() => route.params.id, (newId) => {
  if (newId) fetchNews()
})
```

- [ ] **Commit**

```bash
git add news-recommend-web/src/views/NewsDetail.vue
git commit -m "fix: NewsDetail share clipboard copy and route watch"
```

---

## Task 12: Remove ineffective keep-alive (MEDIUM)

**Files:**
- Modify: `news-recommend-web/src/App.vue`

- [ ] **Remove `<keep-alive>` tags** — change:

```html
<keep-alive>
  <router-view v-if="$route.meta.keepAlive" />
</keep-alive>
<router-view v-else />
```

to just:

```html
<router-view />
```

- [ ] **Commit**

```bash
git add news-recommend-web/src/App.vue
git commit -m "fix: remove ineffective keep-alive (no routes define keepAlive)"
```

---

## Task 13: Externalize secrets (HIGH)

**Files:**
- Modify: `news-recommend/src/main/resources/application.yaml`
- Modify: `news-recommend/src/main/resources/application-dev.yml`

- [ ] **Update application.yaml** — replace hardcoded values:

In MySQL section: `username: ${DB_USERNAME:root}` and `password: ${DB_PASSWORD:root123456}`
In Redis section: `password: ${REDIS_PASSWORD:}`
In JWT section: `secret: ${JWT_SECRET:news-recommend-secret-key-2024}`

- [ ] **Fix application-dev.yml** — change top comment from "copy this file as application-dev.yml" to "Development profile configuration"

- [ ] **Commit**

```bash
git add news-recommend/src/main/resources/application.yaml news-recommend/src/main/resources/application-dev.yml
git commit -m "fix: externalize secrets as env vars"
```

---

## Task 14: Add 404 page (MEDIUM)

**Files:**
- Modify: `news-recommend-web/src/router/index.js`
- Create: `news-recommend-web/src/views/NotFound.vue`

- [ ] **Change catch-all route** in router:

```js
{ path: '/:pathMatch(.*)*', name: 'NotFound', component: () => import('../views/NotFound.vue') }
```

- [ ] **Create NotFound.vue**:

```vue
<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面未找到</p>
    <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}
.not-found h1 {
  font-size: 120px;
  color: #409eff;
  margin: 0;
}
.not-found p {
  font-size: 18px;
  color: #909399;
  margin: 16px 0 32px;
}
</style>
```

- [ ] **Commit**

```bash
git add news-recommend-web/src/router/index.js news-recommend-web/src/views/NotFound.vue
git commit -m "feat: add 404 page instead of silent redirect"
```

---

## Task 15: Rebuild + verify

- [ ] **Rebuild backend**: `cd news-recommend && mvn package -DskipTests -q`
- [ ] **Restart backend**, verify frontend compiles without errors
- [ ] **Test**: login, news listing, favorites, categories
- [ ] **Recategorize news**: call `/api/admin/rss/recategorize` and `/api/recommend/refresh`
- [ ] **Final commit if any remaining changes**