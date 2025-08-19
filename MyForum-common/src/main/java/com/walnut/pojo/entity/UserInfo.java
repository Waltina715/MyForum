package com.walnut.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @Author walnut
 * @Date 2025/7/27 22:49
 */


@TableName("user_info")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo {

    @TableId(value = "user_id",type = IdType.AUTO)
    private Long userId;

    private String nickName;

    private String email;

    // 密码字段
    private String password;

    // 性别（0未知/1男/2女）
    private Integer sex;

    // 个人描述
    private String personDescription;

    // 加入时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime joinTime;

    // 最后登录时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLoginTime;

    // 最后登录IP
    private String lastLoginIp;

    // 最后登录地区
    private String lastLoginIpAddress;

    // 累计积分
    private Integer totalIntegral;

    // 当前积分
    private Integer currentIntegral;

    // 账号状态（0正常/1禁用）
    private Integer status;

}
