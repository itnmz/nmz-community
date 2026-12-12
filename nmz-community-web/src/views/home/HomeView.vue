<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import AppHeader from '@/components/home/AppHeader.vue'
import LeftSidebar from '@/components/home/LeftSidebar.vue'
import PostCard from '@/components/home/PostCard.vue'
import RightSidebar from '@/components/home/RightSidebar.vue'
import {
  favoritePost,
  fetchPosts,
  likePost,
  unfavoritePost,
  unlikePost
} from '@/api/post'
import { fetchCategories, fetchFollowedCategories } from '@/api/category'
import { fetchSidebar } from '@/api/home'
import { followUser, unfollowUser } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type { Category, FeedPost, HomeSidebarVO } from '@/types/api'

const PAGE_SIZE = 10

const userStore = useUserStore()

const searchInput = ref('')
const appliedKeyword = ref('')
const selectedCategory = ref<Category | null>(null)

const categories = ref<Category[]>([])
const followedCategories = ref<Category[]>([])

const sidebar = ref<HomeSidebarVO | null>(null)
const sidebarLoading = ref(true)

const posts = ref<FeedPost[]>([])
const page = ref(1)
const total = ref(0)
const hasMore = ref(false)
const feedLoading = ref(true)
const feedLoadingMore = ref(false)

let feedRequestId = 0

const currentUserId = computed(() => userStore.userInfo?.id)

const feedTitle = computed(() => {
  if (selectedCategory.value) return selectedCategory.value.name
  if (appliedKeyword.value) return `搜索：${appliedKeyword.value}`
  return '首页'
})

const feedSubtitle = computed(() => {
  if (selectedCategory.value) return '该社区的帖子'
  if (appliedKeyword.value) return `共 ${total.value} 条搜索结果`
  return '最新发布与推荐'
})

const emptyText = computed(() => {
  if (appliedKeyword.value) return `没有找到与“${appliedKeyword.value}”相关的帖子`
  if (selectedCategory.value) return '这个社区还没有帖子'
  return '还没有帖子'
})

async function loadCategories() {
  try {
    const [all, followed] = await Promise.all([
      fetchCategories(),
      fetchFollowedCategories()
    ])
    categories.value = all.data
    followedCategories.value = followed.data
  } catch {
    // 401 等错误由 axios 拦截器统一提示
  }
}

async function loadSidebar() {
  sidebarLoading.value = true
  try {
    // 公告组件自己做 1 条一页的翻页，接口固定返回最多 3 条
    const res = await fetchSidebar()
    sidebar.value = res.data
  } catch {
    // 错误由拦截器统一提示
  } finally {
    sidebarLoading.value = false
  }
}

async function loadFeed(reset: boolean) {
  if (!reset && (feedLoadingMore.value || !hasMore.value)) return

  const requestId = ++feedRequestId
  const targetPage = reset ? 1 : page.value + 1

  if (reset) {
    feedLoading.value = true
    feedLoadingMore.value = false
  } else {
    feedLoadingMore.value = true
  }

  try {
    const res = await fetchPosts({
      tab: selectedCategory.value ? 'category' : 'recommend',
      categoryId: selectedCategory.value?.id,
      keyword: appliedKeyword.value || undefined,
      page: targetPage,
      pageSize: PAGE_SIZE
    })

    // 快速切换分类/搜索时，只接受最后一次请求的结果
    if (requestId !== feedRequestId) return

    const records = res.data.records as FeedPost[]
    posts.value = reset ? records : [...posts.value, ...records]
    page.value = targetPage
    total.value = res.data.total
    hasMore.value = res.data.hasMore
  } catch {
    // 错误由拦截器统一提示
  } finally {
    if (requestId === feedRequestId) {
      feedLoading.value = false
      feedLoadingMore.value = false
    }
  }
}

function handleSearch() {
  appliedKeyword.value = searchInput.value.trim()
  loadFeed(true)
}

function clearSearch() {
  searchInput.value = ''
  appliedKeyword.value = ''
  loadFeed(true)
}

function handleSelectHome() {
  selectedCategory.value = null
  appliedKeyword.value = ''
  searchInput.value = ''
  loadFeed(true)
}

function handleSelectCategory(category: Category) {
  selectedCategory.value = category
  appliedKeyword.value = ''
  searchInput.value = ''
  loadFeed(true)
}

async function handleLike(post: FeedPost) {
  if (post.likeLoading) return
  post.likeLoading = true
  try {
    const res = post.liked ? await unlikePost(post.id) : await likePost(post.id)
    post.liked = res.data.liked
    post.likeCount = res.data.likeCount
  } catch {
    // 错误由拦截器统一提示
  } finally {
    post.likeLoading = false
  }
}

