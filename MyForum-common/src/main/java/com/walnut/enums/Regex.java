package com.walnut.enums;

/**
 * @Author walnut
 * @Date 2025/8/1 10:53
 * @说明 正则表达式枚举
 */
public enum Regex {

    EMAIL_REGEX("^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*$","邮箱正则表达式")
    ,PHONE_REGEX("^(13[0-9]|14[5|7]|15[0|1|2|3|5|6|7|8|9]|18[0|1|2|3|5|6|7|8|9])\\d{8}$","手机号正则表达式")
    ,NO("","不校验")
    ,PASSWORD_REGEX("^[a-zA-Z]\\w{5,17}$","密码(以字母开头，长度在6~18之间，只能包含字母、数字和下划线)");

    private String regex;
    private String desc;

    Regex(String regex, String desc) {
        this.regex = regex;
        this.desc = desc;
    }

    public String getRegex() {
        return regex;
    }
    public String getDesc() {
        return desc;
    }
}
