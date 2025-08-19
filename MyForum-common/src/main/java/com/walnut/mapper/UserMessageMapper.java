package com.walnut.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.walnut.pojo.entity.UserMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author walnut
 * @Date 2025/8/8 17:48
 */
@Mapper
public interface UserMessageMapper extends BaseMapper<UserMessage> {
}
