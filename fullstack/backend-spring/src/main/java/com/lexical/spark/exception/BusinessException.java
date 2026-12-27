package com.lexical.spark.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BusinessException extends RuntimeException {
    private final int code;
    private final HttpStatus httpStatus;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }

    public BusinessException(int code, HttpStatus httpStatus, String message) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public static BusinessException notFound(String msg) {
        return new BusinessException(404, HttpStatus.NOT_FOUND, msg);
    }

    public static BusinessException unauthorized(String msg) {
        return new BusinessException(401, HttpStatus.UNAUTHORIZED, msg);
    }

    public static BusinessException badRequest(String msg) {
        return new BusinessException(400, HttpStatus.BAD_REQUEST, msg);
    }

    public static BusinessException conflict(String msg) {
        return new BusinessException(409, HttpStatus.CONFLICT, msg);
    }

    public static BusinessException serviceUnavailable(String msg) {
        return new BusinessException(503, HttpStatus.SERVICE_UNAVAILABLE, msg);
    }
}
