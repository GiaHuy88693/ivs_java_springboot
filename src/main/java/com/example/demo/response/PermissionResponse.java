package com.example.demo.response;

import com.example.demo.model.GroupPermission.AccessLevel;
import com.example.demo.model.Permission;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PermissionResponse {

    private Long id;
    private String screenCode;
    private String screenName;
    private String module;
    private String description;

    // accessLevel chỉ có giá trị khi response này nằm trong GroupResponse
    // (để biết group có VIEW hay EDIT quyền đó)
    private AccessLevel accessLevel;

    // ----------------------------------------------------------------
    // Factory method — không kèm accessLevel
    // (dùng khi list toàn bộ permissions trong hệ thống)
    // ----------------------------------------------------------------
    public static PermissionResponse from(Permission permission) {
        return PermissionResponse.builder()
                .id(permission.getId())
                .screenCode(permission.getScreenCode())
                .screenName(permission.getScreenName())
                .module(permission.getModule())
                .description(permission.getDescription())
                .build();
    }

    // ----------------------------------------------------------------
    // Factory method — kèm accessLevel
    // (dùng khi hiển thị quyền của một group cụ thể)
    // ----------------------------------------------------------------
    public static PermissionResponse from(Permission permission, AccessLevel accessLevel) {
        return PermissionResponse.builder()
                .id(permission.getId())
                .screenCode(permission.getScreenCode())
                .screenName(permission.getScreenName())
                .module(permission.getModule())
                .description(permission.getDescription())
                .accessLevel(accessLevel)
                .build();
    }
}