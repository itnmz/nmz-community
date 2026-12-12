<script setup lang="ts">
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { ArrowDown, Plus, Search } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import UserAvatar from '@/components/common/UserAvatar.vue'
import { useUserStore } from '@/stores/user'

const keyword = defineModel<string>('keyword', { default: '' })

const emit = defineEmits<{
  search: []
  publish: []
}>()

const router = useRouter()
const userStore = useUserStore()

function handleCommand(command: string) {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.replace({ name: 'login' })
    return
  }
  if (command === 'profile') {
    ElMessage.info('个人主页正在开发中')
  }
}
</script>

<template>
  <header class="app-header">
    <div class="header-inner">
      <router-link class="brand" to="/home">
        <img class="brand-logo" src="/images/nmz-logo.jpg" alt="nmz 社区" />
        <span class="brand-text">nmz 社区</span>
      </router-link>

      <div class="header-search">
        <el-input
          v-model="keyword"
          placeholder="搜索帖子..."
          clearable
          @keyup.enter="emit('search')"
          @clear="emit('search')"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <div class="header-actions">
        <el-button class="publish-btn" type="primary" @click="emit('publish')">
          <el-icon><Plus /></el-icon>
          <span>发布</span>
        </el-button>

        <el-dropdown trigger="click" @command="handleCommand">
          <button class="user-trigger" type="button">
            <UserAvatar
              :src="userStore.userInfo?.avatar"
              :name="userStore.nickname"
              :size="36"
            />
            <span class="user-name">{{ userStore.nickname }}</span>
            <el-icon class="user-arrow"><ArrowDown /></el-icon>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人主页</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </header>
</template>

<style scoped lang="scss">
.app-header {
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgb(255 255 255 / 92%);
  border-bottom: 1px solid #e9ebef;
  backdrop-filter: blur(12px);
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 28px;
  width: 100%;
  height: 68px;
  padding: 0 20px;
}

.brand {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 10px;
  color: #111827;
  text-decoration: none;

  &:hover {
    text-decoration: none;
  }
}

.brand-logo {
  width: 42px;
  height: 42px;
  object-fit: cover;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgb(91 71 245 / 18%);
}

.brand-text {
  font-size: 19px;
  font-weight: 700;
  letter-spacing: -0.2px;
}

.header-search {
  flex: 1 1 auto;
  max-width: 540px;

  :deep(.el-input__wrapper) {
    height: 42px;
    padding: 0 15px;
    background: #f4f5f7;
    border-radius: 999px;
    box-shadow: none;
    transition: background 0.2s, box-shadow 0.2s;
  }

  :deep(.el-input__wrapper:hover) {
    background: #eef0f3;
  }

  :deep(.el-input__wrapper.is-focus) {
    background: #fff;
    box-shadow: 0 0 0 1.5px #5b47f5 inset;
  }

  :deep(.el-input__inner) {
    font-size: 14px;
  }
}

.header-actions {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 16px;
  margin-left: auto;
}

.publish-btn.el-button {
  height: 42px;
  padding: 0 20px;
  font-weight: 600;
  background: linear-gradient(90deg, #5b47f5, #7c6cf7);
  border: none;
  border-radius: 999px;
  box-shadow: 0 8px 18px rgb(91 71 245 / 22%);

  &:hover {
    filter: brightness(1.06);
  }
}

.user-trigger {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  padding: 4px 8px 4px 4px;
  cursor: pointer;
  background: transparent;
  border: none;
  border-radius: 999px;
  transition: background 0.2s;
}

.user-trigger:hover {
  background: #f4f5f7;
}

.user-name {
  max-width: 120px;
  overflow: hidden;
  font-size: 15px;
  font-weight: 500;
  color: #374151;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-arrow {
  font-size: 12px;
  color: #9ca3af;
}

@media (max-width: 900px) {
  .header-inner {
    gap: 16px;
    padding: 0 16px;
  }

  .brand-text,
  .user-name {
    display: none;
  }
}

@media (max-width: 620px) {
  .header-search {
    max-width: none;
  }

  .publish-btn.el-button {
    padding: 0 12px;
  }
}
</style>
