package com.example.simple_template.config;

import com.example.simple_template.common.util.R;
import com.example.simple_template.exception.OwnException;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

//@RestControllerAdvice注解是Spring MVC和Spring Boot应用程序中用于定义全局异常处理类的注解，它是@ControllerAdvice注解的特殊版本，用于RESTful风格的应用程序。
//@RestControllerAdvice可以捕获整个应用程序中抛出的异常，并对它们进行处理。这样可以实现在整个应用程序范围内统一处理异常的目标；
// @Slf4j：Lombok 注解，自动生成日志对象 log（等价于 private static final Logger log = LoggerFactory.getLogger(本类.class)），
// 之后可直接写 log.error(...)/log.info(...)
@Slf4j
// @RestControllerAdvice：全局异常/全局数据处理类，= @ControllerAdvice + @ResponseBody，
// 作用范围内（默认整个应用）抛出的异常都会被这里的方法接住
@RestControllerAdvice
public class ExceptionAdvice {

    // @ExceptionHandler：声明该方法处理哪类异常，value 写 Exception.class 表示兜底处理所有未被更具体 handler
    // 捕获的异常
    @ExceptionHandler(Exception.class)
    // @ResponseStatus：强制把 HTTP 响应状态码设为指定值，
    // 注意：这里统一设成了 500，所以即使内部按 401/403 返回业务码，HTTP 层仍是 500
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    // @ResponseBody：把返回的 R 对象序列化为 JSON 写入响应体（类上已有 @RestControllerAdvice，此处属于冗余写法）
    @ResponseBody
    public R<Void> exceptionhandler(Exception e) {
        log.error("执行异常", e);
        // 后端自定义的数据校验异常
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException exception = (MethodArgumentNotValidException) e;
            return R.error(exception.getBindingResult().getFieldError().getDefaultMessage());
        } else if (e instanceof OwnException) {
            OwnException ownException = (OwnException) e;
            return R.error(ownException.getCode(), ownException.getMsg());
        } else if (e instanceof MissingServletRequestParameterException ||
                e instanceof MethodArgumentTypeMismatchException || e instanceof HandlerMethodValidationException ||
                e instanceof ConstraintViolationException || e instanceof HttpMessageNotReadableException) {
            return R.error(400, "参数校验失败");
        } else if (e instanceof AuthenticationException) {
            return R.error(401, "You are not authenticated");
        } else if (e instanceof AccessDeniedException) {
            return R.error(403, "You do not have the required permissions");
        } else {
            return R.error("Backend execution error");
        }
    }
}
