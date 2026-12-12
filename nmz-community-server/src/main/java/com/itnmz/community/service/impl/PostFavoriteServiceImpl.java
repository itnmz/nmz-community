package com.itnmz.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itnmz.community.auth.context.UserContext;
import com.itnmz.community.common.exception.BusinessException;
import com.itnmz.community.mapper.PostFavoriteMapper;
import com.itnmz.community.mapper.PostMapper;
import com.itnmz.community.model.entity.Post;
import com.itnmz.community.model.entity.PostFavorite;
import com.itnmz.community.model.vo.FavoriteVO;
import com.itnmz.community.service.IPostFavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostFavoriteServiceImpl extends ServiceImpl<PostFavoriteMapper, PostFavorite>
        implements IPostFavoriteService {

    /** 帖子状态：1-已发布 */
    private static final int STATUS_PUBLISHED = 1;

    private final PostMapper postMapper;

    /**
     * 收藏
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FavoriteVO favorite(Long postId) {
        Long userId = UserContext.getUserId();
        requirePublished(postId);

        boolean inserted;
        try {
            inserted = save(PostFavorite.builder()
                    .userId(userId)
                    .postId(postId)
                    .build());
        } catch (DuplicateKeyException e) {
            // uk_user_post 拦住重复收藏，按幂等处理
            inserted = false;
        }

        if (inserted) {
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .setSql("favorite_count = favorite_count + 1")
                    .eq(Post::getId, postId));
        }
        return new FavoriteVO(true, currentFavoriteCount(postId));
    }

    /**
     * 取消收藏
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FavoriteVO unfavorite(Long postId) {
        Long userId = UserContext.getUserId();
        int rows = baseMapper.delete(new LambdaQueryWrapper<PostFavorite>()
                .eq(PostFavorite::getUserId, userId)
                .eq(PostFavorite::getPostId, postId));
        if (rows > 0) {
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .setSql("favorite_count = favorite_count - 1")
                    .eq(Post::getId, postId)
                    .gt(Post::getFavoriteCount, 0));
        }
        return new FavoriteVO(false, currentFavoriteCount(postId));
    }

    /**
     * 找出在当前的帖子中哪些是收藏了的（在首页帖子流中判断）
     */
    @Override
    public Set<Long> favoritedPostIds(Long userId, Collection<Long> postIds) {
        if (userId == null || postIds == null || postIds.isEmpty()) {
            return Collections.emptySet();
        }
        return list(new LambdaQueryWrapper<PostFavorite>()
                .eq(PostFavorite::getUserId, userId)
                .in(PostFavorite::getPostId, postIds))
                .stream()
                .map(PostFavorite::getPostId)
                .collect(Collectors.toSet());
    }

    /**
     * 校验帖子状态
     */
    private void requirePublished(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null || !Integer.valueOf(STATUS_PUBLISHED).equals(post.getStatus())) {
            throw new BusinessException(404, "帖子不存在或已下架");
        }
    }

    /**
     * 当前收藏量
     */
    private int currentFavoriteCount(Long postId) {
        Post post = postMapper.selectById(postId);
        return post == null || post.getFavoriteCount() == null ? 0 : post.getFavoriteCount();
    }
}
