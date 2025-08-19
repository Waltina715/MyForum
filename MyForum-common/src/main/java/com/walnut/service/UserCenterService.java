package com.walnut.service;

import com.walnut.pojo.result.Result;

import java.time.LocalDateTime;

/**
 * @Author walnut
 * @Date 2025/8/8 16:57
 */
public interface UserCenterService {
    Result getUserInfo(String userId);

    Result loadUserIntegralRecord(Integer pageNo, Integer pageSize,LocalDateTime createTimeStart, LocalDateTime createTimeEnd);

    Result getMessageCount();

    Result loadMessageList(Integer code, Integer pageNo, Integer pageSize);
}
