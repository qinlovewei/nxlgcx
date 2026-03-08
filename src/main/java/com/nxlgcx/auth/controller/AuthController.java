package com.nxlgcx.auth.controller;

import com.nxlgcx.auth.dto.LoginReq;
import com.nxlgcx.auth.service.AuthService;
import com.nxlgcx.auth.vo.LoginResp;
import com.nxlgcx.auth.vo.MenuVO;
import com.nxlgcx.auth.vo.UserInfoVO;
import com.nxlgcx.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "认证模块")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "账号登录")
    public ApiResponse<LoginResp> login(@Valid @RequestBody LoginReq req) {
        return ApiResponse.success(authService.login(req));
    }

    @GetMapping("/me")
    @Operation(summary = "当前登录用户信息")
    public ApiResponse<UserInfoVO> me() {
        return ApiResponse.success(authService.me());
    }

    @GetMapping("/menus")
    @Operation(summary = "当前角色菜单")
    public ApiResponse<List<MenuVO>> menus() {
        return ApiResponse.success(authService.menus());
    }
}
