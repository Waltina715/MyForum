package com.walnut.pojo.dto;

import com.walnut.annotation.ParamCheck;
import com.walnut.enums.Regex;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author walnut
 * @Date 2025/8/3 21:29
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginDto {

    /**
     * 邮箱
     */
    @ParamCheck(required=true,regex = Regex.EMAIL_REGEX)
    private String email;

    /**
     * 密码
     */
    @ParamCheck(required=true,regex = Regex.PASSWORD_REGEX)
    private String password;

    /**
     * 验证码
     */
    private String checkCode;

}
