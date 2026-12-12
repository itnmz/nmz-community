package com.itnmz.community.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 点赞/取消点赞后的最新状态，前端直接用它更新按钮和计数，不用再拉一次列表。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LikeVO {

    /**
     * 是否点赞
     */
    private Boolean liked;

    /**
     * 点赞数量
     */
    private Integer likeCount;
}
