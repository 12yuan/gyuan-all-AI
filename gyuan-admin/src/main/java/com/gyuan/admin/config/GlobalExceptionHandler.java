package com.gyuan.admin.config;

import com.gyuan.common.core.ApiResult;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, HttpMessageNotReadableException.class})
  public ApiResult<Void> handleBadRequest(Exception e){return ApiResult.fail(400,"bad_request");}
  @ExceptionHandler(Exception.class)
  public ApiResult<Void> handleAll(Exception e){return ApiResult.fail(500,"server_error");}
}
