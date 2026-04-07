package com.wyx.device_system_back;

public class Response<T> {
    private boolean success;    // 请求是否成功
    private String message;     // 响应消息
    private String code;        // 响应代码
    private T data;             // 响应数据
    private Long timestamp;     // 时间戳

    // 默认构造方法
    public Response() {
        this.timestamp = System.currentTimeMillis();
    }

    // 成功响应 - 有数据
    public static <T> Response<T> success(T data) {
        Response<T> response = new Response<>();
        response.setSuccess(true);
        response.setCode("200");
        response.setMessage("成功");
        response.setData(data);
        return response;
    }

    // 成功响应 - 无数据（只有消息）
    public static <T> Response<T> success(String message) {
        Response<T> response = new Response<>();
        response.setSuccess(true);
        response.setCode("200");
        response.setMessage(message);
        return response;
    }

    // 成功响应 - 有数据和自定义消息
    public static <T> Response<T> success(T data, String message) {
        Response<T> response = new Response<>();
        response.setSuccess(true);
        response.setCode("200");
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    // 失败响应
    public static <T> Response<T> error(String code, String message) {
        Response<T> response = new Response<>();
        response.setSuccess(false);
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    // 失败响应 - 使用常见错误码
    public static <T> Response<T> error(String message) {
        return error("500", message);
    }

    // 快速创建常见错误
    public static <T> Response<T> notFound(String message) {
        return error("404", message);
    }

    public static <T> Response<T> badRequest(String message) {
        return error("400", message);
    }

    public static <T> Response<T> unauthorized(String message) {
        return error("401", message);
    }

    public static <T> Response<T> forbidden(String message) {
        return error("403", message);
    }

    // Getter和Setter
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}