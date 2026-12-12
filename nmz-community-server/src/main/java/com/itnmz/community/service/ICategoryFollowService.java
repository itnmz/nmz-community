package com.itnmz.community.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itnmz.community.model.entity.Category;
import com.itnmz.community.model.entity.CategoryFollow;
import com.itnmz.community.model.vo.FollowVO;

import java.util.List;

public interface ICategoryFollowService extends IService<CategoryFollow> {


    /** 我关注的社区列表，按关注时间倒序 */
    List<Category> followedCategories(Long userId);

    /** 关注社区，已关注按幂等处理 */
    FollowVO follow(Long categoryId);

    /** 取消关注社区，未关注按幂等处理 */
    FollowVO unfollow(Long categoryId);

}
