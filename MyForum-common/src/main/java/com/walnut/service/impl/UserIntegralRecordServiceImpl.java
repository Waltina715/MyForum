package com.walnut.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.walnut.mapper.UserIntegralRecordMapper;
import com.walnut.pojo.entity.UserIntegralRecord;
import com.walnut.service.IUserIntegralRecordService;
import org.springframework.stereotype.Service;

/**
 * @Author walnut
 * @Date 2025/8/8 17:33
 */

@Service
public class UserIntegralRecordServiceImpl extends ServiceImpl<UserIntegralRecordMapper, UserIntegralRecord> implements IUserIntegralRecordService{
}
