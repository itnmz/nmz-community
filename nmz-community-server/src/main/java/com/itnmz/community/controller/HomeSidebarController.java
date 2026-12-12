package com.itnmz.community.controller;

import com.itnmz.community.common.result.Result;
import com.itnmz.community.model.vo.HomeSidebarVO;
import com.itnmz.community.service.IHomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页右侧信息栏。
 */
@RestController
@RequestMapping("/nmz/v1/home")
@RequiredArgsConstructor
public class HomeSidebarController {

    private final IHomeService homeService;

    /**
     * 一次返回侧边栏（公告 + 热门话题），减少首页请求数。
     *
     * 公告组件由前端做 1 条一页的翻页，这里固定返回最多 3 条，
     * 不再根据 expanded 参数返回 1 条，避免旧前端缓存把公告压成一条。
     */
    @GetMapping("/sidebar")
    public Result<HomeSidebarVO> sidebar() {
        return Result.ok(homeService.getSidebar(true));
    }
}
