package com.itnmz.community.controller;

import com.itnmz.community.common.result.Result;
import com.itnmz.community.model.vo.FollowVO;
import com.itnmz.community.service.IFollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户关系接口。首页帖子卡片上的“关注”按钮走这里。
 */
@RestController
@RequestMapping("/nmz/v1")
@RequiredArgsConstructor
public class UserController {

    private final IFollowService followService;

    /** 关注作者，已关注按幂等处理；不能关注自己 */
    @PostMapping("/users/{userId}/follow")
    public Result<FollowVO> follow(@PathVariable Long userId) {
        return Result.ok(followService.follow(userId));
    }

    /** 取消关注，未关注按幂等处理 */
    @DeleteMapping("/users/{userId}/follow")
    public Result<FollowVO> unfollow(@PathVariable Long userId) {
        return Result.ok(followService.unfollow(userId));
    }
}
