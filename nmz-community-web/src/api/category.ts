import request from '@/utils/request'
import type { Category, FollowVO } from '@/types/api'

/** 全部社区（左侧“分类”列表） */
export function fetchCategories() {
  return request.get<Category[]>('/nmz/v1/categories')
}

/** 我关注的社区（左侧“关注的社区”列表） */
export function fetchFollowedCategories() {
  return request.get<Category[]>('/nmz/v1/categories/following')
}

/** 关注社区 */
export function followCategory(categoryId: number) {
  return request.post<FollowVO>(`/nmz/v1/categories/${categoryId}/follow`)
}

/** 取消关注社区 */
export function unfollowCategory(categoryId: number) {
  return request.delete<FollowVO>(`/nmz/v1/categories/${categoryId}/follow`)
}
