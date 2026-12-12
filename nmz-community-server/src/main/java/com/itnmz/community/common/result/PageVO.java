package com.itnmz.community.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 通用分页返回体。
 *
 * hasMore 直接给前端做滚动加载判断：page * pageSize < total。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageVO<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页数据 */
    private List<T> records;

    /** 总条数 */
    private long total;

    /** 当前页码，从 1 开始 */
    private long page;

    /** 每页条数 */
    private long pageSize;

    /** 是否还有下一页  true-有下一页  false-没有下一页  */
    private boolean hasMore;

    /**
     * 正常组装分页结果（并自动计算是否有下一页）
     */
    public static <T> PageVO<T> of(List<T> records, long total, long page, long pageSize) {
        return new PageVO<>(records, total, page, pageSize, page * pageSize < total);
    }

    /**
     * 快速返回空分页结果（兜底专用）
     */
    public static <T> PageVO<T> empty(long page, long pageSize) {
        return new PageVO<>(Collections.emptyList(), 0, page, pageSize, false);
    }
}
