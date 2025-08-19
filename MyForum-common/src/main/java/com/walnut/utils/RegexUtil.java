package com.walnut.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author walnut
 * @Date 2025/8/1 12:03
 */
public class RegexUtil {

    public static boolean match(String regex, String str) {
        //创建Pattern
        Pattern p = Pattern.compile(regex);
        //创建比较器
        Matcher m = p.matcher(str);
        //比较
        return m.matches();
    }
}
