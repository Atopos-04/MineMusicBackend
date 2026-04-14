package com.itheima.pojo;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code; // 1 成功, 0 失败
    private String msg;   // 错误信息
    private T data;       // 数据

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.data = data;
        result.code = 1;
        return result;
    }

    public static Result error(String msg) {
        Result result = new Result();
        result.msg = msg;
        result.code = 0;
        return result;
    }
}