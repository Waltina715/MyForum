package com.walnut.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @Author walnut
 * @Date 2025/8/8 17:00
 */


@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCenterInfoVo {


    private Long userId;

    private String nickName;

    // 性别（0未知/1男/2女）
    private Integer sex;

    // 个人描述
    private String personDescription;

    // 加入时间
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime joinTime;

    // 最后登录时间
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime lastLoginTime;

    // 当前积分
    private Integer currentIntegral;

    //发帖数
    private Integer postCount;

    //收到的点赞数
    private Integer likeCount;

}
