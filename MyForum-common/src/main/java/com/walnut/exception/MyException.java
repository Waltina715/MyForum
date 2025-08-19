package com.walnut.exception;

/**
 * @Author walnut
 * @Date 2025/8/1 12:00
 */
public class MyException extends RuntimeException {

    public MyException() {
    }
    public MyException(String message) {
        super(message);
    }
}
