# 杂志主编辑风全站重设计 — 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:dispatching-parallel-agents for independent batches, superpowers:subagent-driven-development for sequential tasks.

**Goal:** 彻底消除AI模板感，将新闻推荐系统改造为具有杂志主编辑风格的数字出版物体验。

**Architecture:** 基于现有 Vue 3 + Vite + Element Plus 架构，通过新增装饰组件库、重构页面布局、丰富内容层次三个层面实现。所有新组件独立可复用，页面改造渐进式进行。

**Tech Stack:** Vue 3.4, Vite 4.5, Element Plus, GSAP, 纯 SVG/CSS 图表

---

## File Structure

### 新增组件（13个）
| 文件 | 职责 |
|---|---|
| `src/components/WavyDivider.vue` | 手绘波浪线 SVG 分隔符 |
| `src/components/PostStamp.vue` | 邮戳式日期展示 |
| `src/components/StickyNote.vue` | 便签纸容器（可旋转、带胶带） |
| `src/components/TagCloud.vue` | 标签云（衬线斜体、随机旋转） |
| `src/components/ReadingProgress.vue` | 文章阅读进度条 |
| `src/components/AuthorCard.vue` | 作者信息卡片 |
| `src/components/DailyBriefing.vue` | 顶部每日简报滚动条 |
| `src/components/CategoryQuickEntry.vue` | 分类快速入口卡片 |
| `src/components/EditorPick.vue` | 编辑精选（大图+图钉装饰） |
| `src/components/EditorNote.vue` | 编辑寄语（衬线斜体便签纸） |
| `src/components/StatCard.vue` | 数据统计展示卡片 |
| `src/components/Timeline.vue` | 时间线布局容器 |
| `src/components/BreadcrumbNav.vue` | 面包屑导航 |

### 修改页面（12个）
| 文件 | 改造范围 |
|---|---|
| `src/views/Home.vue` | 杂志封面式重构：简报条+头条非对称+分类入口+编辑精选+标签云+瀑布流+编辑寄语 |
| `src/views/NewsDetail.vue` | 杂志内页式重构：面包屑+邮戳日期+作者卡+阅读进度+引用块+对话式评论 |
| `src/views/Search.vue` | 搜索历史+筛选栏+结果统计+时间线结果+热搜榜 |
| `src/views/Profile.vue` | 仪表盘式重构：数据概览+阅读时间线+收藏夹+成就徽章 |
| `src/views/Login.vue` | 真实图片背景+米白纸质纹理+杂志排版元素 |
| `src/views/Register.vue` | 同上 |
| `src/views/Categories.vue` | 栏目封面+子分类入口+热门标签 |
| `src/views/Category.vue` | 时间线式文章列表 |
| `src/views/Favorites.vue` | 收藏夹管理界面 |
| `src/views/Admin.vue` | 数据概览卡片+时间线样式 |
| `src/views/admin/NewsManagement.vue` | 视觉层次优化 |
| `src/views/admin/UserManagement.vue` | 视觉层次优化 |

### 修改现有组件（3个）
| 文件 | 改造范围 |
|---|---|
| `src/components/NavBar.vue` | 添加每日简报入口 |
| `src/components/NewsCard.vue` | 不规则圆角+颗粒滤镜 |
| `src/components/CommentSection.vue` | 对话式布局 |

### 设计系统文件（3个）
| 文件 | 改造范围 |
|---|---|
| `src/styles/design-system.css` | 添加形状变量、纹理工具类、装饰动画 |
| `src/index.html` | 确认字体链接完整 |
| `src/App.vue` | 全局阅读进度条容器 |

---

## Task Batches

### Batch 1: 设计系统升级 + 核心装饰组件
**Goal:** 搭建杂志风的基础设计语言

#### Task 1.1: 升级 design-system.css
**Files:**
- Modify: `src/styles/design-system.css`

- [ ] **Step 1: 添加形状变量和纹理工具类**

