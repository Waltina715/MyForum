package com.walnut.controller;

import com.walnut.annotation.GlobalInterceptor;
import com.walnut.annotation.ParamCheck;
import com.walnut.enums.Regex;
import com.walnut.pojo.dto.LoginDto;
import com.walnut.pojo.dto.RegisterDto;
import com.walnut.pojo.dto.ResetPwdDto;
import com.walnut.pojo.result.Result;
import com.walnut.service.UserService;
import com.walnut.utils.UserHolder;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * @Author walnut
 * @Date 2025/8/9 11:34
 */

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;


    /**
     * 加载用户列表
     * @param pageNo
     * @param pageSize
     * @param nickNameFuzzy
     * @param sex
     * @param status
     * @return
     */
    @GetMapping("/loadUserList")
    public Result loadUserList(
          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
          @RequestParam(name = "pageNo",defaultValue = "20") Integer pageSize,
          String nickNameFuzzy,
          Integer sex,
          Integer status
    ) {
        return userService.loadUserList(pageNo,pageSize,nickNameFuzzy,sex,status);
    }


    @GetMapping("/updateUserStatus")
    public Result updateUserStatus(@RequestParam(name = "status") Integer status,@RequestParam(name = "userId")Long userId){
        return userService.updateUserStatus(status,userId);
    }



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



    @PostMapping("/login")
    @GlobalInterceptor(checkParam = true)
    public Result login(HttpServletRequest request, @RequestBody @ParamCheck(required = true) LoginDto loginDto) {
        return userService.login(request,loginDto);
    }



    /**
     * 退出登录
     * @return
     */
    @GetMapping("/logout")
    public Result logout(HttpServletRequest request){
        return userService.logout(request);
    }


}
