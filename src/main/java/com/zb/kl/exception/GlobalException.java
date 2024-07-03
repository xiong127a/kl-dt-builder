package com.zb.kl.exception;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.text.MessageFormat;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/10 18:49
 * @description: 全局异常
 */
@Slf4j
@Data
public class GlobalException extends RuntimeException {

    private static final long serialVersionUID = -422724796659486628L;

    private Integer code;

    private String msg;

    private transient Map<String, Object> data;

    public GlobalException(ResponseEnum responseEnum) {
        this(responseEnum.getCode(), responseEnum.getZhMsg());
    }

    public GlobalException(ResponseEnum responseEnum, Object...params) {
        this(responseEnum.getCode(), MessageFormat.format(responseEnum.getZhMsg(), params));
    }

    public GlobalException(ResponseEnum responseEnum, Exception e, Object...params) {
        this(responseEnum.getCode(), MessageFormat.format(responseEnum.getZhMsg(), params), e);
    }

    public GlobalException(String msg) {
        this(ResponseEnum.FAILED.getCode(), msg);
    }

    public GlobalException(Exception e) {
        this(ResponseEnum.FAILED.getCode(), e.getMessage(), e);
    }

    public GlobalException(String msg, Exception e) {
        this(ResponseEnum.FAILED.getCode(), msg, e);
    }

    public GlobalException(Integer code, String msg) {
        this(code, msg, null);
    }

    public GlobalException(Integer code, String msg, Exception e) {
        this(code, msg, e, null);
    }

    public GlobalException(Integer code, String msg, Exception e, Map<String, Object> data) {
        super(msg, e);
        log.error(msg, e);
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

}
