import request from '@/utils/request'
import type { FollowVO } from '@/types/api'

/** 关注作者 */
export function followUser(userId: number) {
  return request.post<FollowVO>(`/nmz/v1/users/${userId}/follow`)
}

/** 取消关注作者 */
export function unfollowUser(userId: number) {
  return request.delete<FollowVO>(`/nmz/v1/users/${userId}/follow`)
}
