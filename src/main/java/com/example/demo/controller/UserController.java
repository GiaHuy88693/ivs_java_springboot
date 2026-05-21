package com.example.demo.controller;

import com.example.demo.dto.CreateUserRequest;
import com.example.demo.dto.PageRequest;
import com.example.demo.response.PageResponse;
import com.example.demo.response.ResponseObject;
import com.example.demo.response.UserResponse;
import com.example.demo.security.RequirePermission;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequirePermission(screen = "USER_MANAGEMENT", screenName = "Quản lý nhân sự", module = "ADMIN")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    // POST /api/users
    @PostMapping
    public ResponseEntity<ResponseObject> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse newUser = userService.createUser(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ResponseObject("success", "Tạo người dùng thành công!", newUser));
    }

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    // GET /api/users — lấy tất cả (admin)
    @GetMapping
    public ResponseEntity<ResponseObject> getAllUsers(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        PageRequest pageRequest = PageRequest.of(page, size, sortBy, sortDir);
        PageResponse<UserResponse> result = userService.getAllUsersPaged(pageRequest);
        return ResponseObject.success(
                "Lấy danh sách thành công!",
                result.getContent(),
                result.getPagination());
    }

    // GET /api/users/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ResponseObject> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(new ResponseObject("success", "Lấy thông tin người dùng thành công!", user));
    }

    // GET /api/users/active
    @GetMapping("/active")
    public ResponseEntity<ResponseObject> getActiveUsers() {
        List<UserResponse> users = userService.getActiveUsers();
        return ResponseEntity.ok(new ResponseObject("success", "Danh sách người dùng đang hoạt động!", users));
    }

    // GET /api/users/disabled
    @GetMapping("/disabled")
    public ResponseEntity<ResponseObject> getDisabledUsers() {
        List<UserResponse> users = userService.getDisabledUsers();
        return ResponseEntity.ok(new ResponseObject("success", "Danh sách người dùng bị khóa!", users));
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    // PUT /api/users/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ResponseObject> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody CreateUserRequest request) {
        UserResponse updated = userService.updateUser(id, request);
        return ResponseEntity.ok(new ResponseObject("success", "Cập nhật người dùng thành công!", updated));
    }

    // PUT /api/users/{id}/disable — soft delete
    @PutMapping("/{id}/disable")
    public ResponseEntity<ResponseObject> disableUser(@PathVariable Long id) {
        String message = userService.softDeleteUser(id);
        return ResponseEntity.ok(new ResponseObject("success", message, null));
    }

    // PUT /api/users/{id}/enable — kích hoạt lại
    @PutMapping("/{id}/enable")
    public ResponseEntity<ResponseObject> enableUser(@PathVariable Long id) {
        String message = userService.enableUser(id);
        return ResponseEntity.ok(new ResponseObject("success", message, null));
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    // DELETE /api/users/{id} — hard delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseObject> deleteUser(@PathVariable Long id) {
        userService.hardDeleteUser(id);
        return ResponseEntity.ok(
                new ResponseObject("success", "Đã xóa vĩnh viễn người dùng ID: " + id, null));
    }
}