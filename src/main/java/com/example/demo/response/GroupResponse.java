package com.example.demo.response;

import com.example.demo.model.Group;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class GroupResponse {

    private Long id;
    private String name;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;

    // Danh sách permission group được phép
    private List<PermissionResponse> permissions;

    // ----------------------------------------------------------------
    // Factory method — không kèm permissions
    // ----------------------------------------------------------------
    public static GroupResponse from(Group group) {
        return GroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .isActive(group.getIsActive())
                .createdAt(group.getCreatedAt())
                .build();
    }

    // ----------------------------------------------------------------
    // Factory method — kèm danh sách permissions
    // ----------------------------------------------------------------
    public static GroupResponse from(Group group, List<PermissionResponse> permissions) {
        return GroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .isActive(group.getIsActive())
                .createdAt(group.getCreatedAt())
                .permissions(permissions)
                .build();
    }
}