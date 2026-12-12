package com.itnmz.community.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itnmz.community.common.result.PageVO;
import com.itnmz.community.model.dto.PostFeedQueryDTO;
import com.itnmz.community.model.entity.Post;
import com.itnmz.community.model.vo.PostCardVO;

public interface IPostService extends IService<Post> {

    /** 首页帖子流：推荐 / 关注 / #热门 / 分类，支持关键字搜索与分页 */
    PageVO<PostCardVO> feed(PostFeedQueryDTO query);
}
