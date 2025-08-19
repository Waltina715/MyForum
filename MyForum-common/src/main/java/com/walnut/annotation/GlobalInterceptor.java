package com.walnut.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @Author walnut
 * @Date 2025/7/30 17:09
 * @说明 全局拦截器，拦截Controller的方法
 */

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface GlobalInterceptor {

    /**
     * 是否需要检验参数，默认需要
     */
    boolean checkParam() default false;

    /**
     * 是否需要登录，默认不需要
     */
    boolean checkLogin() default false;
}
