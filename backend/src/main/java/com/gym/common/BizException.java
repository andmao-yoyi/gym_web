package com.gym.common;

public class BizException extends RuntimeException {
    private Integer code = 500;
    public BizException(String msg) { super(msg); }
    public BizException(Integer code, String msg) { super(msg); this.code = code; }
    public Integer getCode() { return code; }
}
