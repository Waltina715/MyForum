package com.walnut.interceptor;

import cn.hutool.json.JSONUtil;
import com.walnut.constent.RedisConstant;
import com.walnut.exception.MyException;
import com.walnut.pojo.vo.UserVo;
import com.walnut.utils.UserHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/**
 * @Author walnut
 * @Date 2025/8/9 16:33
 */

public class AdminInterceptor implements HandlerInterceptor {


    StringRedisTemplate stringRedisTemplate;

    public AdminInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //校验是否登录
        //从请求头中获取到token
        String token = request.getHeader("token");
        String s = stringRedisTemplate.opsForValue().get(RedisConstant.LOGIN_KEY + token);
        if(s == null) {
            //用户未登录
            return false;
        }

        UserVo userVo = JSONUtil.toBean(s, UserVo.class);
        //存起来
        UserHolder.setUser(userVo);
        //刷新有效时间
        stringRedisTemplate.expire(RedisConstant.LOGIN_KEY+token,RedisConstant.LOGIN_KEY_EXPIRE_TIME, TimeUnit.MINUTES);

        return true;
    }
}
