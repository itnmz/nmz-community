package com.itnmz.community.model.vo;

import com.itnmz.community.model.entity.Announcement;
import com.itnmz.community.model.entity.Topic;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 首页右侧信息栏聚合数据。
 *
 * 公告和热门话题都是公开只读数据，直接返回实体，避免再多建两个字段完全一样的 VO。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HomeSidebarVO {

    /**
     * 右侧导航栏的公告
     */
    private List<Announcement> announcements;

    /**
     * 右侧导航栏的热门话题
     */
    private List<Topic> hotTopics;
}
