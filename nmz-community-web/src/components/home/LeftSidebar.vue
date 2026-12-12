<script setup lang="ts">
import { House } from '@element-plus/icons-vue'
import { isImageUrl } from '@/utils/format'
import type { Category } from '@/types/api'

defineProps<{
  categories: Category[]
  followedCategories: Category[]
  activeCategoryId: number | null
}>()

const emit = defineEmits<{
  selectHome: []
  selectCategory: [category: Category]
}>()

function iconText(category: Category) {
  return category.icon || category.name.slice(0, 1)
}
</script>

<template>
  <aside class="left-sidebar">
    <div class="nav-card">
      <button
        class="home-item"
        :class="{ active: activeCategoryId === null }"
        type="button"
        @click="emit('selectHome')"
      >
        <span class="home-icon">
          <el-icon><House /></el-icon>
        </span>
        <span>首页</span>
      </button>

      <section class="nav-section">
        <h3 class="section-title">我关注的社区</h3>

        <div v-if="followedCategories.length" class="community-list">
          <div
            v-for="category in followedCategories"
            :key="category.id"
            class="community-item"
            :class="{ active: category.id === activeCategoryId }"
            role="button"
            tabindex="0"
            @click="emit('selectCategory', category)"
            @keyup.enter="emit('selectCategory', category)"
          >
            <span class="community-icon">
              <img v-if="isImageUrl(category.icon)" :src="category.icon" alt="" />
              <span v-else>{{ iconText(category) }}</span>
            </span>
            <span class="community-name">{{ category.name }}</span>
          </div>
        </div>

        <p v-else class="empty-tip">暂无关注的社区</p>
      </section>

      <section class="nav-section">
        <h3 class="section-title">社区分类</h3>

        <div v-if="categories.length" class="community-list">
          <div
            v-for="category in categories"
            :key="category.id"
            class="community-item"
            :class="{ active: category.id === activeCategoryId }"
            role="button"
            tabindex="0"
            @click="emit('selectCategory', category)"
            @keyup.enter="emit('selectCategory', category)"
          >
            <span class="community-icon">
              <img v-if="isImageUrl(category.icon)" :src="category.icon" alt="" />
              <span v-else>{{ iconText(category) }}</span>
            </span>
            <span class="community-name">{{ category.name }}</span>
          </div>
        </div>

        <p v-else class="empty-tip">暂无社区</p>
      </section>
    </div>
  </aside>
</template>

<style scoped lang="scss">
.left-sidebar {
  position: sticky;
  top: 86px;
}

.nav-card {
  padding: 12px;
  background: #fff;
  border: 1px solid #eceef2;
  border-radius: 16px;
  box-shadow: 0 6px 24px rgb(17 24 39 / 4%);
}

.home-item {
  display: flex;
  gap: 11px;
  align-items: center;
  width: 100%;
  height: 48px;
  padding: 0 11px;
  font-size: 15px;
  font-weight: 600;
  color: #374151;
  cursor: pointer;
  background: transparent;
  border: none;
  border-radius: 11px;
  transition: background 0.2s, color 0.2s;
}

.home-item:hover {
  color: #5b47f5;
  background: #f4f5ff;
}

.home-item.active {
  color: #5b47f5;
  background: #eef0ff;
}

.home-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  color: #fff;
  background: linear-gradient(135deg, #5b47f5, #7c6cf7);
  border-radius: 9px;
}

.nav-section {
  padding: 18px 4px 4px;
  margin-top: 12px;
  border-top: 1px solid #f0f1f4;
}

.section-title {
  padding: 0 9px;
  margin: 0 0 8px;
  font-size: 14px;
  font-weight: 600;
  color: #848691;
  letter-spacing: 0.2px;
}

.community-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.community-item {
  display: flex;
  gap: 11px;
  align-items: center;
  height: 46px;
  padding: 0 9px;
  cursor: pointer;
  border-radius: 11px;
  transition: background 0.2s, color 0.2s;
}

.community-item:hover {
  background: #f7f8fa;
}

.community-item.active {
  color: #5b47f5;
  background: #eef0ff;
}

.community-icon {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  overflow: hidden;
  font-size: 16px;
  line-height: 1;
  background: #f1f2f6;
  border-radius: 9px;
}

.community-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.community-name {
  flex: 1;
  overflow: hidden;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.community-item.active .community-name {
  color: #5b47f5;
}

.empty-tip {
  padding: 4px 9px 8px;
  margin: 0;
  font-size: 12px;
  line-height: 1.7;
  color: #9ca3af;
}

@media (max-width: 820px) {
  .left-sidebar {
    position: static;
  }

  .community-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  }
}
</style>
