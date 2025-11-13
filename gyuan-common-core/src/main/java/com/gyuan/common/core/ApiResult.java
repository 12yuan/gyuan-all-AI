package com.gyuan.common.core;

public class ApiResult<T> {
  private Integer code;
  private String message;
  private T data;
  public Integer getCode(){return code;}
  public String getMessage(){return message;}
  public T getData(){return data;}
  public void setCode(Integer code){this.code=code;}
  public void setMessage(String message){this.message=message;}
  public void setData(T data){this.data=data;}
  public static <T> ApiResult<T> ok(T data){ApiResult<T> r=new ApiResult<>();r.code=0;r.message="ok";r.data=data;return r;}
  public static <T> ApiResult<T> fail(Integer code,String message){ApiResult<T> r=new ApiResult<>();r.code=code;r.message=message;return r;}
}
