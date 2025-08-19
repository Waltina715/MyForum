package com.walnut.utils;

import com.walnut.pojo.vo.UserVo;

/**
 * @Author walnut
 * @Date 2025/8/3 23:11
 */
public class UserHolder {

    private static final ThreadLocal<UserVo> userHolder = new ThreadLocal<>();

    public static UserVo getUser() {
        return userHolder.get();
    }
    public static void setUser(UserVo user) {
        userHolder.set(user);
    }
    public static void removeUser() {
        userHolder.remove();
    }

}
