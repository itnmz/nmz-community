<script setup lang="ts">
import { computed } from 'vue'
import {
  CaretTop,
  ChatDotRound,
  Loading,
  Star,
  StarFilled,
  View
} from '@element-plus/icons-vue'
import UserAvatar from '@/components/common/UserAvatar.vue'
import { formatCount, formatRelativeTime } from '@/utils/format'
import type { FeedPost } from '@/types/api'

const props = defineProps<{
  post: FeedPost
  currentUserId?: number
}>()

const emit = defineEmits<{
  open: [post: FeedPost]
  like: [post: FeedPost]
  favorite: [post: FeedPost]
  follow: [post: FeedPost]
}>()

const canFollow = computed(() => {
  const authorId = props.post.author?.id
  return Boolean(authorId && authorId !== 0 && authorId !== props.currentUserId)
})

const authorName = computed(() => props.post.author?.nickname || '已注销用户')
</script>

<template>
  <article
    class="post-card"
    role="button"
    tabindex="0"
    @click="emit('open', post)"
    @keyup.enter="emit('open', post)"
  >
    <header class="post-head">
      <UserAvatar :src="post.author?.avatar" :name="authorName" :size="44" />

      <div class="author-meta">
        <div class="author-line">
          <span class="author-name">{{ authorName }}</span>
          <el-button
            v-if="canFollow"
            class="follow-btn"
            link
            :loading="post.followLoading"
            @click.stop="emit('follow', post)"
          >
            {{ post.followed ? '已关注' : '+ 关注' }}
          </el-button>
        </div>
        <div class="post-sub">
          <span>{{ formatRelativeTime(post.createTime) }}</span>
          <span class="dot">·</span>
          <span class="category-tag">{{ post.categoryName }}</span>
        </div>
      </div>
    </header>

    <h2 class="post-title">{{ post.title }}</h2>
    <p v-if="post.summary" class="post-summary">{{ post.summary }}</p>

    <footer class="post-actions">
      <button
        class="action-btn"
        :class="{ active: post.liked }"
        type="button"
        :disabled="post.likeLoading"
        @click.stop="emit('like', post)"
      >
        <el-icon v-if="post.likeLoading" class="is-loading"><Loading /></el-icon>
        <el-icon v-else><CaretTop /></el-icon>
        <span>{{ formatCount(post.likeCount) }}</span>
      </button>

      <button
        class="action-btn"
        type="button"
        @click.stop="emit('open', post)"
      >
        <el-icon><ChatDotRound /></el-icon>
        <span>{{ formatCount(post.commentCount) }}</span>
      </button>

      <button
        class="action-btn favorite"
        :class="{ active: post.favorited }"
        type="button"
        :disabled="post.favoriteLoading"
        @click.stop="emit('favorite', post)"
      >
        <el-icon v-if="post.favoriteLoading" class="is-loading"><Loading /></el-icon>
        <el-icon v-else>
          <StarFilled v-if="post.favorited" />
          <Star v-else />
        </el-icon>
        <span>{{ formatCount(post.favoriteCount) }}</span>
      </button>

      <span class="views">
        <el-icon><View /></el-icon>
        {{ formatCount(post.viewCount) }}
      </span>
    </footer>
  </article>
</template>

<style scoped lang="scss">
.post-card {
  padding: 24px 26px 18px;
  cursor: pointer;
  background: #fff;
  border: 1px solid #eceef2;
  border-radius: 18px;
  box-shadow: 0 6px 24px rgb(17 24 39 / 3%);
  transition: box-shadow 0.2s, border-color 0.2s, transform 0.2s;
}

.post-card:hover {
  border-color: #e3e6ee;
  box-shadow: 0 12px 30px rgb(17 24 39 / 7%);
  transform: translateY(-1px);
}

.post-card:focus-visible {
  outline: 2px solid #5b47f5;
  outline-offset: 2px;
}

.post-head {
  display: flex;
  gap: 12px;
  align-items: center;
}

.author-meta {
  min-width: 0;
}

.author-line {
  display: flex;
  gap: 8px;
  align-items: center;
}

.author-name {
  max-width: 240px;
  overflow: hidden;
  font-size: 15px;
  font-weight: 600;
  color: #1f2329;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.follow-btn.el-button {
  height: auto;
  padding: 0;
  font-size: 13px;
  font-weight: 600;
  color: #5b47f5;
}

.follow-btn.el-button:hover {
  color: #7c6cf7;
}

.post-sub {
  display: flex;
  gap: 6px;
  align-items: center;
  margin-top: 4px;
  font-size: 13px;
  color: #9ca3af;
}

.dot {
  color: #d1d5db;
}

.category-tag {
  padding: 1px 8px;
  font-size: 12px;
  color: #5b47f5;
  background: #eef0ff;
  border-radius: 999px;
}

.post-title {
  margin: 15px 0 7px;
  font-size: 21px;
  font-weight: 700;
  line-height: 1.45;
  color: #111827;
  letter-spacing: -0.2px;
}

.post-card:hover .post-title {
  color: #4b3fe4;
}

.post-summary {
  display: -webkit-box;
  margin: 0 0 16px;
  overflow: hidden;
  font-size: 15px;
  line-height: 1.8;
  color: #5b6470;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}

.post-actions {
  display: flex;
  gap: 20px;
  align-items: center;
  padding-top: 14px;
  border-top: 1px solid #f2f3f6;
}

.action-btn {
  display: inline-flex;
  gap: 5px;
  align-items: center;
  padding: 5px 9px;
  font-size: 13px;
  color: #8b929e;
  cursor: pointer;
  background: transparent;
  border: none;
  border-radius: 8px;
  transition: color 0.2s, background 0.2s;
}

.action-btn:hover:not(:disabled) {
  color: #5b47f5;
  background: #f4f5ff;
}

.action-btn.active {
  color: #5b47f5;
}

.action-btn.favorite.active {
  color: #f59e0b;
}

.action-btn:disabled {
  cursor: default;
  opacity: 0.7;
}

.action-btn :deep(.el-icon) {
  font-size: 16px;
}

.views {
  display: inline-flex;
  gap: 4px;
  align-items: center;
  margin-left: auto;
  font-size: 13px;
  color: #b0b6c0;
}

.views :deep(.el-icon) {
  font-size: 15px;
}

.is-loading {
  animation: rotating 1.2s linear infinite;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }
}
</style>
