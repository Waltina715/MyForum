package com.walnut.annotation;

import com.walnut.enums.Regex;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @Author walnut
 * @Date 2025/8/1 10:47
 * @说明 检验参数
 */

@Target({ElementType.PARAMETER,ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ParamCheck {
    /**
     * 是否需要验证，默认不需要
     */
    boolean required() default false;

    /**
     * 最小长度，默认-1，不做处理
     */
    int min() default -1;

    /**
     * 最大长度，默认-1，不做处理
     */
    int max() default -1;

    /**
     * 正则表达式，默认不校验
     */
    Regex regex() default Regex.NO;

    /**
     * 是否为空，默认可以为空(false)
     */
    boolean notNull() default false;


}
