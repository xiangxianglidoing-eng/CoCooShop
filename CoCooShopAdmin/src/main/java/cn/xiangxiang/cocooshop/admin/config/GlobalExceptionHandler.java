package cn.xiangxiang.cocooshop.admin.config;

import cn.xiangxiang.cocooshop.base.common.exception.BusinessException;
import cn.xiangxiang.cocooshop.base.common.http.BaseResponse;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice // 全局异常处理
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    public BaseResponse<Void> exceptionHandler(Exception e) {
        String message = e.getMessage();
        log.error(message, e);
        return BaseResponse.error();
    }

    @ExceptionHandler(value = BusinessException.class)
    public BaseResponse<Void> businessExceptionHandler(BusinessException e) {
        Integer code = e.getCode();
        String message = e.getMessage();
        log.error("errorCode: {}, errorMsg: {}", code, message, e);
        return BaseResponse.error(code, message);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public BaseResponse<Void> MethodArgumentNotValidExceptionHandler(MethodArgumentNotValidException e) {
        // 1. 获取BindingResult对象（包含所有校验错误）
        BindingResult bindingResult = e.getBindingResult();

        // 2. 解析字段错误信息
        Map<String, String> fieldErrors = new HashMap<>();
        List<FieldError> errors = bindingResult.getFieldErrors();
        for (FieldError error : errors) {
            String fieldName = error.getField(); // 校验失败的字段名（如"username"）
            String errorMsg = error.getDefaultMessage(); // 校验注解中的提示信息（如"用户名不能为空"）
            fieldErrors.put(fieldName, errorMsg);
        }

        log.error("参数错误", e);

        // 3. 构造统一响应
        return BaseResponse.error(10001, JSON.toJSONString(fieldErrors));
    }

}