在文件末尾追加：
```css
/* === Editorial Shapes === */
--radius-editorial: 20px 28px 24px 22px;
--radius-tape: 2px 4px 3px 2px;
--clip-diagonal: polygon(0 0, 100% 0, 98% 100%, 0 100%);

/* === Grain Filter === */
.grain-filter {
  position: relative;
  filter: contrast(105%) saturate(95%);
}
.grain-filter::after {
  content: '';
  position: absolute; inset: 0;
  opacity: 0.035;
  pointer-events: none;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 200 200' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.8' numOctaves='3' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23noise)'/%3E%3C/svg%3E");
}

/* === Sticky Note === */
.sticky-note {
  background: #FFFEF0;
  padding: 20px 24px;
  box-shadow: 2px 3px 10px rgba(0,0,0,0.06);
  position: relative;
}
.sticky-note::before {
  content: '';
  position: absolute;
  top: -10px; left: 30%;
  width: 80px; height: 24px;
  background: rgba(255,255,255,0.5);
  transform: rotate(-3deg);
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
.sticky-note:nth-child(even) { transform: rotate(0.8deg); }
.sticky-note:nth-child(odd) { transform: rotate(-0.5deg); }

/* === Push Pin === */
.push-pin {
  position: absolute;
  top: 12px; left: 12px;
  width: 14px; height: 14px;
  border-radius: 50%;
  background: radial-gradient(circle at 30% 30%, #D4957A, #C27B66);
  box-shadow: 1px 2px 4px rgba(0,0,0,0.2);
  z-index: 5;
}

/* === Serif Italic Decorative === */
.serif-italic-decor {
  font-family: var(--font-display);
  font-style: italic;
  letter-spacing: 0.02em;
}

/* === Wavy Divider === */
.wavy-divider {
  width: 100%;
  height: 12px;
  color: var(--border-medium);
}

/* === Reading Progress Bar === */
.reading-progress-bar {
  position: fixed;
  top: 0; left: 0;
  height: 3px;
  background: linear-gradient(90deg, #8C9A84, #C27B66);
  z-index: 1000;
  transition: width 0.1s linear;
}

/* === Random Rotation for Tags === */
.tag-rotate-1 { transform: rotate(-1.5deg); }
.tag-rotate-2 { transform: rotate(1.2deg); }
.tag-rotate-3 { transform: rotate(-0.8deg); }
.tag-rotate-4 { transform: rotate(1.5deg); }
```

- [ ] **Step 2: 提交**
```bash
git add src/styles/design-system.css
git commit -m "design(system): editorial shapes, grain filter, sticky note, push pin, serif italic utilities"
```

#### Task 1.2: WavyDivider.vue
**Files:**
- Create: `src/components/WavyDivider.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <svg viewBox="0 0 200 12" class="wavy-divider" :style="{ color: color }">
    <path 
      d="M0,6 Q25,0 50,6 T100,6 T150,6 T200,6" 
      fill="none" 
      stroke="currentColor" 
      stroke-width="1.5"
      stroke-linecap="round"
    />
  </svg>
</template>

<script setup>
defineProps({
  color: { type: String, default: 'currentColor' }
})
</script>

<style scoped>
.wavy-divider {
  width: 100%;
  height: 12px;
  display: block;
}
</style>
```

#### Task 1.3: PostStamp.vue
**Files:**
- Create: `src/components/PostStamp.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="post-stamp">
    <div class="stamp-inner">
      <span class="stamp-date">{{ formattedDate }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  date: { type: [String, Date], required: true }
})

const formattedDate = computed(() => {
  const d = new Date(props.date)
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
})
</script>

<style scoped>
.post-stamp {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  border: 2px dashed var(--border-medium);
  background: var(--bg-primary);
}
.stamp-inner {
  text-align: center;
}
.stamp-date {
  font-family: var(--font-display);
  font-style: italic;
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.2;
}
</style>
```

#### Task 1.4: StickyNote.vue
**Files:**
- Create: `src/components/StickyNote.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="sticky-note" :class="[`rotate-${rotation}`]">
    <div class="tape"></div>
    <div class="note-content">
      <slot />
    </div>
  </div>
</template>

<script setup>
defineProps({
  rotation: { type: Number, default: 1, validator: v => [1, 2, 3, 4].includes(v) }
})
</script>

<style scoped>
.sticky-note {
  background: #FFFEF0;
  padding: 24px 28px;
  position: relative;
  box-shadow: 2px 3px 12px rgba(0,0,0,0.06);
}
.tape {
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%) rotate(-2deg);
  width: 90px;
  height: 22px;
  background: rgba(255,255,255,0.55);
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
.rotate-1 { transform: rotate(-0.5deg); }
.rotate-2 { transform: rotate(0.8deg); }
.rotate-3 { transform: rotate(-1.2deg); }
.rotate-4 { transform: rotate(0.5deg); }
.note-content {
  font-family: var(--font-display);
  font-style: italic;
  color: var(--text-secondary);
  line-height: 1.7;
}
</style>
```

