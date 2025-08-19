package com.walnut.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author walnut
 * @Date 2025/8/3 21:46
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginVo {

    private String nickName;
    private String province;
    private Long userId;
    /**
     * 是否为管理员
     */
    private Boolean admin;

    private String token;
}
