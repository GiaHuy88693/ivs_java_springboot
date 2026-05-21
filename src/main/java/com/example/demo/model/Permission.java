package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Permission {
    private Long id;
    private String screenCode; // VD: USER_MANAGEMENT, REPORT_VIEW
    private String screenName; // VD: Quản lý người dùng
    private String module; // VD: ADMIN, REPORT
    private String description;
    private LocalDateTime createdAt;
}
