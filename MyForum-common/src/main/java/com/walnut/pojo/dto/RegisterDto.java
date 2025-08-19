package com.walnut.pojo.dto;

import com.walnut.annotation.ParamCheck;
import com.walnut.enums.Regex;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author walnut
 * @Date 2025/8/1 18:40
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterDto {

    /**
     * 用户名
     */
    @ParamCheck(required=true,min = 1,max = 15)
    private String nickName;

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
     * 邮箱验证码
     */
    private String emailCode;

    /**
     * 图片验证码
     */
    private String checkCode;
}
