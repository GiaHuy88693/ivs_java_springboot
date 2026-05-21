package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GroupRequest {

    @NotBlank(message = "Tên group không được để trống")
    @Size(min = 2, max = 100, message = "Tên group phải từ 2-100 ký tự")
    private String name; // Đổi từ groupName -> name cho khớp với model Group.java

    private String description;
}