#### Task 1.5: TagCloud.vue
**Files:**
- Create: `src/components/TagCloud.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="tag-cloud">
    <span
      v-for="(tag, index) in tags"
      :key="tag"
      class="tag-item"
      :class="`rotate-${(index % 4) + 1}`"
      @click="$emit('click', tag)"
    >
      {{ tag }}
    </span>
  </div>
</template>

<script setup>
defineProps({
  tags: { type: Array, required: true }
})
defineEmits(['click'])
</script>

<style scoped>
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 8px;
}
.tag-item {
  font-family: var(--font-display);
  font-style: italic;
  font-size: 14px;
  padding: 6px 16px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  cursor: pointer;
  transition: all 0.25s ease;
  color: var(--text-secondary);
}
.tag-item:hover {
  background: var(--bg-secondary);
  border-color: var(--accent-terracotta);
  color: var(--accent-terracotta);
  transform: scale(1.05) rotate(0deg) !important;
}
.rotate-1 { transform: rotate(-1.5deg); }
.rotate-2 { transform: rotate(1.2deg); }
.rotate-3 { transform: rotate(-0.8deg); }
.rotate-4 { transform: rotate(1.5deg); }
</style>
```

#### Task 1.6: ReadingProgress.vue
**Files:**
- Create: `src/components/ReadingProgress.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="reading-progress-bar" :style="{ width: progress + '%' }"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const progress = ref(0)
let rafId = null

const updateProgress = () => {
  const scrollTop = window.scrollY || document.documentElement.scrollTop
  const docHeight = document.documentElement.scrollHeight - document.documentElement.clientHeight
  progress.value = docHeight > 0 ? (scrollTop / docHeight) * 100 : 0
  rafId = requestAnimationFrame(updateProgress)
}

onMounted(() => { rafId = requestAnimationFrame(updateProgress) })
onUnmounted(() => { if (rafId) cancelAnimationFrame(rafId) })
</script>

<style scoped>
.reading-progress-bar {
  position: fixed;
  top: 0; left: 0;
  height: 3px;
  background: linear-gradient(90deg, #8C9A84, #C27B66);
  z-index: 1000;
  transition: width 0.1s linear;
}
</style>
```

#### Task 1.7: BreadcrumbNav.vue
**Files:**
- Create: `src/components/BreadcrumbNav.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <nav class="breadcrumb">
    <span
      v-for="(item, index) in items"
      :key="index"
      class="breadcrumb-item"
    >
      <a v-if="item.to" @click="$router.push(item.to)">{{ item.label }}</a>
      <span v-else class="current">{{ item.label }}</span>
      <span v-if="index < items.length - 1" class="separator">/</span>
    </span>
  </nav>
</template>

<script setup>
defineProps({
  items: { type: Array, required: true }
})
</script>

<style scoped>
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 16px;
}
.breadcrumb-item a {
  cursor: pointer;
  transition: color 0.2s;
}
.breadcrumb-item a:hover {
  color: var(--accent-terracotta);
}
.breadcrumb-item .current {
  color: var(--text-primary);
  font-weight: 500;
}
.separator {
  margin: 0 4px;
  opacity: 0.4;
}
</style>
```

#### Task 1.8: 提交 Batch 1
```bash
git add src/components/WavyDivider.vue src/components/PostStamp.vue src/components/StickyNote.vue src/components/TagCloud.vue src/components/ReadingProgress.vue src/components/BreadcrumbNav.vue
git commit -m "feat(components): core editorial decoration components — wave, stamp, sticky note, tag cloud, reading progress, breadcrumb"
```

---

### Batch 2: 内容组件 + 首页重构
**Goal:** 首页杂志封面式改造

