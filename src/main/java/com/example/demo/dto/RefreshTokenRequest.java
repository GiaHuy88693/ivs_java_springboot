package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// Request gửi lên khi muốn lấy access token mới
@Data
public class RefreshTokenRequest {

    @NotBlank(message = "Refresh token không được để trống")
    private String refreshToken;
}