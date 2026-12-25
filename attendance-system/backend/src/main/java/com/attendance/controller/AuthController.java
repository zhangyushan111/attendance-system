package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.service.AuthService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginReq req) {
        return Result.ok(authService.login(req.getUsername(), req.getPassword()));
    }

    /** 首次部署后初始化管理员账号（库里已有同名账号会返回错误） */
    @PostMapping("/init-admin")
    public Result<Void> initAdmin(@RequestBody LoginReq req) {
        authService.initAdmin(req.getUsername(), req.getPassword());
        return Result.ok();
    }

    @Data
    public static class LoginReq {
        private String username;
        private String password;
    }
}
