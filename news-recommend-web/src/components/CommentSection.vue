<template>
  <div class="comment-section">
    <div class="comment-header">
      <h3>评论区 <span class="comment-count">({{ totalCount }})</span></h3>
    </div>

    <!-- 评论输入框 -->
    <div class="comment-input-wrapper">
      <el-avatar :size="40" :src="currentUserAvatar" icon="User" />
      <div class="input-area">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          :placeholder="replyTo ? `回复 ${replyToNickname}:` : '发表你的评论...'"
          maxlength="500"
          show-word-limit
        />
        <div class="input-actions">
          <el-button v-if="replyTo" @click="cancelReply">取消回复</el-button>
          <el-button type="primary" :loading="submitting" @click="submitComment">
            {{ replyTo ? '回复' : '发表评论' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list">
      <div v-if="loading" class="loading-wrapper">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="comments.length === 0" class="empty-wrapper">
        <el-empty description="暂无评论，快来抢沙发吧~" />
      </div>

      <div v-else>
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-main">
            <el-avatar :size="40" :src="getAvatarUrl(comment.avatar)" icon="User" />
            <div class="comment-content">
              <div class="comment-header-row">
                <span class="nickname">{{ comment.nickname || '匿名用户' }}</span>
                <span class="time">{{ formatDate(comment.createTime) }}</span>
              </div>
              <div class="comment-text">{{ comment.content }}</div>
              <div class="comment-actions">
                <el-button
                  type="primary"
                  link
                  @click="handleLike(comment)"
                >
                  <svg class="like-icon" :class="{ 'is-liked': comment.isLiked }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/>
                  </svg>
                  {{ comment.likeCount || 0 }}
                </el-button>
                <el-button type="primary" link @click="handleReply(comment)">
                  回复
                </el-button>
                <el-button
                  v-if="comment.userId == currentUserId"
                  type="danger"
                  link
                  @click="handleDelete(comment)"
                >
                  删除
                </el-button>
              </div>
            </div>
          </div>

          <!-- 回复列表 -->
          <div v-if="comment.replies && comment.replies.length > 0" class="replies-wrapper">
            <div
              v-for="reply in comment.replies"
              :key="reply.id"
              class="reply-item"
            >
              <el-avatar :size="32" :src="getAvatarUrl(reply.avatar)" icon="User" />
              <div class="reply-content">
                <div class="reply-header">
                  <span class="nickname">{{ reply.nickname || '匿名用户' }}</span>
                  <span class="time">{{ formatDate(reply.createTime) }}</span>
                </div>
                <div class="reply-text">{{ reply.content }}</div>
                <div class="reply-actions">
                  <el-button
                    type="primary"
                    link
                    @click="handleLike(reply)"
                  >
                    <svg class="like-icon" :class="{ 'is-liked': reply.isLiked }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/>
                    </svg>
                    {{ reply.likeCount || 0 }}
                  </el-button>
                  <el-button
                    v-if="reply.userId == currentUserId"
                    type="danger"
                    link
                    @click="handleDelete(reply)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 30]"
            layout="total, sizes, prev, pager, next"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNewsComments, addComment, deleteComment, likeComment, unlikeComment } from '../api/comment'
import { getAvatarUrl } from '../utils/formatters'
import { useAuthStore } from '../stores/auth'

const props = defineProps({
  newsId: {
    type: String,
    required: true
  }
})

const currentUserId = ref(localStorage.getItem('userId'))
const authStore = useAuthStore()
const currentUserAvatar = computed(() => getAvatarUrl(authStore.avatar))

const comments = ref([])
const total = ref(0)
const totalCount = ref(0)
const loading = ref(false)
const submitting = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const commentContent = ref('')
const replyTo = ref(null)
const replyToNickname = ref('')

const fetchComments = async () => {
  loading.value = true
  try {
    const res = await getNewsComments(
      props.newsId,
      currentUserId.value,
      currentPage.value,
      pageSize.value
    )
    comments.value = res.data.rows || []
    total.value = res.data.total || 0
    totalCount.value = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取评论失败')
  } finally {
    loading.value = false
  }
}

const submitComment = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    return
  }

  const content = commentContent.value.trim()
  if (!content) {
    ElMessage.warning('请输入评论内容')
    return
  }

  submitting.value = true
  try {
    await addComment({
      userId: currentUserId.value,
      newsId: props.newsId,
      parentId: replyTo.value?.id || null,
      content: content
    })

    ElMessage.success(replyTo.value ? '回复成功' : '评论成功')
    commentContent.value = ''
    replyTo.value = null
    replyToNickname.value = ''
    fetchComments()
  } catch (e) {
    // 错误消息已在 request.js 拦截器中显示，此处不再重复显示
    console.error('提交评论失败:', e)
  } finally {
    submitting.value = false
  }
}

