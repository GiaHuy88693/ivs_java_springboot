package com.example.demo.dto;

import com.example.demo.model.GroupPermission.AccessLevel;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignPermissionRequest {

    @NotNull(message = "Permission ID không được để trống")
    private Long permissionId;

    @NotNull(message = "Access level không được để trống")
    private AccessLevel accessLevel; // VIEW hoặc EDIT
}