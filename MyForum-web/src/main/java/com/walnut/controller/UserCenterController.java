package com.walnut.controller;

import com.walnut.annotation.GlobalInterceptor;
import com.walnut.annotation.ParamCheck;
import com.walnut.pojo.result.Result;
import com.walnut.service.UserCenterService;
import jakarta.annotation.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * @Author walnut
 * @Date 2025/8/8 16:54
 * @说明 用户中心
 */

@RestController
@RequestMapping("/ucenter")
public class UserCenterController {

    @Resource
    private UserCenterService ucenterService;

    @GetMapping("/getUserInfo")
    public Result getUserInfo(@RequestParam(name = "userId") String userId) {
        return ucenterService.getUserInfo(userId);
    }

    /**
     * 查询用户积分
     * @param pageNo
     * @param createTimeStart
     * @param createTimeEnd
     * @return
     */
    @GetMapping("/loadUserIntegralRecord")
    @GlobalInterceptor(checkLogin = true)
    public Result loadUserIntegralRecord(
            @RequestParam(name = "pageNo",defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageNo",defaultValue = "20") Integer pageSize,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDateTime createTimeStart,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDateTime createTimeEnd
    ) {
        return ucenterService.loadUserIntegralRecord(pageNo,pageSize,createTimeStart,createTimeEnd);
    }


    /**
     * 获取用户消息数
     * @return
     */
    @GetMapping("/getMessageCount")
    @GlobalInterceptor(checkLogin = true)
    public Result getMessageCount() {
        return ucenterService.getMessageCount();
    }


    @GetMapping("/loadMessageList")
    @GlobalInterceptor(checkLogin = true)
    public Result loadMessageList(
            @ParamCheck(required = true) Integer code,
            @RequestParam(name = "pageNo",defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageNo",defaultValue = "20") Integer pageSize
    ) {
        return ucenterService.loadMessageList(code,pageNo,pageSize);

    }


}
