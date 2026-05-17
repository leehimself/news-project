# 用户端新闻发布（HTML富文本 + 媒体上传） Implementation Plan

> **For agentic workers:** Execute tasks sequentially. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add user-facing news publish page with HTML rich text editor (WangEditor) and image/video upload support.

**Architecture:** Spring Boot file upload controller stores media to static/upload/ and returns URLs. Vue 3 frontend uses WangEditor for rich text editing with toolbar for images/videos. NavBar adds "发布新闻" for all logged-in users.

**Tech Stack:** Spring Boot 3.2 + MultipartFile, WangEditor v5, Element Plus, Vue 3

---

### Task 1: Backend File Upload Controller

**Files:**
- Create: `news-recommend/src/main/java/com/news/recommend/controller/FileController.java`

- [ ] **Step 1: Create FileController**

```java
package com.news.recommend.controller;

import com.news.recommend.pojo.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/upload")
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 50 * 1024 * 1024;
    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp", "image/svg+xml");
    private static final Set<String> VIDEO_TYPES = Set.of("video/mp4", "video/webm", "video/ogg");

    @Value("${app.upload.dir:upload}")
    private String uploadDir;

    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "images", IMAGE_TYPES, MAX_IMAGE_SIZE);
    }

    @PostMapping("/video")
    public Result<Map<String, String>> uploadVideo(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "videos", VIDEO_TYPES, MAX_VIDEO_SIZE);
    }

    private Result<Map<String, String>> handleUpload(MultipartFile file, String subDir, Set<String> allowedTypes, long maxSize) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        if (file.getSize() > maxSize) {
            return Result.error("文件大小超过限制");
        }
        if (!allowedTypes.contains(file.getContentType())) {
            return Result.error("不支持的文件类型: " + file.getContentType());
        }

        try {
            String uploadPath = System.getProperty("user.dir") + File.separator + uploadDir + File.separator + subDir;
            Path dir = Paths.get(uploadPath);
            Files.createDirectories(dir);

            String originalName = file.getOriginalFilename();
            String ext = originalName != null && originalName.contains(".") ? originalName.substring(originalName.lastIndexOf(".")) : "";
            String newName = UUID.randomUUID().toString() + ext;

            Path targetPath = dir.resolve(newName);
            file.transferTo(targetPath.toFile());

            String url = "/" + uploadDir + "/" + subDir + "/" + newName;

            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("name", originalName);

            logger.info("文件上传成功: {}", url);
            return Result.success(result);
        } catch (IOException e) {
            logger.error("文件上传失败", e);
            return Result.error("文件上传失败");
        }
    }
}
```

- [ ] **Step 2: Configure Spring Boot to serve static upload files**

Modify: `news-recommend/src/main/resources/application.yaml`

Add after line 1 (server section):
```yaml
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 100MB
```

Full change: add `spring.servlet.multipart` config. Find the `spring:` section and add multipart config:

```
spring:
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 100MB
```

And add at end of file:
```yaml
app:
  upload:
    dir: upload
```

Already have `app.upload.dir: upload` via @Value default. The static resource mapping is automatic since upload/ is under the project root and Spring Boot serves static content from classpath. We need a WebMvcConfigurer to map `/upload/**` to file system:

Create: `news-recommend/src/main/java/com/news/recommend/config/WebMvcConfig.java`

```java
package com.news.recommend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:upload}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = new File(uploadDir).getAbsolutePath() + File.separator;
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + absolutePath);
    }
}
```

- [ ] **Step 3: Compile and verify**

Run: `mvn compile -f news-recommend/pom.xml -DskipTests -q`
Expected: BUILD SUCCESS

---

### Task 2: Frontend Install WangEditor

**Files:**
- Modify: `news-recommend-web/package.json`

- [ ] **Step 1: Install dependencies**

Run: `npm install @wangeditor/editor @wangeditor/editor-for-vue --save`
Workdir: `news-recommend-web`
Expected: packages added to node_modules and package.json

---

### Task 3: Create User-Facing NewsPublish.vue

**Files:**
- Create: `news-recommend-web/src/views/NewsPublish.vue`

- [ ] **Step 1: Create the page with WangEditor rich text editor**

Full file content:

