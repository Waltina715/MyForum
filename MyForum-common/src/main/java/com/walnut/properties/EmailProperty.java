package com.walnut.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 *
 * 发送邮件配置信息
 * @Author walnut
 * @Date 2025/7/29 17:36
 */

@Component
@Data
public class EmailProperty {

    @Value("${spring.mail.username}")
    private String email;
    @Value("${spring.mail.password}")
    private String password;


    public static final String REGISTER_SUBJECT = "注册验证码";
    public static final String RETRIEVE_PASSWORD_SUBJECT = "找回密码验证码";

    public static final String REGISTER_CONTENT = "你的验证码为:";
}

