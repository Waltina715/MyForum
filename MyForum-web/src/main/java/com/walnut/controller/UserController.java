package com.walnut.controller;

import com.walnut.annotation.GlobalInterceptor;
import com.walnut.annotation.ParamCheck;
import com.walnut.enums.Regex;
import com.walnut.exception.MyException;
import com.walnut.pojo.dto.LoginDto;
import com.walnut.pojo.dto.RegisterDto;
import com.walnut.pojo.dto.ResetPwdDto;
import com.walnut.pojo.result.Result;
import com.walnut.service.UserService;
import com.walnut.utils.UserHolder;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;


/**
 * @Author walnut
 * @Date 2025/7/27 12:51
 */


/**
 * 用户业务
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    UserService userService;


    /**
     * 获取验证码图片
     * @param type 0表示注册验证码，1表示登录验证码
     * @return
     * @throws IOException
     */
    @GetMapping("/getCodeImage")
    public ResponseEntity<org.springframework.core.io.Resource> createCodeImage(Integer type) throws IOException {
        return userService.createCodeImage(type);
    }



    /**
     * 发送邮箱验证码
     * @param email 邮箱
     * @param type 0注册，1找回密码
     * @return
     */
    @GetMapping("/sendEmailCode")
    @GlobalInterceptor(checkParam = true)
    public Result sendEmailCode(@ParamCheck(required = true,regex = Regex.EMAIL_REGEX) String email, Integer type) {
        return userService.sendEmailCode(email,type);
    }

    /**
     * 注册
     * @param request
     * @param registerDto
     * @return
     */
    @PostMapping("/register")
    @GlobalInterceptor(checkParam = true)
    public Result register(HttpServletRequest request,@RequestBody @ParamCheck(required = true) RegisterDto registerDto) {
        return userService.register(request,registerDto);
    }


    @PostMapping("/login")
    @GlobalInterceptor(checkParam = true)
    public Result login(HttpServletRequest request, @RequestBody @ParamCheck(required = true) LoginDto loginDto) {
        return userService.login(request,loginDto);
    }


    /**
     * 重置密码
     * @param resetPwdDto
     * @return
     */
    @PostMapping(" /resetPwd")
    @GlobalInterceptor(checkLogin = true,checkParam = true)
    public Result resetPwd(@RequestBody @ParamCheck(required = true) ResetPwdDto resetPwdDto) {
        return userService.resetPwd(resetPwdDto);
    }


    /**
     *
     * 获取用户信息
     * @return
     */
    @GetMapping("/getUserInfo")
    @GlobalInterceptor(checkLogin = true)
    public Result getUserinfo(){
        return Result.success(UserHolder.getUser());
    }


    /**
     * 退出登录
     * @return
     */
    @GetMapping("/logout")
    @GlobalInterceptor(checkLogin = true)
    public Result logout(HttpServletRequest request){
        return userService.logout(request);
    }




}
