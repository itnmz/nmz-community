package com.itnmz.community.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 关注/取关后的最新状态。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FollowVO {

    /**
     * 是否关注  true-关注  false-取关
     */
    private Boolean followed;
}
