package com.itnmz.community.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户关注社区分类表
 * @TableName nmz_category_follow
 */
@TableName(value = "nmz_category_follow")
@Data
@Builder
//无参构造方法(Jackson 反序列化 JSON（接收前端 @RequestBody）或 MyBatis-Plus 反射实例化对象时报错)
@NoArgsConstructor
//@Builder 依赖全参构造
@AllArgsConstructor
public class CategoryFollow {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关注人用户ID
     */
    private Long userId;

    /**
     * 被关注分类ID
     */
    private Long categoryId;

    /**
     * 关注时间
     * 建表语句中添加了默认值
     */
    private LocalDateTime createTime;
}
