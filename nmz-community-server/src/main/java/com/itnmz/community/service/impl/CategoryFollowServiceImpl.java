package com.itnmz.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itnmz.community.auth.context.UserContext;
import com.itnmz.community.common.exception.BusinessException;
import com.itnmz.community.mapper.CategoryFollowMapper;
import com.itnmz.community.mapper.CategoryMapper;
import com.itnmz.community.model.entity.Category;
import com.itnmz.community.model.entity.CategoryFollow;
import com.itnmz.community.model.vo.FollowVO;
import com.itnmz.community.service.ICategoryFollowService;
import lombok.RequiredArgsConstructor;
// 原误引入的 Hibernate 内部校验器：它不是 Spring Bean，注入会导致启动失败，保留注释
// import org.hibernate.validator.internal.constraintvalidators.bv.NotNullValidator;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryFollowServiceImpl extends ServiceImpl<CategoryFollowMapper, CategoryFollow>
        implements ICategoryFollowService {

    private final CategoryMapper categoryMapper;
    // 原误引入的字段（不是 Spring Bean），保留注释避免启动失败
    // private final NotNullValidator notNullValidator;


    /**
     * 左侧“关注的社区”列表：当前用户关注的社区，按关注时间倒序
     */
    @Override
    public List<Category> followedCategories(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }

        //查询指定用户关注的社区（对象）
        //MyBatis-Plus 的 list(...) 在未查到任何数据时，默认返回的是一个空的 ArrayList（[]）
        List<Long> categoryIds = list(new LambdaQueryWrapper<CategoryFollow>()
                .eq(CategoryFollow::getUserId, userId)
                .orderByDesc(CategoryFollow::getCreateTime) //按照创建时间倒序
                .orderByDesc(CategoryFollow::getId))
                .stream()
                .map(CategoryFollow::getCategoryId)
                .filter(Objects::nonNull)
                .toList();

        if (categoryIds.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds)
                .stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));

        // 按关注时间倒序返回，而不是 selectBatchIds 的任意顺序
        return categoryIds.stream()
                .map(categoryMap::get)
                .filter(Objects::nonNull)
                .toList();
    }


    /**
     * 关注社区，已关注按幂等处理
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FollowVO follow(Long categoryId) {
        Long userId = UserContext.getUserId();

        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(404, "社区不存在");
        }

        try {
            this.save(CategoryFollow.builder()
                    .userId(userId)
                    .categoryId(categoryId)
                    .build());
        } catch (DuplicateKeyException e) {
            // uk_user_category 拦住重复关注，按幂等处理
        }
        return new FollowVO(true);
    }


    /**
     * 取消关注社区，未关注按幂等处理
     */
    @Override
    public FollowVO unfollow(Long categoryId) {
        Long userId = UserContext.getUserId();

        baseMapper.delete(new LambdaQueryWrapper<CategoryFollow>()
                .eq(CategoryFollow::getUserId, userId)
                .eq(CategoryFollow::getCategoryId, categoryId));
        return new FollowVO(false);
    }


}
