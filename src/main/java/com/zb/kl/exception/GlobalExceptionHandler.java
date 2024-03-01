package com.zb.kl.exception;

import com.zb.kl.common.APIResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @author: guo hao
 * @date: 2024/1/10 18:49
 * @description: 全局异常处理器
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ResponseBody
    @ExceptionHandler(GlobalException.class)
    public APIResponse<Object> handleException(GlobalException e) {
        return APIResponse.failure(e.getCode(), e.getMsg(), e.getData());
    }

}