#### Task 2.1: DailyBriefing.vue
**Files:**
- Create: `src/components/DailyBriefing.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="daily-briefing" v-if="items.length">
    <div class="briefing-label">今日简报</div>
    <div class="briefing-ticker">
      <div class="ticker-track" :style="trackStyle">
        <span v-for="(item, i) in doubledItems" :key="i" class="ticker-item">
          <span class="dot"></span>
          {{ item }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  items: { type: Array, default: () => [] }
})

const doubledItems = computed(() => [...props.items, ...props.items])
const trackStyle = computed(() => ({
  animationDuration: `${props.items.length * 6}s`
}))
</script>

<style scoped>
.daily-briefing {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 24px;
  background: var(--text-primary);
  color: var(--text-inverse);
  margin-bottom: 32px;
  border-radius: var(--radius-md);
}
.briefing-label {
  font-family: var(--font-display);
  font-style: italic;
  font-size: 14px;
  white-space: nowrap;
  padding-right: 16px;
  border-right: 1px solid rgba(255,255,255,0.2);
}
.briefing-ticker {
  overflow: hidden;
  flex: 1;
  mask-image: linear-gradient(90deg, transparent, black 10%, black 90%, transparent);
}
.ticker-track {
  display: flex;
  gap: 32px;
  white-space: nowrap;
  animation: ticker-scroll linear infinite;
}
.ticker-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  opacity: 0.85;
}
.dot {
  width: 4px; height: 4px;
  border-radius: 50%;
  background: var(--accent-terracotta);
  flex-shrink: 0;
}
@keyframes ticker-scroll {
  0% { transform: translateX(0); }
  100% { transform: translateX(-50%); }
}
</style>
```

#### Task 2.2: CategoryQuickEntry.vue
**Files:**
- Create: `src/components/CategoryQuickEntry.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="category-quick-entry" @click="$emit('click', category.id)">
    <div class="cat-image-wrapper">
      <img :src="category.cover || getDefaultCover(category.id)" class="cat-image" />
      <div class="cat-overlay"></div>
    </div>
    <div class="cat-info">
      <span class="cat-name">{{ category.name }}</span>
      <span class="cat-count">{{ category.count || 0 }} 篇</span>
    </div>
  </div>
</template>

<script setup>
import { getDefaultCover } from '../constants/categories'

defineProps({
  category: { type: Object, required: true }
})
defineEmits(['click'])
</script>

<style scoped>
.category-quick-entry {
  cursor: pointer;
  position: relative;
  border-radius: var(--radius-md);
  overflow: hidden;
  aspect-ratio: 16 / 10;
}
.cat-image-wrapper {
  position: relative;
  width: 100%; height: 100%;
}
.cat-image {
  width: 100%; height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}
.category-quick-entry:hover .cat-image {
  transform: scale(1.08);
}
.cat-overlay {
  position: absolute; inset: 0;
  background: linear-gradient(to top, rgba(26,36,32,0.8) 0%, transparent 60%);
}
.cat-info {
  position: absolute;
  bottom: 0; left: 0; right: 0;
  padding: 16px;
  color: white;
}
.cat-name {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  display: block;
}
.cat-count {
  font-size: 12px;
  opacity: 0.7;
}
</style>
```

#### Task 2.3: EditorPick.vue
**Files:**
- Create: `src/components/EditorPick.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="editor-pick" @click="$emit('click', news.id)">
    <div class="push-pin"></div>
    <div class="pick-image-wrapper">
      <img :src="news.coverImage || getDefaultCover(news.id)" class="pick-image" />
    </div>
    <div class="pick-content">
      <span class="pick-label">Editor's Pick</span>
      <h3 class="pick-title">{{ news.title }}</h3>
      <p class="pick-summary">{{ stripHtml(news.summary) }}</p>
    </div>
  </div>
</template>

<script setup>
import { stripHtml } from '../utils/formatters'
import { getDefaultCover } from '../constants/categories'

defineProps({
  news: { type: Object, required: true }
})
defineEmits(['click'])
</script>

<style scoped>
.editor-pick {
  cursor: pointer;
  position: relative;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: transform 0.4s ease, box-shadow 0.4s ease;
}
.editor-pick:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg);
}
.push-pin {
  position: absolute;
  top: 14px; left: 14px;
  width: 14px; height: 14px;
  border-radius: 50%;
  background: radial-gradient(circle at 30% 30%, #D4957A, #C27B66);
  box-shadow: 1px 2px 4px rgba(0,0,0,0.2);
  z-index: 5;
}
.pick-image-wrapper {
  aspect-ratio: 16 / 10;
  overflow: hidden;
}
.pick-image {
  width: 100%; height: 100%;
  object-fit: cover;
  transition: transform 0.7s ease;
}
.editor-pick:hover .pick-image {
  transform: scale(1.06);
}
.pick-content {
  padding: 20px 24px;
}
.pick-label {
  font-family: var(--font-display);
  font-style: italic;
  font-size: 12px;
  color: var(--accent-terracotta);
  letter-spacing: 0.05em;
}
.pick-title {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  margin: 6px 0 10px;
  line-height: 1.4;
  color: var(--text-primary);
}
.pick-summary {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
```

