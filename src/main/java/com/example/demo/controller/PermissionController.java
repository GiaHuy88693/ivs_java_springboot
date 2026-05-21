package com.example.demo.controller;

import com.example.demo.dto.PageRequest;
import com.example.demo.dto.PermissionRequest;
import com.example.demo.response.PageResponse;
import com.example.demo.response.PermissionResponse;
import com.example.demo.response.ResponseObject;
import com.example.demo.response.UserResponse;
import com.example.demo.service.PermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.security.RequirePermission;

import java.util.List;

@RestController
@RequirePermission(screen = "PERMISSION_MANAGEMENT", screenName = "Quản lý phân quyền", module = "ADMIN")
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    // POST /api/permissions
    // Sau khi có seeder, endpoint này chủ yếu dùng cho edge case
    // (thêm permission thủ công ngoài những gì code đã có)
    @PostMapping
    public ResponseEntity<ResponseObject> createPermission(
            @Valid @RequestBody PermissionRequest request) {
        PermissionResponse created = permissionService.createPermission(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ResponseObject("success", "Tạo permission thành công!", created));
    }

    // GET /api/permissions
    @GetMapping
    public ResponseEntity<ResponseObject> getAllPermissions(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        PageRequest pageRequest = PageRequest.of(page, size, sortBy, sortDir);
        PageResponse<PermissionResponse> result = permissionService.getAllPermissions(pageRequest);
        return ResponseObject.success(
                "Lấy danh sách thành công!",
                result.getContent(),
                result.getPagination());
    }

    // GET /api/permissions/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ResponseObject> getPermissionById(@PathVariable Long id) {
        PermissionResponse permission = permissionService.getPermissionById(id);
        return ResponseEntity.ok(
                new ResponseObject("success", "Lấy thông tin permission thành công!", permission));
    }

    // GET /api/permissions/module/{module}
    @GetMapping("/module/{module}")
    public ResponseEntity<ResponseObject> getByModule(@PathVariable String module) {
        List<PermissionResponse> permissions = permissionService.getPermissionsByModule(module);
        return ResponseEntity.ok(
                new ResponseObject("success", "Lấy permission theo module thành công!", permissions));
    }

    // GET /api/permissions/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<ResponseObject> getPermissionsByUser(@PathVariable Long userId) {
        List<PermissionResponse> permissions = permissionService.getPermissionsByUserId(userId);
        return ResponseEntity.ok(
                new ResponseObject("success", "Lấy quyền của user thành công!", permissions));
    }

    // PUT /api/permissions/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ResponseObject> updatePermission(
            @PathVariable Long id,
            @Valid @RequestBody PermissionRequest request) {
        PermissionResponse updated = permissionService.updatePermission(id, request);
        return ResponseEntity.ok(
                new ResponseObject("success", "Cập nhật permission thành công!", updated));
    }

    // DELETE /api/permissions/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseObject> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return ResponseEntity.ok(
                new ResponseObject("success", "Đã xóa permission ID: " + id, null));
    }
}