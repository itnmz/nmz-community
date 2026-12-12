package com.itnmz.community.service;

import com.itnmz.community.model.vo.HomeSidebarVO;

public interface IHomeService {

    /** 首页右侧信息栏：默认收起，公告只返回 1 条 + 热门话题 */
    HomeSidebarVO getSidebar();

    /** expanded=true：公告展开为 3 条；false：只返回 1 条 */
    HomeSidebarVO getSidebar(boolean expanded);
}
