package com.walnut.pojo.result;

import lombok.Data;

/**
 * @Author walnut
 * @Date 2025/7/27 23:32
 */


@Data
public class Result<T> {

    //状态，sucess表示成功，error表示失败
    private String status;

    //状态码
    private Integer code;

    //返回结果
    private T data;

    //信息
    private String msg;


    //成功
    public static <T> Result<T> success(T data){
        Result<T> result = new Result<>();
        result.data = data;
        result.code = 200;
        result.msg = "请求成功";
        result.status = "success";
        return result;
    }

    public static Result success(){
        Result result = new Result();
        result.data = null;
        result.code = 200;
        result.msg = "请求成功";
        result.status = "success";
        return result;
    }

    public static <T> Result<T> fail(String msg){
        Result<T> result = new Result<T>();
        result.msg = msg;
        result.code = 200;
        result.data = null;
        result.status = "error";
        return result;
    }

}