#### Task 2.4: EditorNote.vue
**Files:**
- Create: `src/components/EditorNote.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="editor-note-wrapper">
    <StickyNote :rotation="rotation">
      <div class="editor-note">
        <span class="note-quote">"</span>
        <p class="note-text">{{ text }}</p>
        <span class="note-author">— {{ author }}</span>
      </div>
    </StickyNote>
  </div>
</template>

<script setup>
import StickyNote from './StickyNote.vue'

defineProps({
  text: { type: String, required: true },
  author: { type: String, default: '编辑团队' },
  rotation: { type: Number, default: 1 }
})
</script>

<style scoped>
.editor-note-wrapper {
  max-width: 480px;
  margin: 0 auto;
}
.editor-note {
  position: relative;
}
.note-quote {
  font-family: var(--font-display);
  font-size: 48px;
  line-height: 1;
  color: var(--accent-terracotta);
  opacity: 0.3;
  position: absolute;
  top: -8px; left: -8px;
}
.note-text {
  font-family: var(--font-display);
  font-style: italic;
  font-size: 16px;
  line-height: 1.7;
  color: var(--text-secondary);
  padding-left: 16px;
}
.note-author {
  display: block;
  text-align: right;
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 12px;
  font-family: var(--font-body);
  font-style: normal;
}
</style>
```

#### Task 2.5: 重构 Home.vue
**Files:**
- Modify: `src/views/Home.vue`

**改造内容（分步执行）：**

- [ ] **Step 1: 修改 template 结构**

将现有结构替换为杂志封面式布局：

顶部添加 DailyBriefing（使用头条新闻标题生成简报）。

Hero 区改为左右非对称：左侧 60% 大图，右侧 40% 文字（标题+摘要+邮戳日期+阅读按钮）。

添加分类快速入口横向滚动区（使用 CategoryQuickEntry）。

添加编辑精选区（使用 EditorPick，2x2 网格，带图钉）。

添加热门标签云（使用 TagCloud）。

添加"你可能错过"区（个性化推荐）。

最新资讯改为瀑布流：非对称网格（第一行大图+两小图，第二行三小图）。

底部添加 EditorNote。

- [ ] **Step 2: 添加组件导入**

```js
import DailyBriefing from '../components/DailyBriefing.vue'
import CategoryQuickEntry from '../components/CategoryQuickEntry.vue'
import EditorPick from '../components/EditorPick.vue'
import TagCloud from '../components/TagCloud.vue'
import EditorNote from '../components/EditorNote.vue'
import PostStamp from '../components/PostStamp.vue'
import { getCategories } from '../api/category'
```

- [ ] **Step 3: 添加数据获取**

```js
const categories = ref([])
const hotTags = ref(['人工智能', '新能源', '世界杯', '科技', '财经', '娱乐', 'GPT', '经济'])

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (e) { console.error(e) }
}

const briefingItems = computed(() => {
  return hotNews.value.slice(0, 5).map(n => n.title)
})
```

- [ ] **Step 4: 添加响应式布局样式**

为新的非对称布局添加 @media 查询。

#### Task 2.6: 提交 Batch 2
```bash
git add -A
git commit -m "feat(home): magazine cover layout — briefing, asymmetric hero, categories, editor picks, tag cloud, masonry grid, editor note"
```

---

### Batch 3: 详情页重构
**Goal:** 杂志内页式新闻详情

#### Task 3.1: AuthorCard.vue
**Files:**
- Create: `src/components/AuthorCard.vue`

- [ ] **Step 1: 创建组件**

```vue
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
const isSelf = computed(() => {
  return props.author.id === Number(localStorage.getItem('userId'))
})
</script>

<style scoped>
.author-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
}
.author-avatar {
  border: 2px solid var(--border-medium);
  flex-shrink: 0;
}
.author-info {
  flex: 1;
  min-width: 0;
}
.author-name {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 4px;
  color: var(--text-primary);
}
.author-bio {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0 0 8px;
  line-height: 1.5;
}
.author-stats {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: var(--text-muted);
}
.follow-btn {
  border-radius: var(--radius-full);
  flex-shrink: 0;
}
</style>
```

