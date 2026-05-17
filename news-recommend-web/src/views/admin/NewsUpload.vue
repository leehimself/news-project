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
import { ElMessage } from 'element-plus'
import { Upload, Picture } from '@element-plus/icons-vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { createNews } from '../../api/admin'
import { getCategoryList } from '../../api/category'
import request from '../../utils/request'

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
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.upload-form {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.full-width {
  width: 100%;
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

.cover-preview {
  margin-top: 12px;
}

.preview-image {
  width: 100%;
  max-height: 200px;
  border-radius: 8px;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 160px;
  background: #f5f7fa;
  border-radius: 8px;
  color: #c0c4cc;
  gap: 8px;
  font-size: 14px;
}

.form-actions {
  margin-top: 10px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .upload-form {
    padding: 20px;
  }
}
</style>
