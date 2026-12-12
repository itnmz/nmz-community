import request from '@/utils/request'
import type { FavoriteVO, LikeVO, PageVO, PostCardVO } from '@/types/api'

export interface PostFeedParams {
  tab?: 'recommend' | 'category'
  keyword?: string
  categoryId?: number
  page?: number
  pageSize?: number
}

/** 首页帖子流（推荐 / 分类 / 搜索） */
export function fetchPosts(params: PostFeedParams) {
  return request.get<PageVO<PostCardVO>>('/nmz/v1/posts', { ...params })
}

/** 点赞 */
export function likePost(postId: number) {
  return request.post<LikeVO>(`/nmz/v1/posts/${postId}/like`)
}

/** 取消点赞 */
export function unlikePost(postId: number) {
  return request.delete<LikeVO>(`/nmz/v1/posts/${postId}/like`)
}

/** 收藏 */
export function favoritePost(postId: number) {
  return request.post<FavoriteVO>(`/nmz/v1/posts/${postId}/favorite`)
}

/** 取消收藏 */
export function unfavoritePost(postId: number) {
  return request.delete<FavoriteVO>(`/nmz/v1/posts/${postId}/favorite`)
}
