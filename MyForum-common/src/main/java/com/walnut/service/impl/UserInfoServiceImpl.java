package com.walnut.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.walnut.constent.RedisConstant;
import com.walnut.mapper.UserInfoMapper;
import com.walnut.pojo.entity.UserInfo;
import com.walnut.service.IUserInfoService;
import jakarta.annotation.Resource;
import org.springframework.core.io.ByteArrayResource;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.TimeUnit;

/**
 * @Author walnut
 * @Date 2025/7/27 23:21
 */

@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService{



}
