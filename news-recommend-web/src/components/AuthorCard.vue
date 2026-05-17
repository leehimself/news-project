<template>
  <div class="author-card">
    <el-avatar :size="64" :src="avatarUrl" class="author-avatar" />
    <div class="author-info">
      <h4 class="author-name">{{ author.name || '匿名作者' }}</h4>
      <p class="author-bio">{{ author.bio || '专注于优质内容创作' }}</p>
      <div class="author-stats">
        <span>{{ author.articleCount || 0 }} 篇文章</span>
        <span>{{ author.followerCount || 0 }} 关注者</span>
      </div>
    </div>
    <el-button v-if="!isSelf" type="primary" size="small" class="follow-btn">
      关注
    </el-button>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { getAvatarUrl } from '../utils/formatters'
const props = defineProps({
  author: { type: Object, default: () => ({}) }
})
const avatarUrl = computed(() => getAvatarUrl(props.author.avatar))
const isSelf = computed(() => props.author.id === Number(localStorage.getItem('userId')))
</script>

<style scoped>
.author-card {
  display: flex; align-items: center; gap: 16px;
  padding: 20px; background: var(--bg-secondary);
  border-radius: var(--radius-lg); border: 1px solid var(--border-light);
}
.author-avatar { border: 2px solid var(--border-medium); flex-shrink: 0; }
.author-info { flex: 1; min-width: 0; }
.author-name { font-family: var(--font-display); font-size: 18px; font-weight: 600; margin: 0 0 4px; color: var(--text-primary); }
.author-bio { font-size: 13px; color: var(--text-secondary); margin: 0 0 8px; line-height: 1.5; }
.author-stats { display: flex; gap: 16px; font-size: 12px; color: var(--text-muted); }
.follow-btn { border-radius: var(--radius-full); flex-shrink: 0; }
</style>
