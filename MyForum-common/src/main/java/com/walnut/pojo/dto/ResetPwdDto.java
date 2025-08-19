package com.walnut.pojo.dto;

import com.walnut.annotation.ParamCheck;
import com.walnut.enums.Regex;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author walnut
 * @Date 2025/8/4 16:24
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResetPwdDto {

    @ParamCheck(required = true,regex = Regex.EMAIL_REGEX)
    private String email;
    @ParamCheck(required = true,regex = Regex.PASSWORD_REGEX)
    private String OldPassword;
    @ParamCheck(required = true,regex = Regex.PASSWORD_REGEX)
    private String NewPassword;
}
