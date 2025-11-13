package com.gyuan.system.controller;

import com.gyuan.common.core.ApiResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("gyuan/admin-system")
public class AuthController {
  public static class LoginDTO { public String username; public String password; }
  public static class TokenVO { public String accessToken; public String refreshToken; }
  @PostMapping("/login")
  public ApiResult<TokenVO> login(@RequestBody LoginDTO dto){ TokenVO v=new TokenVO(); v.accessToken=""; v.refreshToken=""; return ApiResult.ok(v);} 
  @DeleteMapping("/logout")
  public ApiResult<Void> logout(){ return ApiResult.ok(null);} 
}
