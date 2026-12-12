package com.itnmz.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itnmz.community.auth.context.UserContext;
import com.itnmz.community.common.exception.BusinessException;
import com.itnmz.community.common.result.PageVO;
import com.itnmz.community.mapper.CategoryMapper;
import com.itnmz.community.mapper.PostMapper;
import com.itnmz.community.mapper.UserMapper;
import com.itnmz.community.model.dto.PostFeedQueryDTO;
import com.itnmz.community.model.entity.Category;
import com.itnmz.community.model.entity.Post;
import com.itnmz.community.model.entity.User;
import com.itnmz.community.model.vo.PostCardVO;
import com.itnmz.community.model.vo.UserBriefVO;
import com.itnmz.community.service.IFollowService;
import com.itnmz.community.service.IPostFavoriteService;
import com.itnmz.community.service.IPostLikeService;
import com.itnmz.community.service.IPostService;
import com.itnmz.community.utils.MarkdownUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements IPostService {

    /** 帖子状态：1-已发布，2-违规下架 */
    private static final int STATUS_PUBLISHED = 1;

    /** 首页卡片摘要长度（按 code point 计） */
    private static final int SUMMARY_MAX_CODE_POINTS = 130;
    /** 默认每页展示数量 */
    private static final int DEFAULT_PAGE_SIZE = 10;
    /** 每页展示最大数量 */
    private static final int MAX_PAGE_SIZE = 50;

    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final IPostLikeService postLikeService;
    private final IPostFavoriteService postFavoriteService;
    private final IFollowService followService;

    @Override
    public PageVO<PostCardVO> feed(PostFeedQueryDTO query) {
        //获取当前用户ID
        Long userId = UserContext.getUserId();
        //判断tab是否为null，为null则默认recommend（推荐）
        String tab = normalizeTab(query.getTab());

        //起始页码
        // 分页查询时做兜底，传入的是null --> 1，max()取两者最大值
        int pageNo = query.getPage() == null ? 1 : Math.max(query.getPage(), 1);
        //每页展示数量
        //为null默认10，最大不能超过50
        int pageSize = query.getPageSize() == null
                ? DEFAULT_PAGE_SIZE
                : Math.min(Math.max(query.getPageSize(), 1), MAX_PAGE_SIZE);

        /** ⭐构建条件 */
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        // @TableLogic 已自动过滤 is_deleted（已经过滤已逻辑删除的）
        // 1、帖子状态   这里只筛选 “已发布-1” 还是 “违规下架-0”
        wrapper.eq(Post::getStatus, STATUS_PUBLISHED);

        // 原“关注作者”流：首页左侧改为“关注的社区”后不再使用，代码注释保留
        /*
        if ("following".equals(tab)) {

            List<Long> followeeIds = followService.followingIds(userId);
            if (followeeIds.isEmpty()) {
                // 必须短路：in() 传空集合会拼出非法的 IN ()
                return PageVO.empty(pageNo, pageSize);
            }
            wrapper.in(Post::getUserId, followeeIds);
        } else if ("category".equals(tab)) {
            if (query.getCategoryId() == null) {
                throw new BusinessException("分类不能为空");
            }
            wrapper.eq(Post::getCategoryId, query.getCategoryId());
        }
        */

        if ("category".equals(tab)) {
            if (query.getCategoryId() == null) {
                throw new BusinessException("分类不能为空");
            }
            //2、分类id
            wrapper.eq(Post::getCategoryId, query.getCategoryId());
        }

        String keyword = query.getKeyword();
        //StringUtils.hasText()类似于str.isBlank()，
        //区别在于 str.isBlank() 是实例方法，如果 str 为 null 直接调用会抛出 NullPointerException，而 StringUtils.hasText(str) 是静态方法，天然空安全（Null-safe）
        if (StringUtils.hasText(keyword)) {
            //转义 SQL LIKE 查询中的特殊通配符
            //止用户在搜索框里输入 %、_ 或 \ 时被数据库当成通配符解析，从而导致全表匹配或查询结果失真。
            String kw = escapeLike(keyword.trim());
            //3、搜索条件模糊查询
            wrapper.and(w -> w.like(Post::getTitle, kw)
                    .or()
                    .like(Post::getContent, kw));
        }

        // 原“热门”排序：首页左侧已去掉热门栏，代码注释保留
        /*
        if ("hot".equals(tab)) {
            // 热度 = 点赞*3 + 评论*5 + 收藏*4 + 浏览；表达式是常量，不拼用户输入
            wrapper.last("ORDER BY (like_count * 3 + comment_count * 5 + favorite_count * 4 + view_count) DESC, id DESC");
        } else {
            wrapper.orderByDesc(Post::getCreateTime).orderByDesc(Post::getId);
        }
        */
        //4、排序
        wrapper.orderByDesc(Post::getCreateTime)
                .orderByDesc(Post::getId);

        /** ⭐分页查询 */
        Page<Post> result = page(new Page<>(pageNo, pageSize), wrapper);
        //当前页数据（这里需要返回的当前页数据不仅仅是帖子，还需要作者相关信息、以及判断是否点赞、收藏、关注）
        List<Post> posts = result.getRecords();
        if (posts.isEmpty()) {
            return PageVO.of(Collections.emptyList(), result.getTotal(), pageNo, pageSize);
        }

        /** 当前页帖子id */
        Set<Long> postIds = posts.stream()
                .map(Post::getId) //当前页数据的帖子id
                .collect(Collectors.toSet());
        /** 当前页帖子的作者id */
        Set<Long> authorIds = posts.stream()
                .map(Post::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        /** 当前页帖子所属的分类id */
        Set<Long> categoryIds = posts.stream()
                .map(Post::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        /** 使用 User::getId 作为 Key。
         *  使用 Function.identity() 将整个 User 对象作为 Value。*/
        Map<Long, User> authorMap = authorIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(authorIds)
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        /** 使用 Category::getId 作为 Key。
         *  使用 Function.identity() 将整个 Category 对象作为 Value。*/
        Map<Long, Category> categoryMap = categoryIds.isEmpty() ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));

        // 三条状态各批量查一次：固定 3 次 SQL，不随页大小增长
        //当前页的帖子中点赞了的帖子id集合
        Set<Long> likedIds = postLikeService.likedPostIds(userId, postIds);
        //当前页的帖子中收藏了的帖子id集合
        Set<Long> favoritedIds = postFavoriteService.favoritedPostIds(userId, postIds);
        //当前页的帖子中所关注的用户id集合
        Set<Long> followedIds = followService.followedIds(userId, authorIds);

        List<PostCardVO> cards = posts.stream()
                .map(post -> toCard(post, authorMap, categoryMap, likedIds, favoritedIds, followedIds))
                .toList();

        return PageVO.of(cards, result.getTotal(), pageNo, pageSize);
    }


    /**
     * 帖子卡片
     * @param post 帖子本身
     * @param authorMap 用户信息（id，对象）
     * @param categoryMap 社区信息（id，对象）
     * @param likedIds 所点赞的帖子
     * @param favoritedIds 所收藏的帖子
     * @param followedIds 关注的作者
     * @return
     */
    private PostCardVO toCard(Post post,
                              Map<Long, User> authorMap,
                              Map<Long, Category> categoryMap,
                              Set<Long> likedIds,
                              Set<Long> favoritedIds,
                              Set<Long> followedIds) {
        Category category = categoryMap.get(post.getCategoryId());
        return PostCardVO.builder()
                .id(post.getId()) //帖子卡片id(也就是帖子id)
                .title(post.getTitle()) //帖子标题
                .summary(MarkdownUtils.summary(post.getContent(), SUMMARY_MAX_CODE_POINTS)) //简文
                .author(UserBriefVO.from(authorMap.get(post.getUserId()))) //帖子卡片上的作者信息(昵称、头像)
                .categoryId(post.getCategoryId()) //所属
                .categoryName(category == null ? "未分类" : category.getName()) //社区名称
                .createTime(post.getCreateTime())
                .likeCount(nvl(post.getLikeCount())) //点赞量
                .commentCount(nvl(post.getCommentCount())) //评论量
                .favoriteCount(nvl(post.getFavoriteCount())) //收藏量
                .viewCount(nvl(post.getViewCount())) //浏览量
                .liked(likedIds.contains(post.getId())) //判断当前这个帖子是否被当前用户点赞
                .favorited(favoritedIds.contains(post.getId())) //判断当前这个帖子是否被当前用户收藏
                .followed(followedIds.contains(post.getUserId())) //判断当前这个帖子的作者是否被用户关注
                .build();
    }


    /**
     * 判断tab是否为null，为null则默认recommend
     */
    private String normalizeTab(String tab) {
        return tab == null || tab.isBlank() ? "recommend" : tab;
    }

    /**
     *点赞、收藏、评论、浏览量非null判断
     */
    private int nvl(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * 转义 LIKE 的通配符，避免用户输入 % 把所有帖子都匹配出来。
     * MySQL 的 LIKE 默认以反斜杠为转义符。
     */
    private String escapeLike(String keyword) {
        return keyword.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
