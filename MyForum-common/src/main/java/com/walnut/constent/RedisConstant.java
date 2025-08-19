package com.walnut.constent;

/**
 * @Author walnut
 * @Date 2025/7/29 16:38
 */
public class RedisConstant {

    /**
     * 验证码图片
     */
    public static final String REGISTER_IMAGE_KEY = "user:register:image:";
    public static final Integer REGISTER_IMAGE_EXPIRE_TIME = 3;

    public static final String LOGIN_IMAGE_KEY = "user:login:image:";
    public static final Integer LOGIN_IMAGE_EXPIRE_TIME = 3;

    public static final String EMAIL_CODE_KEY = "user:email:";
    public static final Integer EMAIL_CODE_EXPIRE_TIME = 3;

    public static final String LOGIN_KEY = "user:login:";
    public static final Integer LOGIN_KEY_EXPIRE_TIME = 30;


    public static final String ARTICLE_GOOD_KEY = "article:good:";
    public static final String COMMENT_GOOD_KEY = "comment:good:";


    /**
     *
     */
    public static final String AI_CHAT_MEMORY_KEY = "ai:chat:memory:";
}
