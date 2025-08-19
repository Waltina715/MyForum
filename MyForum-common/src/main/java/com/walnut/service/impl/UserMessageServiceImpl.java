package com.walnut.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.walnut.mapper.UserMessageMapper;
import com.walnut.pojo.entity.UserMessage;
import com.walnut.service.IUserMessageService;
import org.springframework.stereotype.Service;

/**
 * @Author walnut
 * @Date 2025/8/8 17:48
 */

@Service
public class UserMessageServiceImpl extends ServiceImpl<UserMessageMapper, UserMessage> implements IUserMessageService {
}
