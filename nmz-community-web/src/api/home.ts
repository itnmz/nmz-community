import request from '@/utils/request'
import type { HomeSidebarVO } from '@/types/api'

/**
 * 右侧栏数据。
 *
 * 公告固定返回最多 3 条，由前端公告组件自己做 1 条一页的翻页；
 * 热门话题最多 10 条。
 */
export function fetchSidebar() {
  return request.get<HomeSidebarVO>('/nmz/v1/home/sidebar')
}
