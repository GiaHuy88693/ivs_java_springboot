package com.example.demo.controller;

import com.example.demo.dto.ChangePasswordRequest;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RefreshTokenRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.response.AuthResponse;
import com.example.demo.response.ResponseObject;
import com.example.demo.response.UserResponse;
import com.example.demo.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /api/auth/login — public
    @PostMapping("/login")
    public ResponseEntity<ResponseObject> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse result = authService.login(request);
        return ResponseObject.success("Đăng nhập thành công!", result);
    }

    // POST /api/auth/register — public
    @PostMapping("/register")
    public ResponseEntity<ResponseObject> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse result = authService.register(request);
        return ResponseObject.success("Đăng ký tài khoản thành công!", result);
    }

    // POST /api/auth/refresh
    // Client gọi khi access token hết hạn, gửi kèm refresh token
    @PostMapping("/refresh")
    public ResponseEntity<ResponseObject> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseObject.success("Làm mới token thành công!", response);
    }

    // POST /api/auth/logout
    // Xóa refresh token khỏi DB — access token tự hết hạn
    @PostMapping("/logout")
    public ResponseEntity<ResponseObject> logout(@Valid @RequestBody RefreshTokenRequest request) {
        String message = authService.logout(request);
        return ResponseObject.success(message, null);
    }

    // POST /api/auth/change-password — cần đăng nhập
    @PostMapping("/change-password")
    public ResponseEntity<ResponseObject> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        String message = authService.changePassword(request);
        return ResponseObject.success(message, null);
    }
}