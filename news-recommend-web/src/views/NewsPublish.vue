<template>
  <div class="news-upload-page">
    <div class="page-header">
      <el-page-header @back="$router.push('/home')" title="返回首页">
        <template #content>
          <span class="header-title">
            <el-icon><Upload /></el-icon> 上传新闻
          </span>
        </template>
      </el-page-header>
    </div>

    <div class="upload-form">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        label-position="top"
        size="large"
      >
        <el-row :gutter="24">
          <el-col :span="16">
            <el-form-item label="新闻标题" prop="title">
              <el-input
                v-model="form.title"
                placeholder="请输入新闻标题"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="所属分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" class="full-width">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="新闻摘要" prop="summary">
          <el-input
            v-model="form.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入新闻摘要..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="封面图片URL" prop="coverImage">
          <el-input v-model="form.coverImage" placeholder="请输入封面图片URL（选填）">
            <template #prefix>
              <el-icon><Picture /></el-icon>
            </template>
          </el-input>
          <div v-if="form.coverImage" class="cover-preview">
            <el-image
              :src="form.coverImage"
              fit="cover"
              class="preview-image"
              :preview-src-list="[form.coverImage]"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><Picture /></el-icon>
                  <span>图片加载失败</span>
                </div>
              </template>
            </el-image>
          </div>
        </el-form-item>

        <el-form-item label="新闻正文" prop="content" class="editor-item">
          <div class="editor-wrapper">
            <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" mode="default" class="editor-toolbar" />
            <Editor :defaultConfig="editorConfig" mode="default" v-model="form.content" @onCreated="handleCreated" class="editor-body" />
          </div>
        </el-form-item>

        <el-form-item class="form-actions">
          <el-button type="primary" :loading="submitting" @click="handleSubmit" :icon="Upload">
            发布新闻
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button @click="$router.push('/home')">返回首页</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, shallowRef, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { message } from '../utils/message'
import { Upload, Picture } from '@element-plus/icons-vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { createNews } from '../api/news'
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
  title: [
    { required: true, message: '请输入新闻标题', trigger: 'blur' },
    { min: 2, max: 200, message: '标题长度在2-200个字符之间', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  summary: [
    { required: true, message: '请输入新闻摘要', trigger: 'blur' },
    { max: 500, message: '摘要不能超过500个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入新闻正文', trigger: 'blur' }
  ]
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
          message.error('图片上传失败')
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
          message.error('视频上传失败')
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
    message.success('新闻发布成功')
    router.push('/home')
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

const handleReset = () => {
  formRef.value?.resetFields()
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
.news-upload-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-xl);
}

.page-header {
  margin-bottom: var(--space-xl);
}

.page-header :deep(.el-page-header__left) {
  color: var(--text-secondary);
}

.page-header :deep(.el-page-header__content) {
  color: var(--text-primary);
}

.header-title {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  font-family: var(--font-display);
  display: inline-flex;
  border-bottom: 2px solid var(--accent-sage);
  padding-bottom: 4px;
}

.upload-form {
  background: var(--bg-elevated);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  padding: var(--space-2xl);
}

.upload-form :deep(.el-form-item__label) {
  color: var(--text-primary);
  font-weight: 500;
  padding-bottom: var(--space-xs);
}

.upload-form :deep(.el-input__wrapper),
.upload-form :deep(.el-textarea__inner),
.upload-form :deep(.el-select .el-input__wrapper) {
  border-radius: var(--radius-md) !important;
  box-shadow: 0 0 0 1px var(--border-light) inset !important;
  background: var(--bg-secondary) !important;
}

.upload-form :deep(.el-input__wrapper:hover),
.upload-form :deep(.el-textarea__inner:hover),
.upload-form :deep(.el-select .el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--accent-sage) inset !important;
}

.upload-form :deep(.el-input__wrapper.is-focus),
.upload-form :deep(.el-textarea__inner:focus),
.upload-form :deep(.el-select .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px var(--accent-sage) inset !important;
}

.full-width {
  width: 100%;
}

.editor-wrapper {
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  overflow: hidden;
  background: var(--bg-elevated);
}

.editor-toolbar {
  border-bottom: 1px solid var(--border-light);
  background: var(--bg-elevated);
}

.editor-body {
  height: 500px;
  overflow-y: hidden;
}

.cover-preview {
  margin-top: var(--space-md);
}

.preview-image {
  width: 100%;
  max-height: 200px;
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 160px;
  background: var(--bg-secondary);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  color: var(--text-muted);
  gap: var(--space-sm);
  font-size: 14px;
}

.form-actions {
  margin-top: var(--space-lg);
  padding-top: var(--space-xl);
  border-top: 1px solid var(--border-light);
}

.form-actions :deep(.el-button--primary) {
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
  border-radius: var(--radius-full);
  padding: var(--space-sm) var(--space-lg);
  font-weight: 500;
  transition: all 0.3s ease;
}

.form-actions :deep(.el-button--primary:hover) {
  opacity: 0.9;
}

.form-actions :deep(.el-button:not(.el-button--primary)) {
  border: 1px solid var(--text-primary);
  background: transparent;
  border-radius: var(--radius-full);
  color: var(--text-primary);
  padding: var(--space-sm) var(--space-lg);
  transition: all 0.3s ease;
}

.form-actions :deep(.el-button:not(.el-button--primary):hover) {
  background: var(--text-primary);
  color: var(--text-inverse);
}

@media (max-width: 768px) {
  .news-upload-page {
    padding: var(--space-md);
  }

  .upload-form {
    padding: var(--space-lg);
  }
}
</style>
