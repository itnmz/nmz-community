package com.itnmz.community.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 首页帖子卡片。
 *
 * summary 是服务端去掉 Markdown 标记后截断的纯文本，完整 content 留给详情页。
 * liked / favorited / followed 一定为 false 或 true，不允许为 null，
 * 因为全局 Jackson 配置了 non_null，null 字段会直接从 JSON 里消失。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostCardVO {


    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 服务端去掉 Markdown 标记后截断的纯文本
     */
    private String summary;

    /**
     * 用户（昵称和头像）**
     */
    private UserBriefVO author;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    private LocalDateTime createTime; // 创建时间

    /**
     * 点赞数量
     */
    private Integer likeCount;

    /**
     * 评论数量
     */
    private Integer commentCount;

    /**
     * 收藏数量
     */
    private Integer favoriteCount;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /** 当前登录用户是否已点赞 */
    private Boolean liked;

    /** 当前登录用户是否已收藏 */
    private Boolean favorited;

    /** 当前登录用户是否已关注作者 */
    private Boolean followed;
}
