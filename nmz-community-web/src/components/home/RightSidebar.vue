<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { ArrowLeft, ArrowRight, Close } from '@element-plus/icons-vue'
import { formatCount, formatDateCN } from '@/utils/format'
import type { Announcement, HomeSidebarVO, Topic } from '@/types/api'

const props = defineProps<{
  sidebar: HomeSidebarVO | null
  loading: boolean
}>()

const announcements = computed(() => props.sidebar?.announcements ?? [])
const currentIndex = ref(0)
const currentAnnouncement = computed(
  () => announcements.value[currentIndex.value] ?? null
)
const canPrev = computed(() => currentIndex.value > 0)
const canNext = computed(() => currentIndex.value < announcements.value.length - 1)

const selectedAll = ref<Announcement | null>(null)

watch(announcements, (list) => {
  const lastIndex = Math.max(0, list.length - 1)
  if (currentIndex.value > lastIndex) {
    currentIndex.value = lastIndex
  }
  if (
    !selectedAll.value ||
    !list.some((item) => item.id === selectedAll.value?.id)
  ) {
    selectedAll.value = list[0] ?? null
  }
})

function prevAnnouncement() {
  if (canPrev.value) currentIndex.value -= 1
}

function nextAnnouncement() {
  if (canNext.value) currentIndex.value += 1
}

const detailVisible = ref(false)
const allVisible = ref(false)
const selectedAnnouncement = ref<Announcement | null>(null)

function openCurrentAnnouncement() {
  if (!currentAnnouncement.value) return
  selectedAnnouncement.value = currentAnnouncement.value
  detailVisible.value = true
}

function openAllAnnouncements() {
  selectedAll.value = currentAnnouncement.value ?? announcements.value[0] ?? null
  allVisible.value = true
}

function selectAllAnnouncement(item: Announcement) {
  selectedAll.value = item
}

const topicDialogVisible = ref(false)
const selectedTopic = ref<Topic | null>(null)

function openTopic(topic: Topic) {
  selectedTopic.value = topic
  topicDialogVisible.value = true
}
</script>

