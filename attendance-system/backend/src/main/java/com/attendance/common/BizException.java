package com.attendance.common;

/**
 * 业务异常：用于把可预期的错误（如"人脸未录入""今日已打卡"）直接返回给前端
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(400, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
