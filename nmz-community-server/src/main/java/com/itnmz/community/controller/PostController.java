package com.itnmz.community.controller;

import com.itnmz.community.common.result.PageVO;
import com.itnmz.community.common.result.Result;
import com.itnmz.community.model.dto.PostFeedQueryDTO;
import com.itnmz.community.model.vo.FavoriteVO;
import com.itnmz.community.model.vo.LikeVO;
import com.itnmz.community.model.vo.PostCardVO;
import com.itnmz.community.service.IPostFavoriteService;
import com.itnmz.community.service.IPostLikeService;
import com.itnmz.community.service.IPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页帖子相关接口。
 *
 * 全部要求登录：/nmz/v1/** 默认被 LoginInterceptor 拦截，只有 /nmz/v1/auth/** 放行。
 */
@RestController
@RequestMapping("/nmz/v1")
@RequiredArgsConstructor
public class PostController {

    private final IPostService postService;
    private final IPostLikeService postLikeService;
    private final IPostFavoriteService postFavoriteService;

    /**
     * 首页帖子流。
     * tab=recommend|category，配合 keyword / categoryId / page / pageSize。
     * @Valid：触发对接口入参对象的自动数据校验
     * @ModelAttribute：用于把URL参数、Form表单参数绑定到Java对象
     */
    @GetMapping("/posts")
    public Result<PageVO<PostCardVO>> feed(@Valid @ModelAttribute PostFeedQueryDTO query) {
        return Result.ok(postService.feed(query));
    }


    /** 点赞，已点过按幂等处理 */
    @PostMapping("/posts/{postId}/like")
    public Result<LikeVO> like(@PathVariable Long postId) {
        return Result.ok(postLikeService.like(postId));
    }

    /** 取消点赞，未点过按幂等处理 */
    @DeleteMapping("/posts/{postId}/like")
    public Result<LikeVO> unlike(@PathVariable Long postId) {
        return Result.ok(postLikeService.unlike(postId));
    }

    /** 收藏，已收藏按幂等处理 */
    @PostMapping("/posts/{postId}/favorite")
    public Result<FavoriteVO> favorite(@PathVariable Long postId) {
        return Result.ok(postFavoriteService.favorite(postId));
    }

    /** 取消收藏，未收藏按幂等处理 */
    @DeleteMapping("/posts/{postId}/favorite")
    public Result<FavoriteVO> unfavorite(@PathVariable Long postId) {
        return Result.ok(postFavoriteService.unfavorite(postId));
    }
}
