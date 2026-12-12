package com.itnmz.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itnmz.community.auth.context.UserContext;
import com.itnmz.community.common.result.Result;
import com.itnmz.community.model.entity.Category;
import com.itnmz.community.model.vo.FollowVO;
import com.itnmz.community.service.ICategoryFollowService;
import com.itnmz.community.service.ICategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ⭐左侧导航的社区分类与社区关注。
 *
 * “关注的社区”和“分类”只是分组标题，不可点击；两个列表各自取数据：
 *  - GET /categories            全部社区（分类列表）
 *  - GET /categories/following  我关注的社区（关注列表）
 */
@RestController //@Controller 和 @ResponseBody(自动序列化为 JSON 格式)的组合注解
@RequestMapping("/nmz/v1")
@RequiredArgsConstructor //为 final（或标注了 @NonNull）的成员变量生成一个带参数的构造方法。
public class CategoryController {

    private final ICategoryService categoryService;
    private final ICategoryFollowService categoryFollowService;



    /**
     * 1、左侧“分类”列表：全部社区
     */
    @GetMapping("/categories")
    public Result<List<Category>> list() {
        //IService的list()：查询所有
        //orderByAsc：根据ID升序
        return Result.ok(categoryService.list(new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getId)));
    }

    /**
     * 2、左侧“关注的社区”列表：当前用户关注的社区，按关注时间倒序
     */
    @GetMapping("/categories/following")
    public Result<List<Category>> following() {
        return Result.ok(categoryFollowService.followedCategories(UserContext.getUserId()));
    }



    /**
     * 3、关注社区，已关注按幂等处理
     */
    @PostMapping("/categories/{categoryId}/follow")
    public Result<FollowVO> follow(@PathVariable Long categoryId) {
        return Result.ok(categoryFollowService.follow(categoryId));
    }

    /**
     * 4、取消关注社区，未关注按幂等处理
     */
    @DeleteMapping("/categories/{categoryId}/follow")
    public Result<FollowVO> unfollow(@PathVariable Long categoryId) {
        return Result.ok(categoryFollowService.unfollow(categoryId));
    }
}
