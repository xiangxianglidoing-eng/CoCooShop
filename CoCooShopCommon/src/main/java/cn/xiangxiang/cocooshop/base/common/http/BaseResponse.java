package cn.xiangxiang.cocooshop.base.common.http;

import java.io.Serializable;

public class BaseResponse<T> implements Serializable {
    private final Integer code;
    private final String msg;
    private T data;

    public BaseResponse(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public BaseResponse(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static BaseResponse<Void> success() {
        return new BaseResponse<>(200, "success");
    }

    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(200, "success", data);
    }

    public static BaseResponse<Void> error() {
        return new BaseResponse<>(500, "fail");
    }

    public static BaseResponse<Void> error(Integer code, String msg) {
        return new BaseResponse<>(code, msg);
    }


    public static <T> BaseResponse<T> build(Integer code, String msg, T data) {
        return new BaseResponse<>(code, msg, data);
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public T getData() {
        return data;
    }
}
