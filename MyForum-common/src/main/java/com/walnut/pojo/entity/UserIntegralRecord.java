package com.walnut.pojo.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @Author walnut
 * @Date 2025/8/8 17:30
 * @说明 用户积分记录表实体
 */

@Data
@TableName("user_integral_record")
public class UserIntegralRecord {

    /**
     * 记录ID - 主键自增
     */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Integer recordId;

    /**
     * 用户ID - bigint unsigned
     * 注解说明：
     *
     * @TableField - 非主键字段映射
     * 无注解时默认按驼峰规则自动匹配(user_id -> userId)
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 操作类型 - tinyint
     */
    @TableField("oper_type")
    private Integer operType;

    /**
     * 积分 - int
     */
    @TableField("integral")
    private Integer integral;

    /**
     * 创建时间 - datetime
     */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}