async function handleFavorite(post: FeedPost) {
  if (post.favoriteLoading) return
  post.favoriteLoading = true
  try {
    const res = post.favorited
      ? await unfavoritePost(post.id)
      : await favoritePost(post.id)
    post.favorited = res.data.favorited
    post.favoriteCount = res.data.favoriteCount
  } catch {
    // 错误由拦截器统一提示
  } finally {
    post.favoriteLoading = false
  }
}

async function handleFollow(post: FeedPost) {
  const authorId = post.author?.id
  if (!authorId || authorId === 0 || post.followLoading) return

  post.followLoading = true
  try {
    const res = post.followed
      ? await unfollowUser(authorId)
      : await followUser(authorId)
    post.followed = res.data.followed
    ElMessage.success(res.data.followed ? '已关注作者' : '已取消关注')
  } catch {
    // 错误由拦截器统一提示
  } finally {
    post.followLoading = false
  }
}

function handleOpenPost(post: FeedPost) {
  ElMessage.info(`《${post.title}》详情页正在开发中`)
}

function handlePublish() {
  ElMessage.info('发布功能正在开发中')
}

onMounted(async () => {
  await Promise.all([loadCategories(), loadSidebar(), loadFeed(true)])
})
</script>

<template>
  <div class="home-page">
    <AppHeader
      v-model:keyword="searchInput"
      @search="handleSearch"
      @publish="handlePublish"
    />

    <div class="home-body">
      <LeftSidebar
        :categories="categories"
        :followed-categories="followedCategories"
        :active-category-id="selectedCategory?.id ?? null"
        @select-home="handleSelectHome"
        @select-category="handleSelectCategory"
      />

      <main class="feed-column">
        <div class="feed-heading">
          <div>
            <h1>{{ feedTitle }}</h1>
            <p>{{ feedSubtitle }}</p>
          </div>
          <button
            v-if="appliedKeyword"
            class="clear-btn"
            type="button"
            @click="clearSearch"
          >
            清除搜索
          </button>
        </div>

        <div v-if="feedLoading" class="feed-skeleton">
          <div v-for="item in 3" :key="item" class="skeleton-card">
            <el-skeleton :rows="4" animated />
          </div>
        </div>

        <template v-else>
          <div v-if="posts.length" class="post-list">
            <PostCard
              v-for="post in posts"
              :key="post.id"
              :post="post"
              :current-user-id="currentUserId"
              @open="handleOpenPost"
              @like="handleLike"
              @favorite="handleFavorite"
              @follow="handleFollow"
            />
          </div>

          <el-empty
            v-else
            :description="emptyText"
            :image-size="120"
          />

          <div v-if="hasMore" class="load-more">
            <el-button :loading="feedLoadingMore" @click="loadFeed(false)">
              加载更多
            </el-button>
          </div>
          <p v-else-if="posts.length" class="feed-end">已经到底啦</p>
        </template>
      </main>

      <RightSidebar
        :sidebar="sidebar"
        :loading="sidebarLoading"
      />
    </div>
  </div>
</template>

<style scoped lang="scss">
.home-page {
  min-height: 100%;
  background: #f5f6f8;
}

.home-body {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr) 320px;
  gap: 20px;
  align-items: start;
  width: 100%;
  padding: 18px 20px 56px;
  margin: 0;
}

.feed-column {
  min-width: 0;
}

.feed-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 16px;
}

.feed-heading h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  color: #111827;
  letter-spacing: -0.5px;
}

.feed-heading p {
  margin: 6px 0 0;
  font-size: 14px;
  color: #8b929e;
}

.clear-btn {
  padding: 6px 12px;
  font-size: 12px;
  color: #5b47f5;
  cursor: pointer;
  background: #eef0ff;
  border: none;
  border-radius: 999px;
}

.clear-btn:hover {
  background: #e2e5ff;
}

.feed-skeleton {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  padding: 24px 26px;
  background: #fff;
  border: 1px solid #eceef2;
  border-radius: 18px;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.load-more {
  display: flex;
  justify-content: center;
  padding: 20px 0 4px;
}

.load-more :deep(.el-button) {
  min-width: 150px;
  height: 42px;
  color: #5b47f5;
  background: #fff;
  border-color: #dfe3ff;
  border-radius: 999px;
}

.load-more :deep(.el-button:hover) {
  background: #eef0ff;
  border-color: #c9d0ff;
}

.feed-end {
  padding: 22px 0 4px;
  margin: 0;
  font-size: 13px;
  color: #b0b6c0;
  text-align: center;
}

@media (max-width: 1100px) {
  .home-body {
    grid-template-columns: 220px minmax(0, 1fr);
  }

  :deep(.right-sidebar) {
    display: none;
  }
}

@media (max-width: 820px) {
  .home-body {
    display: block;
    padding: 16px 16px 40px;
  }

  :deep(.left-sidebar) {
    width: auto;
    margin-bottom: 16px;
  }
}
</style>
