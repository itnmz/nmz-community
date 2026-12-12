<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    src?: string
    name?: string
    size?: number
  }>(),
  {
    src: '',
    name: '',
    size: 36
  }
)

const initial = computed(() => (props.name || '?').trim().slice(0, 1).toUpperCase())

const background = computed(() => {
  const colors = [
    '#5b47f5',
    '#7c6cf7',
    '#3b82f6',
    '#0ea5e9',
    '#14b8a6',
    '#f59e0b',
    '#ef4444',
    '#ec4899'
  ]
  const text = props.name || 'nmz'
  let hash = 0
  for (let index = 0; index < text.length; index += 1) {
    hash = (hash * 31 + text.charCodeAt(index)) % 9973
  }
  return colors[hash % colors.length]
})
</script>

<template>
  <el-avatar
    class="nmz-avatar"
    :size="size"
    :src="src || undefined"
    :style="{ background }"
  >
    {{ initial }}
  </el-avatar>
</template>

<style scoped>
.nmz-avatar {
  flex: 0 0 auto;
  font-weight: 600;
  color: #fff;
}
</style>