<template>
  <aside class="right-sidebar">
    <section class="side-card">
      <div class="side-head announcement-head">
        <h3>公告</h3>

        <div v-if="announcements.length" class="announcement-tools">
          <button
            class="page-btn"
            type="button"
            :disabled="!canPrev"
            title="上一条"
            @click="prevAnnouncement"
          >
            <el-icon><ArrowLeft /></el-icon>
          </button>
          <span class="page-count">{{ currentIndex + 1 }}/{{ announcements.length }}</span>
          <button
            class="page-btn"
            type="button"
            :disabled="!canNext"
            title="下一条"
            @click="nextAnnouncement"
          >
            <el-icon><ArrowRight /></el-icon>
          </button>
          <button class="all-btn" type="button" @click="openAllAnnouncements">
            全部公告
            <el-icon><ArrowRight /></el-icon>
          </button>
        </div>
      </div>

      <el-skeleton v-if="loading" :rows="4" animated />

      <div
        v-else-if="currentAnnouncement"
        class="announcement-main"
        role="button"
        tabindex="0"
        title="点击查看全文"
        @click="openCurrentAnnouncement"
        @keyup.enter="openCurrentAnnouncement"
      >
        <p class="announcement-date">
          {{ formatDateCN(currentAnnouncement.publishTime) }}
        </p>
        <h4 class="announcement-title">{{ currentAnnouncement.title }}</h4>
        <p class="announcement-content">{{ currentAnnouncement.content }}</p>
      </div>

      <p v-else class="side-empty">暂无公告</p>
    </section>

    <section class="side-card">
      <div class="side-head">
        <h3>热门话题</h3>
      </div>

      <el-skeleton v-if="loading" :rows="2" animated />

      <ul v-else-if="sidebar?.hotTopics?.length" class="topic-list">
        <li
          v-for="(topic, index) in sidebar.hotTopics"
          :key="topic.id"
          class="topic-item"
          role="button"
          tabindex="0"
          @click="openTopic(topic)"
          @keyup.enter="openTopic(topic)"
        >
          <span class="topic-rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
          <span class="topic-name">#{{ topic.name }}#</span>
          <span class="topic-heat">{{ formatCount(topic.heat) }}</span>
        </li>
      </ul>

      <p v-else class="side-empty">暂无话题</p>
    </section>

    <el-dialog
      v-model="detailVisible"
      width="650px"
      align-center
      :show-close="false"
      append-to-body
      modal-class="announcement-detail-overlay"
      class="announcement-detail-dialog"
    >
      <button
        class="dialog-close-x"
        type="button"
        aria-label="关闭"
        @click="detailVisible = false"
      >
        <el-icon><Close /></el-icon>
      </button>

      <template v-if="selectedAnnouncement">
        <h2 class="dialog-title">{{ selectedAnnouncement.title }}</h2>
        <p class="dialog-date">{{ formatDateCN(selectedAnnouncement.publishTime) }}</p>
        <div class="dialog-content">{{ selectedAnnouncement.content }}</div>
      </template>

      <template #footer>
        <div class="dialog-footer">
          <el-button class="dialog-close-btn" round @click="detailVisible = false">
            关闭
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="allVisible"
      width="760px"
      align-center
      :show-close="false"
      append-to-body
      modal-class="all-announcement-overlay"
      class="all-announcement-dialog"
    >
      <button
        class="all-close-x"
        type="button"
        aria-label="关闭"
        @click="allVisible = false"
      >
        <el-icon><Close /></el-icon>
      </button>

      <div class="all-modal">
        <h2 class="all-modal-header">公告</h2>

        <div class="all-modal-body">
          <aside class="all-list-pane">
            <button
              v-for="item in announcements"
              :key="item.id"
              class="all-list-item"
              :class="{ active: selectedAll?.id === item.id }"
              type="button"
              @click="selectAllAnnouncement(item)"
            >
              <span class="all-item-title">{{ item.title }}</span>
              <span class="all-item-date">{{ formatDateCN(item.publishTime) }}</span>
              <span class="all-item-dot"></span>
            </button>

            <p v-if="!announcements.length" class="side-empty">暂无公告</p>
          </aside>

          <section class="all-detail-pane">
            <template v-if="selectedAll">
              <h2 class="all-detail-title">{{ selectedAll.title }}</h2>
              <p class="all-detail-date">{{ formatDateCN(selectedAll.publishTime) }}</p>
              <div class="all-detail-content">{{ selectedAll.content }}</div>
            </template>

            <p v-else class="side-empty">暂无公告</p>
          </section>
        </div>

        <footer class="all-modal-footer">
          <el-button class="all-know-btn" round @click="allVisible = false">
            知道了
          </el-button>
        </footer>
      </div>
    </el-dialog>

    <el-dialog
      v-model="topicDialogVisible"
      title="话题详情"
      width="min(440px, 92vw)"
      append-to-body
    >
      <template v-if="selectedTopic">
        <h4 class="topic-dialog-title">#{{ selectedTopic.name }}#</h4>
        <p class="topic-dialog-desc">
          {{ selectedTopic.description || '暂无话题描述' }}
        </p>
        <div class="topic-dialog-meta">
          热度 {{ formatCount(selectedTopic.heat) }}
        </div>
      </template>
    </el-dialog>
  </aside>
</template>

<style scoped lang="scss">
.right-sidebar {
  position: sticky;
  top: 86px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.side-card {
  padding: 20px;
  background: #fff;
  border: 1px solid #eceef2;
  border-radius: 16px;
  box-shadow: 0 6px 24px rgb(17 24 39 / 4%);
}

.side-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.side-head h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #1f2329;
}

.announcement-head {
  gap: 8px;
}

.announcement-tools {
  display: flex;
  flex: 0 0 auto;
  gap: 4px;
  align-items: center;
}

.page-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  padding: 0;
  font-size: 12px;
  color: #6b7280;
  cursor: pointer;
  background: transparent;
  border: none;
  border-radius: 6px;
}

.page-btn:hover:not(:disabled) {
  color: #5b47f5;
  background: #f4f5ff;
}

.page-btn:disabled {
  color: #d1d5db;
  cursor: default;
}

.page-count {
  min-width: 28px;
  font-size: 12px;
  color: #9ca3af;
  text-align: center;
}

.all-btn {
  display: inline-flex;
  gap: 1px;
  align-items: center;
  padding: 0;
  margin-left: 4px;
  font-size: 12px;
  color: #5b47f5;
  cursor: pointer;
  background: transparent;
  border: none;
}

.all-btn:hover {
  color: #4b3fe4;
}

.announcement-main {
  padding-top: 2px;
  cursor: pointer;
}

.announcement-main:hover .announcement-title {
  color: #4b3fe4;
}

