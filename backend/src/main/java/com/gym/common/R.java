package com.gym.common;

import lombok.Data;

import java.io.Serializable;

@Data
public class R<T> implements Serializable {
    private Integer code;
    private String msg;
    private T data;

    public static <T> R<T> ok() { return build(200, "success", null); }
    public static <T> R<T> ok(T data) { return build(200, "success", data); }
    public static <T> R<T> ok(String msg, T data) { return build(200, msg, data); }
    public static <T> R<T> fail(String msg) { return build(500, msg, null); }
    public static <T> R<T> fail(Integer code, String msg) { return build(code, msg, null); }

    public static <T> R<T> badRequest(String msg) { return build(400, msg, null); }
    public static <T> R<T> unauthorized(String msg) { return build(401, msg, null); }
    public static <T> R<T> forbidden(String msg) { return build(403, msg, null); }
    public static <T> R<T> notFound(String msg) { return build(404, msg, null); }
    public static <T> R<T> conflict(String msg) { return build(409, msg, null); }

    private static <T> R<T> build(Integer code, String msg, T data) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }
}
