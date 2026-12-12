package com.itnmz.community.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itnmz.community.model.entity.Follow;
import com.itnmz.community.model.vo.FollowVO;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface IFollowService extends IService<Follow> {

    /** 关注，已关注按幂等处理 */
    FollowVO follow(Long followeeId);

    /** 取关，未关注按幂等处理 */
    FollowVO unfollow(Long followeeId);



    /** 我关注的所有人 ID，供“关注”流过滤帖子使用 */
    //查询“我关注的所有人 ID”列表
    List<Long> followingIds(Long userId);

    /** 批量查询我关注了这批作者中的哪些人，供帖子卡片回填 followed 状态 */
    //followerId = 我；followeeIds = 一批作者 ID（通常是当前页帖子卡片涉及到的作者）
    Set<Long> followedIds(Long followerId, Collection<Long> followeeIds);
}
