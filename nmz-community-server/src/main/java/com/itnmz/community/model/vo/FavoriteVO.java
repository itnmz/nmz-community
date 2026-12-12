package com.itnmz.community.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏/取消收藏后的最新状态。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteVO {

    /**
     * 是否收藏
     */
    private Boolean favorited;

    /**
     * 收藏量
     */
    private Integer favoriteCount;
}
