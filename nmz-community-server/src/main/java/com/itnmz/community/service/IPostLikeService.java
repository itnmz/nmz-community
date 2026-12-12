package com.itnmz.community.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itnmz.community.model.entity.PostLike;
import com.itnmz.community.model.vo.LikeVO;

import java.util.Collection;
import java.util.Set;

public interface IPostLikeService extends IService<PostLike> {

    /** 点赞，已点过按幂等处理 */
    LikeVO like(Long postId);

    /** 取消点赞，未点过按幂等处理 */
    LikeVO unlike(Long postId);

    /** 批量查询当前用户在这批帖子中已点赞的帖子 ID，避免列表 N+1 */
    Set<Long> likedPostIds(Long userId, Collection<Long> postIds);
}
