package com.itnmz.community.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itnmz.community.model.entity.PostFavorite;
import com.itnmz.community.model.vo.FavoriteVO;

import java.util.Collection;
import java.util.Set;

public interface IPostFavoriteService extends IService<PostFavorite> {

    /** 收藏，已收藏按幂等处理 */
    FavoriteVO favorite(Long postId);

    /** 取消收藏，未收藏按幂等处理 */
    FavoriteVO unfavorite(Long postId);

    /** 批量查询当前用户在这批帖子中已收藏的帖子 ID，避免列表 N+1 */
    Set<Long> favoritedPostIds(Long userId, Collection<Long> postIds);
}
