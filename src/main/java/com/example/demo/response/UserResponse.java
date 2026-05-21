package com.example.demo.response;

import com.example.demo.model.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Danh sách group user đang thuộc về
    private List<GroupResponse> groups;

    // ----------------------------------------------------------------
    // Factory method — map từ User model, không kèm groups
    // (dùng khi chỉ cần thông tin cơ bản, không cần JOIN)
    // ----------------------------------------------------------------
    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    // ----------------------------------------------------------------
    // Factory method — map từ User model kèm danh sách groups
    // (dùng khi cần trả về full thông tin)
    // ----------------------------------------------------------------
    public static UserResponse from(User user, List<GroupResponse> groups) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .groups(groups)
                .build();
    }
}