#### Task 3.2: 重构 NewsDetail.vue
**Files:**
- Modify: `src/views/NewsDetail.vue`

**改造内容：**

- [ ] **Step 1: 添加面包屑导航**

在顶部添加 BreadcrumbNav，路径：首页 > 分类 > 文章标题。

- [ ] **Step 2: 添加邮戳日期**

在标题上方添加 PostStamp 组件展示发布日期。

- [ ] **Step 3: 添加波浪分隔线**

在标题和封面图之间添加 WavyDivider。

- [ ] **Step 4: 重构为 65/35 非对称布局**

左侧 65%：面包屑 + 邮戳 + 标题 + 波浪线 + 封面 + 正文 + 引用块（StickyNote）+ 互动按钮 + 评论。

右侧 35%：作者信息卡（AuthorCard，sticky）+ 分享方式 + 文章标签 + 阅读进度 + 相关阅读。

- [ ] **Step 5: 添加阅读进度条**

在 App.vue 中全局添加 ReadingProgress（仅详情页显示）。

- [ ] **Step 6: 添加引用块样式**

正文中引用内容使用 StickyNote 包裹。

- [ ] **Step 7: 提交**

```bash
git add -A
git commit -m "feat(news-detail): magazine inner page layout — breadcrumb, post stamp, wavy divider, author card, reading progress, sticky note quotes"
```

---

### Batch 4: 搜索页 + 个人中心重构
**Goal:** 丰富内容层次

#### Task 4.1: 重构 Search.vue
**Files:**
- Modify: `src/views/Search.vue`

**改造内容：**

- [ ] **Step 1: 添加搜索历史**

使用 localStorage 存储最近 8 条搜索记录，显示在搜索框下方。

- [ ] **Step 2: 添加筛选栏**

分类筛选（下拉选择）、时间筛选（最近一天/一周/一月/一年）、排序方式（相关度/时间/热度）。

- [ ] **Step 3: 添加结果统计**

"找到 N 条关于'关键词'的结果"。

- [ ] **Step 4: 改为时间线式结果**

使用 Timeline 组件包裹搜索结果，按日期分组，日期分割线用邮戳风格。

- [ ] **Step 5: 添加热搜榜**

右侧固定显示热搜榜 Top 10。

- [ ] **Step 6: 添加无结果页**

"未找到相关内容" + 猜你想搜（基于热搜）+ 热门推荐。

#### Task 4.2: StatCard.vue
**Files:**
- Create: `src/components/StatCard.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="stat-card">
    <div class="stat-icon" :style="{ background: iconBg }">
      <el-icon :size="24"><component :is="icon" /></el-icon>
    </div>
    <div class="stat-info">
      <span class="stat-value">{{ value }}</span>
      <span class="stat-label">{{ label }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, required: true },
  iconBg: { type: String, default: 'var(--accent-sage)' },
  value: { type: [String, Number], required: true },
  label: { type: String, required: true }
})
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}
.stat-icon {
  width: 48px; height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}
.stat-info {
  display: flex;
  flex-direction: column;
}
.stat-value {
  font-family: var(--font-mono);
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.2;
}
.stat-label {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 2px;
}
</style>
```

#### Task 4.3: Timeline.vue
**Files:**
- Create: `src/components/Timeline.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="timeline">
    <div v-for="(group, index) in groupedItems" :key="index" class="timeline-group">
      <div class="timeline-date">
        <PostStamp :date="group.date" />
        <span class="date-text">{{ formatDate(group.date) }}</span>
      </div>
      <div class="timeline-items">
        <slot :items="group.items" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import PostStamp from './PostStamp.vue'

const props = defineProps({
  items: { type: Array, required: true },
  dateField: { type: String, default: 'publishTime' }
})

const groupedItems = computed(() => {
  const groups = {}
  props.items.forEach(item => {
    const date = new Date(item[props.dateField]).toDateString()
    if (!groups[date]) groups[date] = { date: item[props.dateField], items: [] }
    groups[date].items.push(item)
  })
  return Object.values(groups)
})

const formatDate = (date) => {
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
}
</script>

<style scoped>
.timeline-group {
  display: flex;
  gap: 24px;
  margin-bottom: 32px;
}
.timeline-date {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  width: 80px;
  flex-shrink: 0;
  position: sticky;
  top: 100px;
  align-self: flex-start;
}
.date-text {
  font-size: 12px;
  color: var(--text-muted);
  text-align: center;
  writing-mode: vertical-rl;
  letter-spacing: 0.1em;
}
.timeline-items {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
@media (max-width: 768px) {
  .timeline-group {
    flex-direction: column;
    gap: 12px;
  }
  .timeline-date {
    position: static;
    flex-direction: row;
    width: auto;
    align-self: auto;
  }
  .date-text {
    writing-mode: horizontal-tb;
  }
}
</style>
```