```vue
<template>
  <div class="publish-page">
    <div class="page-header">
      <el-page-header @back="$router.push('/home')" title="返回首页">
        <template #content>
          <span class="header-title">
            <el-icon><Edit /></el-icon> 发布新闻
          </span>
        </template>
      </el-page-header>
    </div>

    <div class="publish-form">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large">
        <el-row :gutter="24">
          <el-col :span="16">
            <el-form-item label="新闻标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入新闻标题" maxlength="200" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="所属分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" class="full-width">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="新闻摘要" prop="summary">
          <el-input v-model="form.summary" type="textarea" :rows="2" placeholder="请输入新闻摘要..." maxlength="500" show-word-limit />
        </el-form-item>

        <el-form-item label="封面图片URL">
          <el-input v-model="form.coverImage" placeholder="请输入封面图片URL（选填）" />
        </el-form-item>

        <el-form-item label="新闻正文" prop="content" class="editor-item">
          <div class="editor-wrapper">
            <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" mode="default" class="editor-toolbar" />
            <Editor :defaultConfig="editorConfig" mode="default" v-model="form.content" @onCreated="handleCreated" class="editor-body" />
          </div>
        </el-form-item>

        <el-form-item class="form-actions">
          <el-button type="primary" :loading="submitting" @click="handleSubmit">发布新闻</el-button>
          <el-button @click="$router.push('/home')">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, shallowRef, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { createNews } from '../api/admin'
import { getCategoryList } from '../api/category'
import request from '../utils/request'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])
const editorRef = shallowRef()

const form = reactive({
  title: '',
  categoryId: null,
  summary: '',
  coverImage: '',
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入新闻标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  summary: [{ required: true, message: '请输入新闻摘要', trigger: 'blur' }],
  content: [{ required: true, message: '请输入新闻正文', trigger: 'blur' }]
}

const toolbarConfig = {
  excludeKeys: ['group-more-style']
}

const editorConfig = {
  placeholder: '请输入新闻正文内容...',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file, insertFn) {
        const formData = new FormData()
        formData.append('file', file)
        try {
          const res = await request.post('/upload/image', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          })
          insertFn(res.data.url, res.data.name, res.data.url)
        } catch (e) {
          ElMessage.error('图片上传失败')
        }
      }
    },
    uploadVideo: {
      async customUpload(file, insertFn) {
        const formData = new FormData()
        formData.append('file', file)
        try {
          const res = await request.post('/upload/video', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          })
          insertFn(res.data.url, res.data.name)
        } catch (e) {
          ElMessage.error('视频上传失败')
        }
      }
    }
  }
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    await createNews({
      title: form.title,
      categoryId: form.categoryId,
      summary: form.summary,
      coverImage: form.coverImage || null,
      content: form.content
    })
    ElMessage.success('新闻发布成功')
    router.push('/home')
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (e) {
    console.error(e)
  }
})

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) {
    editor.destroy()
  }
})
</script>

<style scoped>
.publish-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 24px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.publish-form {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.full-width {
  width: 100%;
}

.editor-item {
  display: block;
}

.editor-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.editor-toolbar {
  border-bottom: 1px solid #dcdfe6;
}

.editor-body {
  height: 500px;
  overflow-y: hidden;
}

.form-actions {
  margin-top: 10px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}
</style>
```

---

### Task 4: Upgrade Admin NewsUpload.vue to Rich Text

**Files:**
- Modify: `news-recommend-web/src/views/admin/NewsUpload.vue`

- [ ] **Step 1: Replace textarea content field with WangEditor**

Replace the existing `el-input type="textarea"` for content with WangEditor. The key changes to the existing file:

1. Add imports in `<script setup>`:
```js
import { shallowRef, onBeforeUnmount } from 'vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import request from '../../utils/request'
```

2. Add editor ref and config:
```js
const editorRef = shallowRef()

const editorConfig = {
  placeholder: '请输入新闻正文内容...',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file, insertFn) {
        const formData = new FormData()
        formData.append('file', file)
        try {
          const res = await request.post('/upload/image', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          })
          insertFn(res.data.url, res.data.name, res.data.url)
        } catch (e) {
          ElMessage.error('图片上传失败')
        }
      }
    },
    uploadVideo: {
      async customUpload(file, insertFn) {
        const formData = new FormData()
        formData.append('file', file)
        try {
          const res = await request.post('/upload/video', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          })
          insertFn(res.data.url, res.data.name)
        } catch (e) {
          ElMessage.error('视频上传失败')
        }
      }
    }
  }
}

const handleCreated = (editor) => {
  editorRef.value = editor
}
```

3. Replace the content form item in template:
```html
<el-form-item label="新闻正文" prop="content" class="editor-item">
  <div class="editor-wrapper">
    <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" mode="default" class="editor-toolbar" />
    <Editor :defaultConfig="editorConfig" mode="default" v-model="form.content" @onCreated="handleCreated" class="editor-body" />
  </div>
</el-form-item>
```

4. Add cleanup:
```js
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) {
    editor.destroy()
  }
})
```

5. Add CSS for editor:
```css
.editor-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.editor-toolbar {
  border-bottom: 1px solid #dcdfe6;
}

.editor-body {
  height: 500px;
  overflow-y: hidden;
}
```

---

### Task 5: Add Route and NavBar Entry

**Files:**
- Modify: `news-recommend-web/src/router/index.js`
- Modify: `news-recommend-web/src/components/NavBar.vue`

- [ ] **Step 1: Add route for user-facing publish page**

Add after the search route (index.js line ~10):
```js
{ path: '/news/publish', name: 'NewsPublish', component: () => import('../views/NewsPublish.vue'), meta: { requiresAuth: true } },
```

- [ ] **Step 2: Add "发布新闻" in NavBar for all logged-in users**

In NavBar.vue, after the search menu item:
```html
<el-menu-item index="search" @click="$router.push('/search')">搜索</el-menu-item>
-->
<el-menu-item index="search" @click="$router.push('/search')">搜索</el-menu-item>
<el-menu-item index="publish" @click="$router.push('/news/publish')">发布新闻</el-menu-item>
```

---

### Task 6: Build and Verify

- [ ] **Step 1: Compile backend**

Run: `mvn compile -f news-recommend/pom.xml -DskipTests -q`
Expected: BUILD SUCCESS

- [ ] **Step 2: Build frontend**

Run: `npx vite build`
Workdir: `news-recommend-web`
Expected: built successfully (no errors)

- [ ] **Step 3: Restart both services and test**

Restart backend, restart frontend, verify:
- Backend upload API: `POST http://localhost:8080/api/upload/image` with a test image
- Frontend page at `http://localhost:5173/news/publish` loads with WangEditor
- NavBar shows "发布新闻" menu item
