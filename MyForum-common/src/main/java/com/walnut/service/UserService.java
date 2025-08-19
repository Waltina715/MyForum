package com.walnut.service;

import com.walnut.exception.MyException;
import com.walnut.pojo.dto.LoginDto;
import com.walnut.pojo.dto.RegisterDto;
import com.walnut.pojo.dto.ResetPwdDto;
import com.walnut.pojo.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * @Author walnut
 * @Date 2025/7/29 17:16
 */

public interface UserService {
    ResponseEntity<Resource> createCodeImage(Integer type);

    Result sendEmailCode(String email, Integer type);

    Result register(HttpServletRequest request, RegisterDto registerDto);

    Result login(HttpServletRequest request, LoginDto loginDto);

    Result resetPwd(ResetPwdDto resetPwdDto);

    Result logout(HttpServletRequest request);

    Result loadUserList(Integer pageNo, Integer pageSize, String nickNameFuzzy, Integer sex, Integer status);

    Result updateUserStatus(Integer status, Long userId);
}