#### Task 4.4: BadgeAchievement.vue
**Files:**
- Create: `src/components/BadgeAchievement.vue`

- [ ] **Step 1: 创建组件**

```vue
<template>
  <div class="achievement-badge" :class="{ unlocked: unlocked }">
    <div class="badge-icon">{{ icon }}</div>
    <div class="badge-info">
      <span class="badge-name">{{ name }}</span>
      <span class="badge-desc">{{ desc }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, required: true },
  name: { type: String, required: true },
  desc: { type: String, required: true },
  unlocked: { type: Boolean, default: false }
})
</script>

<style scoped>
.achievement-badge {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  opacity: 0.5;
  transition: all 0.3s ease;
}
.achievement-badge.unlocked {
  opacity: 1;
  background: var(--bg-elevated);
  box-shadow: var(--shadow-sm);
}
.badge-icon {
  font-size: 28px;
  flex-shrink: 0;
}
.badge-info {
  display: flex;
  flex-direction: column;
}
.badge-name {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
}
.badge-desc {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}
</style>
```

#### Task 4.5: 重构 Profile.vue
**Files:**
- Modify: `src/views/Profile.vue`

**改造内容：**

- [ ] **Step 1: 添加数据概览区**

顶部添加 StatCard 三列：本周阅读、累计收藏、发表文章。

- [ ] **Step 2: 添加最近阅读时间线**

使用 Timeline 组件展示最近阅读历史（从 localStorage 或 API 获取）。

- [ ] **Step 3: 添加成就徽章**

展示成就徽章网格（连续阅读7天、阅读100篇、发表首篇等）。

- [ ] **Step 4: 重构收藏夹**

添加收藏夹分类管理（默认收藏夹 + 用户创建）。

- [ ] **Step 5: 提交**

```bash
git add -A
git commit -m "feat(profile+search): dashboard stats, reading timeline, achievements, search filters, hot trends"
```

---

### Batch 5: 登录/注册 + 分类 + 管理页
**Goal:** 统一杂志风格

#### Task 5.1: 重构 Login.vue / Register.vue
**Files:**
- Modify: `src/views/Login.vue`
- Modify: `src/views/Register.vue`

**改造内容：**

- [ ] **Step 1: 替换左侧背景**

将纯色渐变+几何圆圈替换为真实新闻图片背景（使用 unsplash 或本地占位图），添加半透明深色遮罩。

- [ ] **Step 2: 添加杂志排版元素**

左侧添加大号引号装饰、竖排文字"发现世界"、页码标记"01"。

- [ ] **Step 3: 右侧表单纹理**

表单区域添加米白色纸质纹理背景（使用 subtle pattern 或 CSS gradient）。

- [ ] **Step 4: 实时欢迎语**

输入用户名时，在标题区域显示"欢迎回来，xxx"。

#### Task 5.2: 重构 Categories.vue / Category.vue
**Files:**
- Modify: `src/views/Categories.vue`
- Modify: `src/views/Category.vue`

**改造内容：**

- [ ] **Step 1: 分类封面**

Categories.vue 每个分类添加封面图+描述，杂志栏目感。

- [ ] **Step 2: 子分类入口**

横向滚动子分类卡片。

- [ ] **Step 3: 时间线式文章列表**

Category.vue 使用 Timeline 组件展示文章。

#### Task 5.3: 重构 Admin 页面
**Files:**
- Modify: `src/views/Admin.vue`
- Modify: `src/views/admin/NewsManagement.vue`
- Modify: `src/views/admin/UserManagement.vue`

**改造内容：**

- [ ] **Step 1: 数据概览卡片**

Admin.vue 顶部添加 StatCard 四列：今日新增文章、总文章数、总用户数、今日活跃。

- [ ] **Step 2: 视觉层次优化**

管理表格添加斑马纹、悬停高亮、状态标签优化。

