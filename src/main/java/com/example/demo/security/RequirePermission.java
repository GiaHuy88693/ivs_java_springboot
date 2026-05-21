package com.example.demo.security;

import com.example.demo.model.GroupPermission.AccessLevel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Đánh dấu endpoint cần kiểm tra quyền.
 *
 * Cách dùng:
 * 
 * @RequirePermission(screen = "USER_MANAGEMENT", level = AccessLevel.EDIT)
 *
 *                           PermissionSeeder sẽ scan annotation này lúc app
 *                           khởi động
 *                           để tự động seed screen_code vào bảng permissions.
 *
 *                           PermissionInterceptor sẽ đọc annotation này lúc
 *                           runtime
 *                           để kiểm tra user có đủ quyền gọi endpoint không.
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME) // Giữ lại lúc runtime để Spring đọc được
public @interface RequirePermission {

    /**
     * Mã màn hình — khớp với cột screen_code trong bảng permissions.
     * Convention: CHỮ_HOA_SNAKE_CASE, ví dụ: USER_MANAGEMENT, REPORT_VIEW
     */
    String screen();

    /**
     * Mức quyền tối thiểu cần có.
     * VIEW: chỉ xem — GET endpoints
     * EDIT: thêm/sửa/xóa — POST, PUT, DELETE endpoints
     */
    AccessLevel level() default AccessLevel.VIEW;

    /**
     * Tên hiển thị thân thiện — dùng làm screen_name khi seed vào DB.
     * Nếu không khai báo, seeder sẽ tự convert từ screen_code:
     * USER_MANAGEMENT → User Management
     * Khai báo khi muốn tên tiếng Việt hoặc tên tùy chỉnh:
     * screenName = "Quản lý người dùng"
     */
    String screenName() default "";

    /**
     * Module phân nhóm các màn hình liên quan.
     * Ví dụ: ADMIN, REPORT, INVENTORY
     * Dùng để lọc permissions theo module trong UI.
     */
    String module() default "GENERAL";
}