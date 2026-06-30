package com.petclinic.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Result<T> {

    private Integer code;
    private String message;
    private T data;

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // 成功（无返回数据）
    public static Result<Void> success() {
        return new Result<>(0, "success", null);
    }

    // 成功（有返回数据）
    public static <T> Result<T> success(T data) {
        return new Result<>(0, "success", data);
    }

    // 失败（无数据）
    public static Result<Void> error(String message) {
        return new Result<>(500, message, null);
    }

    public static Result<Void> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}