const handleReply = (comment) => {
  replyTo.value = comment
  replyToNickname.value = comment.nickname || '匿名用户'
  // 滚动到输入框
  document.querySelector('.comment-input-wrapper')?.scrollIntoView({ behavior: 'smooth' })
}

const cancelReply = () => {
  replyTo.value = null
  replyToNickname.value = ''
}

const handleLike = async (comment) => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    if (comment.isLiked) {
      await unlikeComment({
        commentId: comment.id,
        userId: currentUserId.value
      })
      comment.likeCount = Math.max(0, (comment.likeCount || 0) - 1)
      comment.isLiked = false
    } else {
      await likeComment({
        commentId: comment.id,
        userId: currentUserId.value
      })
      comment.likeCount = (comment.likeCount || 0) + 1
      comment.isLiked = true
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleDelete = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteComment(comment.id, currentUserId.value)
    ElMessage.success('删除成功')
    fetchComments()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchComments()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchComments()
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

onMounted(() => {
  fetchComments()
})
</script>

<style scoped>
.comment-section {
  margin-top: 40px;
  padding: 32px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
}

.comment-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-light);
}

.comment-header h3 {
  margin: 0;
  font-family: var(--font-display);
  font-size: 22px;
  color: var(--text-primary);
  font-weight: 600;
}

.comment-count {
  color: var(--text-muted);
  font-size: 16px;
  font-weight: 400;
  margin-left: 8px;
}

.comment-input-wrapper {
  display: flex;
  gap: 16px;
  margin-bottom: 32px;
  padding: 20px;
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
  transition: box-shadow var(--transition-fast);
}

.comment-input-wrapper:focus-within {
  box-shadow: 0 0 0 3px var(--accent-soft);
}

.input-area {
  flex: 1;
}

.input-area :deep(.el-textarea__inner) {
  background: var(--bg-elevated);
  border-color: var(--border-light);
  border-radius: var(--radius-md);
  color: var(--text-primary);
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
  resize: vertical;
}

.input-area :deep(.el-textarea__inner:focus) {
  border-color: var(--accent-soft);
  box-shadow: 0 0 0 3px var(--accent-soft);
}

.input-area :deep(.el-input__count) {
  color: var(--text-muted);
  background: transparent;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 12px;
}

.input-actions :deep(.el-button) {
  border-radius: var(--radius-md);
  font-weight: 600;
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.input-actions :deep(.el-button--primary) {
  background: linear-gradient(135deg, var(--accent-primary), var(--accent-light));
  border: none;
}

.input-actions :deep(.el-button:hover) {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.comment-list {
  min-height: 200px;
}

.comment-item {
  padding: 24px 0;
  border-bottom: 1px solid var(--border-light);
  transition: background var(--transition-fast);
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-main {
  display: flex;
  gap: 16px;
}

.comment-content {
  flex: 1;
}

.comment-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.nickname {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 15px;
}

.time {
  color: var(--text-muted);
  font-size: 13px;
}

.comment-text {
  color: var(--text-secondary);
  line-height: 1.7;
  margin-bottom: 12px;
  word-break: break-all;
  font-size: 15px;
}

.comment-actions {
  display: flex;
  gap: 16px;
}

.comment-actions :deep(.el-button) {
  color: var(--text-muted);
  font-weight: 500;
  transition: color var(--transition-fast);
}

.comment-actions :deep(.el-button:hover) {
  color: var(--accent-primary);
}

.like-icon {
  width: 16px;
  height: 16px;
  vertical-align: middle;
  margin-right: 4px;
  fill: none;
  stroke: var(--text-muted);
  transition: all var(--transition-fast);
}

.like-icon.is-liked {
  fill: var(--accent-primary);
  stroke: var(--accent-primary);
}

.replies-wrapper {
  margin-top: 16px;
  margin-left: 56px;
  padding: 16px 20px;
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
}

.reply-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-light);
  transition: background var(--transition-fast);
}

.reply-item:last-child {
  border-bottom: none;
}

.reply-content {
  flex: 1;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.reply-text {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
  word-break: break-all;
}

.reply-actions {
  display: flex;
  gap: 12px;
  margin-top: 6px;
}

.reply-actions :deep(.el-button) {
  color: var(--text-muted);
  font-weight: 500;
  transition: color var(--transition-fast);
}

.reply-actions :deep(.el-button:hover) {
  color: var(--accent-primary);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--border-light);
}

.pagination-wrapper :deep(.el-pagination) {
  --el-pagination-button-color: var(--text-secondary);
  --el-pagination-hover-color: var(--accent-primary);
}

.loading-wrapper,
.empty-wrapper {
  padding: 40px 0;
}

@media (max-width: 768px) {
  .comment-section {
    padding: 20px;
    margin-top: 24px;
  }

  .comment-input-wrapper {
    flex-direction: column;
    padding: 16px;
  }

  .replies-wrapper {
    margin-left: 0;
  }

  .comment-header-row,
  .reply-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
}
</style>
