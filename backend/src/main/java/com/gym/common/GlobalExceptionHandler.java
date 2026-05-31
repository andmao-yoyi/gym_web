package com.gym.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Set<Integer> PASSTHROUGH_HTTP_CODES =
            new HashSet<>(Arrays.asList(400, 401, 403, 404, 409, 422, 429, 500, 502, 503));

    @ExceptionHandler(BizException.class)
    public ResponseEntity<R<?>> handleBiz(BizException e) {
        int code = e.getCode() == null ? 500 : e.getCode();
        HttpStatus status = PASSTHROUGH_HTTP_CODES.contains(code)
                ? HttpStatus.valueOf(code)
                : HttpStatus.OK;
        return ResponseEntity.status(status).body(R.fail(code, e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<?>> handleValid(MethodArgumentNotValidException e) {
        FieldError fe = e.getBindingResult().getFieldError();
        String msg = fe == null ? "参数校验失败" : (fe.getField() + " " + fe.getDefaultMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(R.badRequest(msg));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<R<?>> handleBind(BindException e) {
        FieldError fe = e.getBindingResult().getFieldError();
        String msg = fe == null ? "参数绑定失败" : (fe.getField() + " " + fe.getDefaultMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(R.badRequest(msg));
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<R<?>> handleParam(Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(R.badRequest(e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<?>> handleEx(Exception e) {
        log.error("unhandled exception", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(R.fail(500, e.getMessage()));
    }
}
