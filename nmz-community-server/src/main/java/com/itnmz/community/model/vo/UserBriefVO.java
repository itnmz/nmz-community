package com.itnmz.community.model.vo;

import com.itnmz.community.model.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子卡片上的作者信息。
 *
 * 刻意不包含 phone：手机号属于账号隐私，不能随帖子列表下发。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserBriefVO {

    private Long id;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;


    /**
     * 校验当前用户是否存在
     */
    public static UserBriefVO from(User user) {
        if (user == null) {
            // id 给 0 而不是 null：全局 non_null 会把 null 字段从 JSON 里删掉，
            // 前端拿不到 author.id 反而更难判断“这是已注销用户”
            return new UserBriefVO(0L, "已注销用户", "");
        }
        return new UserBriefVO(user.getId(), user.getNickname(), user.getAvatar());
    }
}
