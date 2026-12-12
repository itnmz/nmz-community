package com.itnmz.community.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 首页帖子流查询参数。
 * 用于接收社区首页帖子列表接口（如 GET /nmz/v1/posts）查询参数的数据传输对象
 *
 * tab: recommend-推荐(按时间) / category-分类
 * 原 following/hot 已按左侧导航调整移除，旧校验保留在下方注释。
 * categoryId 仅在 tab=category 时必填，由 Service 校验。
 */
@Data
public class PostFeedQueryDTO {

    // 原：@Pattern(regexp = "recommend|following|category", message = "tab 只能是 recommend、following、category")
    @Pattern(regexp = "recommend|category", message = "tab 只能是 recommend、category")
    private String tab = "recommend";

    @Size(max = 50, message = "关键字最长 50 个字符")
    private String keyword;

    private Long categoryId;

    //当前页码（前端未传时默认查第 1 页）
    @Min(value = 1, message = "page 最小为 1")
    private Integer page = 1;

    //每页展示条数（默认 10 条，单次最多拉取 50 条）
    @Min(value = 1, message = "pageSize 最小为 1")
    @Max(value = 50, message = "pageSize 最大为 50")
    private Integer pageSize = 10;
}
