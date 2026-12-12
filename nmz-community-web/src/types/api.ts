/** 后端统一返回体，与 Java 端的 Result<T> 一一对应 */
export interface Result<T = unknown> {
  code: number
  message: string
  data: T
}

/** 后端 UserVO，注意不含 password 字段 */
export interface UserVO {
  id: number
  phone: string
  nickname: string
  avatar: string
  role: string
}

/** 登录 / 注册成功后的返回体 */
export interface LoginVO {
  token: string
  userInfo: UserVO
}

/** 登录入参 */
export interface LoginForm {
  phone: string
  password: string
}

/** 注册入参，nickname 选填 */
export interface RegisterForm {
  phone: string
  code: string
  password: string
  nickname?: string
}

/** 通用分页返回体，对应后端 PageVO<T> */
export interface PageVO<T> {
  records: T[]
  total: number
  page: number
  pageSize: number
  hasMore: boolean
}

/** 帖子卡片上的作者信息 */
export interface UserBriefVO {
  id: number
  nickname: string
  avatar: string
}

/** 首页帖子卡片，对应后端 PostCardVO */
export interface PostCardVO {
  id: number
  title: string
  summary: string
  author: UserBriefVO
  categoryId: number
  categoryName: string
  createTime: string
  likeCount: number
  commentCount: number
  favoriteCount: number
  viewCount: number
  liked: boolean
  favorited: boolean
  followed: boolean
}

/** 前端本地使用的帖子状态，额外带按钮 loading */
export interface FeedPost extends PostCardVO {
  likeLoading?: boolean
  favoriteLoading?: boolean
  followLoading?: boolean
}

/** 社区分类 */
export interface Category {
  id: number
  name: string
  icon: string
  description: string
  createTime: string
  updateTime: string
}

/** 社区公告 */
export interface Announcement {
  id: number
  title: string
  content: string
  type: number
  status: number
  sort: number
  publishTime: string
  createTime: string
  updateTime: string
}

/** 热门话题 */
export interface Topic {
  id: number
  name: string
  description: string
  heat: number
  status: number
  createTime: string
  updateTime: string
}

/** 右侧栏聚合数据 */
export interface HomeSidebarVO {
  announcements: Announcement[]
  hotTopics: Topic[]
}

/** 点赞/取消后的状态 */
export interface LikeVO {
  liked: boolean
  likeCount: number
}

/** 收藏/取消后的状态 */
export interface FavoriteVO {
  favorited: boolean
  favoriteCount: number
}

/** 关注/取关后的状态 */
export interface FollowVO {
  followed: boolean
}
