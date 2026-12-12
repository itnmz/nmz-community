package com.itnmz.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itnmz.community.auth.context.UserContext;
import com.itnmz.community.common.exception.BusinessException;
import com.itnmz.community.mapper.FollowMapper;
import com.itnmz.community.mapper.UserMapper;
import com.itnmz.community.model.entity.Follow;
import com.itnmz.community.model.entity.User;
import com.itnmz.community.model.vo.FollowVO;
import com.itnmz.community.service.IFollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements IFollowService {

    private final UserMapper userMapper;

    /**
     * 关注
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FollowVO follow(Long followeeId) {
        Long me = UserContext.getUserId();
        if (me.equals(followeeId)) {
            throw new BusinessException("不能关注自己");
        }

        User target = userMapper.selectById(followeeId);
        if (target == null || Integer.valueOf(0).equals(target.getStatus())) {
            //TODO 用户不存在 or 被禁用 ？
            throw new BusinessException(404, "用户不存在或当前账号已被禁用");
        }

        try {
            save(Follow.builder()
                    .followerId(me)
                    .followeeId(followeeId)
                    .build());
        } catch (DuplicateKeyException e) {
            // uk_follower_followee 拦住重复关注，按幂等处理
        }
        return new FollowVO(true);
    }

    /**
     * 取关
     */
    @Override
    public FollowVO unfollow(Long followeeId) {
        Long me = UserContext.getUserId();

        baseMapper.delete(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, me)
                .eq(Follow::getFolloweeId, followeeId));
        return new FollowVO(false);
    }


    /**
     * 查询“我关注的所有人 ID”列表。
     * 转成流之后，才能使用 map（转换）、filter（过滤）、sorted、distinct 等流式操作。
     */
    @Override
    public List<Long> followingIds(Long userId) {
        if (userId == null) {
            return Collections.emptyList(); // 返回一个空的、不可变列表
        }

        //这里Java Stream 的 map()：用于转换数据（map() 的作用是：将集合中的每个元素转换成另一个元素。）
        // 如：有一个Follow 对象，我们只想获取它的 followeeId，可以用follow.getFolloweeId();
        // 但是现在有很多 Follow 对象，所以使用 Stream 的 map() 批量提取
        return list(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, userId))
                .stream() // 把查询到的 List<Follow> 转换成 Stream 流，以便进行链式数据处理
                .map(Follow::getFolloweeId) //提取每个 Follow 对象的 followeeId（我关注的人的id）
                .filter(Objects::nonNull) //过滤
                .toList();
    }

    /**
     * 从给的一批作者 ID中（followeeIds），查询“我关注了的有哪些”（当前页的帖子中关注了的作者id集合）
     * followerId = 我；followeeIds = 一批作者 ID（通常是当前页帖子卡片涉及到的作者）
     */
    @Override
    public Set<Long> followedIds(Long followerId, Collection<Long> followeeIds) {
        if (followerId == null || followeeIds == null || followeeIds.isEmpty()) {
            return Collections.emptySet(); //返回一个空的、不可变的列表
        }

        //这里使用 Set 通常是为了方便后续判断两个用户是否存在共同关注
        return list(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, followerId)
                .in(Follow::getFolloweeId, followeeIds))
                .stream()
                .map(Follow::getFolloweeId)
                .collect(Collectors.toSet());
    }
}
