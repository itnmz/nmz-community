package com.itnmz.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itnmz.community.mapper.AnnouncementMapper;
import com.itnmz.community.mapper.TopicMapper;
import com.itnmz.community.model.entity.Announcement;
import com.itnmz.community.model.entity.Topic;
import com.itnmz.community.model.vo.HomeSidebarVO;
import com.itnmz.community.service.IHomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements IHomeService {

    /** 公告/话题展示状态：1-展示 */
    private static final int STATUS_VISIBLE = 1;

    /** 收起时只展示 1 条公告 */
    private static final int ANNOUNCEMENT_COLLAPSED_LIMIT = 1;

    /** 点开“查看更多”后展示 3 条公告 */
    private static final int ANNOUNCEMENT_EXPANDED_LIMIT = 3;

    /** 右栏最多展示的话题条数 */
    private static final int TOPIC_LIMIT = 10;

    private final AnnouncementMapper announcementMapper;
    private final TopicMapper topicMapper;

    /**
     * 默认收起：公告 1 条
     */
    @Override
    public HomeSidebarVO getSidebar() {
        return getSidebar(false);
    }

    /**
     * expanded=false：公告 1 条；expanded=true：公告 3 条。
     *
     * 公告排序：type=1（重要）优先，其次 publish_time 降序，最后 id 降序做稳定排序。
     */
    @Override
    public HomeSidebarVO getSidebar(boolean expanded) {
        int announcementLimit = expanded
                ? ANNOUNCEMENT_EXPANDED_LIMIT
                : ANNOUNCEMENT_COLLAPSED_LIMIT;

        List<Announcement> announcements = announcementMapper.selectList(
                new LambdaQueryWrapper<Announcement>()
                        .eq(Announcement::getStatus, STATUS_VISIBLE)
                        // 重要公告（type=1）排在普通公告前面
                        .orderByDesc(Announcement::getType)
                        .orderByDesc(Announcement::getPublishTime)
                        .orderByDesc(Announcement::getId)
                        // last() 只能拼常量，这里没有外部输入
                        .last("LIMIT " + announcementLimit));

        List<Topic> topics = topicMapper.selectList(
                new LambdaQueryWrapper<Topic>()
                        .eq(Topic::getStatus, STATUS_VISIBLE)
                        .orderByDesc(Topic::getHeat)
                        .orderByDesc(Topic::getId)
                        .last("LIMIT " + TOPIC_LIMIT));

        return new HomeSidebarVO(announcements, topics);
    }
}
