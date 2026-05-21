package com.example.demo.service;

import com.example.demo.dto.PageRequest;
import com.example.demo.dto.PermissionRequest;
import com.example.demo.exception.AppExceptions.*; // wildcard — lấy hết nested class trong 1 dòng
import com.example.demo.model.Permission;
import com.example.demo.repository.GroupPermissionRepository;
import com.example.demo.repository.PermissionRepository;
import com.example.demo.response.PageResponse;
import com.example.demo.response.PermissionResponse;
import com.example.demo.response.UserResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final GroupPermissionRepository groupPermissionRepository;

    public PermissionResponse createPermission(PermissionRequest request) {
        if (permissionRepository.existsByScreenCode(request.getScreenCode())) {
            throw new ConflictException("Screen code '" + request.getScreenCode() + "' đã tồn tại!");
        }

        Permission permission = Permission.builder()
                .screenCode(request.getScreenCode())
                .screenName(request.getScreenName())
                .module(request.getModule())
                .description(request.getDescription())
                .build();

        Permission saved = permissionRepository.save(permission);
        return PermissionResponse.from(saved);
    }

    public PageResponse<PermissionResponse> getAllPermissions(PageRequest pageRequest) {
        List<PermissionResponse> content = permissionRepository.findAll(pageRequest)
                .stream()
                .map(PermissionResponse::from)
                .toList();

        long totalElements = permissionRepository.countAll();

        return PageResponse.of(content, pageRequest.getPage(), pageRequest.getSize(), totalElements);
    }

    public List<PermissionResponse> getPermissionsByModule(String module) {
        return permissionRepository.findByModule(module).stream()
                .map(PermissionResponse::from)
                .toList();
    }

    public PermissionResponse getPermissionById(Long id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> NotFoundException.permission(id));
        return PermissionResponse.from(permission);
    }

    public PermissionResponse getPermissionByScreenCode(String screenCode) {
        Permission permission = permissionRepository.findByScreenCode(screenCode)
                .orElseThrow(() -> NotFoundException.permissionByScreenCode(screenCode));
        return PermissionResponse.from(permission);
    }

    public List<PermissionResponse> getPermissionsByUserId(Long userId) {
        return permissionRepository.findByUserId(userId).stream()
                .map(PermissionResponse::from)
                .toList();
    }

    public boolean hasPermission(Long userId, String screenCode,
            com.example.demo.model.GroupPermission.AccessLevel requiredLevel) {
        return groupPermissionRepository.hasPermission(userId, screenCode, requiredLevel);
    }

    public PermissionResponse updatePermission(Long id, PermissionRequest request) {
        Permission existing = permissionRepository.findById(id)
                .orElseThrow(() -> NotFoundException.permission(id));

        Permission updated = Permission.builder()
                .id(existing.getId())
                .screenCode(existing.getScreenCode())
                .screenName(request.getScreenName())
                .module(request.getModule())
                .description(request.getDescription())
                .build();

        permissionRepository.update(updated);
        return PermissionResponse.from(updated);
    }

    public void deletePermission(Long id) {
        permissionRepository.findById(id)
                .orElseThrow(() -> NotFoundException.permission(id));

        permissionRepository.deleteById(id);
    }
}