- [ ] **Step 3: 提交**

```bash
git add -A
git commit -m "feat(login+categories+admin): editorial styling for auth, category covers, timeline lists, admin dashboard"
```

---

### Batch 6: 现有组件优化 + 全局整合
**Goal:** 细节打磨

#### Task 6.1: NewsCard.vue 优化
**Files:**
- Modify: `src/components/NewsCard.vue`

- [ ] **Step 1: 不规则圆角**

将 `border-radius: var(--radius-lg)` 改为 `border-radius: var(--radius-editorial)`（使用 20px 28px 24px 22px 的不规则圆角）。

- [ ] **Step 2: 添加颗粒滤镜**

为封面图添加 `grain-filter` 类。

#### Task 6.2: CommentSection.vue 优化
**Files:**
- Modify: `src/components/CommentSection.vue`

- [ ] **Step 1: 对话式布局**

左侧用户头像 + 右侧气泡式评论内容，交替排列（类似微信对话）。

#### Task 6.3: App.vue 全局阅读进度
**Files:**
- Modify: `src/App.vue`

- [ ] **Step 1: 条件渲染阅读进度条**

仅在 NewsDetail 页面显示 ReadingProgress。

#### Task 6.4: NavBar.vue 优化
**Files:**
- Modify: `src/components/NavBar.vue`

- [ ] **Step 1: 添加每日简报入口**

在导航栏添加小型"今日简报"按钮。

#### Task 6.5: Favorites.vue 重构
**Files:**
- Modify: `src/views/Favorites.vue`

- [ ] **Step 1: 收藏夹管理**

添加收藏夹分类侧边栏 + 卡片网格布局。

#### Task 6.6: 最终提交
```bash
git add -A
git commit -m "feat(polish): news card grain filter, chat-style comments, reading progress, favorites folders"
```

---

## Integration & Final Verification

- [ ] **Step I1: 完整构建测试**
Run: `npm run build`
Expected: 0 errors

- [ ] **Step I2: 运行单元测试**
Run: `npx vitest run`
Expected: 8 tests passed

- [ ] **Step I3: 开发服务器验证**
Run: `npm run dev`
Verify: 首页杂志布局、详情页非对称布局、搜索时间线、个人中心仪表盘

- [ ] **Step I4: 部署到 Gitee**
```bash
# 复制 dist 到 backend static
git add -A
git commit -m "release: v1.2.0 — editorial magazine redesign"
git push news-project codex/RSS
```

---

## Spec Coverage Check

| 规范要求 | 对应 Task | 状态 |
|---|---|---|
| 不规则圆角 | 6.1 NewsCard | ✅ |
| 颗粒滤镜 | 1.1 design-system.css + 6.1 | ✅ |
| 便签纸+胶带 | 1.4 StickyNote | ✅ |
| 邮戳日期 | 1.3 PostStamp | ✅ |
| 波浪分隔线 | 1.2 WavyDivider | ✅ |
| 图钉装饰 | 1.1 design-system.css + 2.3 EditorPick | ✅ |
| 衬线斜体装饰 | 所有组件使用 font-display italic | ✅ |
| 标签云随机旋转 | 1.5 TagCloud | ✅ |
| 首页杂志封面布局 | 2.5 Home.vue | ✅ |
| 每日简报条 | 2.1 DailyBriefing | ✅ |
| 编辑精选 | 2.3 EditorPick | ✅ |
| 瀑布流最新资讯 | 2.5 Home.vue | ✅ |
| 详情页65/35非对称 | 3.2 NewsDetail.vue | ✅ |
| 作者信息卡 | 3.1 AuthorCard | ✅ |
| 阅读进度条 | 1.6 ReadingProgress + 6.3 App.vue | ✅ |
| 面包屑导航 | 1.7 BreadcrumbNav | ✅ |
| 搜索历史+筛选+时间线 | 4.1 Search.vue + 4.3 Timeline | ✅ |
| 个人中心仪表盘 | 4.4 StatCard + 4.5 Badge + 4.5 Profile | ✅ |
| 登录页真实图片背景 | 5.1 Login.vue | ✅ |
| 分类封面+时间线 | 5.2 Categories/Category.vue | ✅ |
| 管理后台数据概览 | 5.3 Admin.vue + StatCard | ✅ |
| 对话式评论 | 6.2 CommentSection | ✅ |

---

*Plan complete. Ready for execution.*
