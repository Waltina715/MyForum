package com.walnut.advance;

import com.walnut.exception.MyException;
import com.walnut.pojo.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @Author walnut
 * @Date 2025/8/1 18:21
 */

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler{


    @ExceptionHandler(MyException.class)
    public Result handleMyException(MyException e){
        e.printStackTrace();
        return Result.fail(e.getMessage());
    }


    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e){
        e.printStackTrace();
        return Result.fail(e.getMessage());
    }


}
