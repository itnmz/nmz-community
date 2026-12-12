package com.itnmz.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itnmz.community.auth.context.UserContext;
import com.itnmz.community.common.exception.BusinessException;
import com.itnmz.community.mapper.PostLikeMapper;
import com.itnmz.community.mapper.PostMapper;
import com.itnmz.community.model.entity.Post;
import com.itnmz.community.model.entity.PostLike;
import com.itnmz.community.model.vo.LikeVO;
import com.itnmz.community.service.IPostLikeService;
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
public class PostLikeServiceImpl extends ServiceImpl<PostLikeMapper, PostLike> implements IPostLikeService {

    /** 点赞类型：1-帖子、2-评论*/
    private static final int TARGET_TYPE_POST = 1;

    /** 帖子状态：1-已发布、0-草稿、2-违规下架 */
    private static final int STATUS_PUBLISHED = 1;

    private final PostMapper postMapper;

    /**
     * 点赞
     */
    @Override
    @Transactional(rollbackFor = Exception.class) //防止抛出检查时导致Spring事务失效
    public LikeVO like(Long postId) {
        Long userId = UserContext.getUserId();
        //校验帖子状态    0-草稿, 1-已发布, 2-违规下架
        requirePublished(postId);

        boolean inserted;
        try {
            inserted = save(PostLike.builder()
                    .userId(userId)
                    .targetType(TARGET_TYPE_POST) //确定点赞的类型(帖子or评论)
                    .targetId(postId)
                    .build());
        } catch (DuplicateKeyException e) {
            // uk_user_target 拦住重复点赞：不报错，按幂等返回当前状态
            inserted = false;
        }

        if (inserted) {
            // 原子自增，避免“查出来 +1 再写回”在并发下丢计数
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .setSql("like_count = like_count + 1")
                    .eq(Post::getId, postId)
            );
        }
        return new LikeVO(true, currentLikeCount(postId));
    }

    /**
     * 取消点赞
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LikeVO unlike(Long postId) {
        Long userId = UserContext.getUserId();

        // 物理删除点赞明细；只有真的删掉一行才减计数，重复取消不会把计数打成负数
        int rows = baseMapper.delete(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getUserId, userId)
                .eq(PostLike::getTargetType, TARGET_TYPE_POST) //确定点赞的类型(帖子or评论)
                .eq(PostLike::getTargetId, postId));
        if (rows > 0) {
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .setSql("like_count = like_count - 1")
                    .eq(Post::getId, postId)
                    .gt(Post::getLikeCount, 0)); //保证点赞数大于0
        }
        return new LikeVO(false, currentLikeCount(postId));
    }


    /**
     * 找出在当前页的帖子中哪些是点赞了的（在首页帖子流中判断）
     */
    @Override
    public Set<Long> likedPostIds(Long userId, Collection<Long> postIds) {
        if (userId == null || postIds == null || postIds.isEmpty()) {
            return Collections.emptySet();
        }

        return list(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getUserId, userId)
                .eq(PostLike::getTargetType, TARGET_TYPE_POST)
                .in(PostLike::getTargetId, postIds))
                .stream()
                .map(PostLike::getTargetId) //目标ID(帖子ID或评论ID)
                .collect(Collectors.toSet());
    }



    /** 帖子必须存在且已发布，已删除的帖子 @TableLogic 会让 selectById 直接返回 null */
    private void requirePublished(Long postId) {
        Post post = postMapper.selectById(postId);
        //Integer.valueOf()：将 int 基本类型或 String 字符串转换为 Integer 包装类对象
        if (post == null || !Integer.valueOf(STATUS_PUBLISHED).equals(post.getStatus())) {
            throw new BusinessException(404, "帖子不存在或已下架");
        }
    }

    /**
     * 当前点赞量
     */
    private int currentLikeCount(Long postId) {
        Post post = postMapper.selectById(postId);
        return post == null || post.getLikeCount() == null ? 0 : post.getLikeCount();
    }
}