.announcement-date {
  margin: 0 0 7px;
  font-size: 12px;
  color: #9ca3af;
}

.announcement-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 700;
  line-height: 1.55;
  color: #1f2329;
  transition: color 0.2s;
}

.announcement-content {
  display: -webkit-box;
  margin: 0;
  overflow: hidden;
  font-size: 13px;
  line-height: 1.8;
  color: #5b6470;
  white-space: pre-line;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 6;
}

.topic-list {
  padding: 0;
  margin: 0;
  list-style: none;
}

.topic-item {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 10px 0;
  cursor: pointer;
  border-top: 1px solid #f4f5f7;
}

.topic-item:first-child {
  padding-top: 0;
  border-top: none;
}

.topic-item:hover .topic-name {
  color: #5b47f5;
}

.topic-rank {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  font-size: 12px;
  font-weight: 700;
  color: #9ca3af;
  background: #f4f5f7;
  border-radius: 6px;
}

.topic-rank.top {
  color: #fff;
  background: linear-gradient(135deg, #f59e0b, #f97316);
}

.topic-name {
  flex: 1;
  overflow: hidden;
  font-size: 14px;
  color: #4b5563;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}

.topic-heat {
  flex: 0 0 auto;
  font-size: 12px;
  color: #b0b6c0;
}

.side-empty {
  padding: 10px 0;
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}

.topic-dialog-title {
  margin: 0 0 10px;
  font-size: 20px;
  color: #111827;
}

.topic-dialog-desc {
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: #5b6470;
}

.topic-dialog-meta {
  margin-top: 16px;
  font-size: 12px;
  color: #9ca3af;
}

:global(.announcement-detail-overlay) {
  background-color: rgb(17 24 39 / 25%);
  backdrop-filter: blur(2px);
}

:global(.announcement-detail-dialog .el-dialog) {
  position: relative;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  width: 650px;
  max-width: 90vw;
  max-height: 85vh;
  padding: 40px 46px 26px;
  overflow: hidden;
  border-radius: 32px;
  box-shadow: 0 28px 80px rgb(17 24 39 / 22%);
}

:global(.announcement-detail-dialog .el-dialog__header) {
  display: none;
}

:global(.announcement-detail-dialog .el-dialog__body) {
  flex: 1;
  min-height: 0;
  padding: 0;
  overflow-y: auto;
}

:global(.announcement-detail-dialog .el-dialog__footer) {
  padding: 22px 46px 0;
  margin: 28px -46px 0;
  border-top: 1px dashed #e3e5e9;
}

:global(.announcement-detail-dialog .dialog-close-x) {
  position: absolute;
  top: 20px;
  right: 20px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  padding: 0;
  font-size: 16px;
  color: #6b7280;
  cursor: pointer;
  background: #fff;
  border: none;
  border-radius: 50%;
  box-shadow: 0 4px 14px rgb(17 24 39 / 14%);
  transition: background 0.2s, color 0.2s;
}

:global(.announcement-detail-dialog .dialog-close-x:hover) {
  color: #111827;
  background: #f5f6f8;
}

:global(.announcement-detail-dialog .dialog-title) {
  padding-right: 48px;
  margin: 0 0 14px;
  font-size: 27px;
  font-weight: 700;
  line-height: 1.4;
  color: #111827;
}

:global(.announcement-detail-dialog .dialog-date) {
  margin: 0 0 30px;
  font-size: 14px;
  color: #9ca3af;
}

:global(.announcement-detail-dialog .dialog-content) {
  margin: 0;
  font-size: 16px;
  line-height: 1.95;
  color: #374151;
  white-space: pre-line;
}

:global(.announcement-detail-dialog .dialog-footer) {
  display: flex;
  justify-content: flex-end;
}

:global(.announcement-detail-dialog .dialog-close-btn.el-button) {
  height: 44px;
  padding: 0 28px;
  font-size: 14px;
  color: #374151;
  background: #f2f3f5;
  border: none;
  border-radius: 999px;
  box-shadow: 0 6px 18px rgb(17 24 39 / 14%);
}

:global(.announcement-detail-dialog .dialog-close-btn.el-button:hover) {
  color: #111827;
  background: #e9ebef;
}

:global(.all-announcement-overlay) {
  background-color: rgb(17 24 39 / 25%);
  backdrop-filter: blur(2px);
}

:global(.all-announcement-dialog .el-dialog) {
  position: relative;
  box-sizing: border-box;
  width: 760px;
  height: 766px;
  max-width: calc(100vw - 32px);
  max-height: calc(100vh - 32px);
  padding: 0;
  overflow: hidden;
  border-radius: 32px;
  box-shadow: 0 28px 80px rgb(17 24 39 / 22%);
}

:global(.all-announcement-dialog .el-dialog__header) {
  display: none;
}

:global(.all-announcement-dialog .el-dialog__body) {
  height: 100%;
  padding: 0;
  overflow: hidden;
}

:global(.all-announcement-dialog .all-modal) {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

:global(.all-announcement-dialog .all-modal-header) {
  flex: 0 0 auto;
  padding: 30px 32px 18px;
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #111827;
}

:global(.all-announcement-dialog .all-close-x) {
  position: absolute;
  top: 20px;
  right: 20px;
  z-index: 2;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  padding: 0;
  font-size: 18px;
  color: #6b7280;
  cursor: pointer;
  background: #f4f5f7;
  border: none;
  border-radius: 50%;
  box-shadow: 0 6px 18px rgb(17 24 39 / 16%);
}

:global(.all-announcement-dialog .all-close-x:hover) {
  color: #111827;
  background: #e9ebef;
}

:global(.all-announcement-dialog .all-modal-body) {
  display: grid;
  flex: 1;
  grid-template-columns: 330px minmax(0, 1fr);
  min-height: 0;
  padding: 0 32px;
}

:global(.all-announcement-dialog .all-list-pane) {
  padding: 8px 24px 20px 0;
  overflow-y: auto;
  border-right: 1px solid #eef0f3;
}

:global(.all-announcement-dialog .all-list-item) {
  position: relative;
  display: block;
  width: 100%;
  padding: 14px 34px 14px 16px;
  margin-bottom: 10px;
  font-family: inherit;
  text-align: left;
  cursor: pointer;
  background: transparent;
  border: none;
  border-radius: 12px;
  transition: background 0.2s;
}

:global(.all-announcement-dialog .all-list-item:hover) {
  background: #f7f8fa;
}

:global(.all-announcement-dialog .all-list-item.active) {
  background: #f3f4f6;
}

:global(.all-announcement-dialog .all-item-title) {
  display: -webkit-box;
  overflow: hidden;
  font-size: 14px;
  font-weight: 500;
  line-height: 1.55;
  color: #374151;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

:global(.all-announcement-dialog .all-list-item.active .all-item-title) {
  font-weight: 600;
  color: #111827;
}

:global(.all-announcement-dialog .all-item-date) {
  display: block;
  margin-top: 8px;
  font-size: 12px;
  color: #9ca3af;
}

:global(.all-announcement-dialog .all-item-dot) {
  position: absolute;
  top: 18px;
  right: 14px;
  width: 8px;
  height: 8px;
  background: #2f6fed;
  border-radius: 50%;
  box-shadow: 0 0 0 3px rgb(47 111 237 / 10%);
}

:global(.all-announcement-dialog .all-detail-pane) {
  padding: 8px 8px 24px 36px;
  overflow-y: auto;
}

:global(.all-announcement-dialog .all-detail-title) {
  margin: 0 0 12px;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.45;
  color: #111827;
}

:global(.all-announcement-dialog .all-detail-date) {
  margin: 0 0 30px;
  font-size: 13px;
  color: #9ca3af;
}

:global(.all-announcement-dialog .all-detail-content) {
  margin: 0;
  font-size: 16px;
  line-height: 1.95;
  color: #374151;
  white-space: pre-line;
}

:global(.all-announcement-dialog .all-modal-footer) {
  display: flex;
  flex: 0 0 auto;
  justify-content: flex-end;
  padding: 18px 32px 24px;
  border-top: 1px solid #f0f1f4;
}

:global(.all-announcement-dialog .all-know-btn.el-button) {
  height: 44px;
  padding: 0 28px;
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  background: #2f6fed;
  border: none;
  border-radius: 999px;
  box-shadow: 0 8px 20px rgb(17 24 39 / 18%);
}

:global(.all-announcement-dialog .all-know-btn.el-button:hover) {
  background: #1f5ed6;
}

@media (max-width: 900px) {
  :global(.all-announcement-dialog .all-modal-body) {
    grid-template-columns: 250px minmax(0, 1fr);
  }
}

@media (max-width: 820px) {
  .right-sidebar {
    position: static;
  }
}
</style>
