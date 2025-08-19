package com.walnut.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.walnut.pojo.entity.UserInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author walnut
 * @Date 2025/7/27 23:19
 */

@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {
}
