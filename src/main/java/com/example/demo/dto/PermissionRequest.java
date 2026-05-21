package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PermissionRequest {

    @NotBlank(message = "Screen code không được để trống")
    @NotNull
    @Pattern(regexp = "^[A-Z_]+$", message = "Screen code chỉ gồm chữ HOA và dấu gạch dưới, ví dụ: USER_MANAGEMENT")
    private String screenCode;

    @NotBlank(message = "Screen name không được để trống")
    @NotNull
    private String screenName;

    private String module;

    private String description;
}