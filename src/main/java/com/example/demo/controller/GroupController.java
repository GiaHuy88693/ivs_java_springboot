package com.example.demo.controller;

import com.example.demo.dto.AssignPermissionRequest;
import com.example.demo.dto.GroupRequest;
import com.example.demo.dto.PageRequest;
import com.example.demo.model.GroupPermission.AccessLevel;
import com.example.demo.response.GroupResponse;
import com.example.demo.response.PageResponse;
import com.example.demo.response.ResponseObject;
import com.example.demo.security.RequirePermission;
import com.example.demo.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequirePermission(screen = "GROUP_MANAGEMENT", screenName = "Quản lý nhóm", module = "ADMIN")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    // POST /api/groups
    @PostMapping
    public ResponseEntity<ResponseObject> createGroup(@Valid @RequestBody GroupRequest request) {
        GroupResponse newGroup = groupService.createGroup(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ResponseObject("success", "Tạo nhóm thành công!", newGroup));
    }

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    // GET /api/groups
    @GetMapping
    public ResponseEntity<ResponseObject> getAllGroups(@RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        PageRequest pageRequest = PageRequest.of(page, size, sortBy, sortDir);
        PageResponse<GroupResponse> result = groupService.getAllGroups(pageRequest);
        return ResponseObject.success("Lấy danh sách thành công!",
                result.getContent(),
                result.getPagination());
    }

    // GET /api/groups/{id} — kèm danh sách permissions
    @GetMapping("/{id}")
    public ResponseEntity<ResponseObject> getGroupById(@PathVariable Long id) {
        GroupResponse group = groupService.getGroupById(id);
        return ResponseEntity.ok(new ResponseObject("success", "Lấy thông tin nhóm thành công!", group));
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    // PUT /api/groups/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ResponseObject> updateGroup(
            @PathVariable Long id,
            @Valid @RequestBody GroupRequest request) {
        GroupResponse updated = groupService.updateGroup(id, request);
        return ResponseEntity.ok(new ResponseObject("success", "Cập nhật nhóm thành công!", updated));
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    // DELETE /api/groups/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseObject> deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);
        return ResponseEntity.ok(
                new ResponseObject("success", "Đã xóa nhóm ID: " + id, null));
    }

    // ----------------------------------------------------------------
    // ASSIGN / REMOVE USER <-> GROUP
    // ----------------------------------------------------------------

    // POST /api/groups/{groupId}/users/{userId}
    @PostMapping("/{groupId}/users/{userId}")
    public ResponseEntity<ResponseObject> assignUser(
            @PathVariable Long groupId,
            @PathVariable Long userId) {
        String message = groupService.assignUserToGroup(userId, groupId);
        return ResponseEntity.ok(new ResponseObject("success", message, null));
    }

    // DELETE /api/groups/{groupId}/users/{userId}
    @DeleteMapping("/{groupId}/users/{userId}")
    public ResponseEntity<ResponseObject> removeUser(
            @PathVariable Long groupId,
            @PathVariable Long userId) {
        String message = groupService.removeUserFromGroup(userId, groupId);
        return ResponseEntity.ok(new ResponseObject("success", message, null));
    }

    // ----------------------------------------------------------------
    // ASSIGN / REVOKE PERMISSION <-> GROUP
    // ----------------------------------------------------------------

    // POST /api/groups/{groupId}/permissions
    @PostMapping("/{groupId}/permissions")
    @RequirePermission(screen = "PERMISSION_MANAGEMENT", screenName = "Quản lý phân quyền", module = "ADMIN", level = AccessLevel.EDIT)
    public ResponseEntity<ResponseObject> assignPermission(
            @PathVariable Long groupId,
            @Valid @RequestBody AssignPermissionRequest request) {
        GroupResponse updated = groupService.assignPermission(groupId, request);
        return ResponseEntity.ok(new ResponseObject("success", "Gán quyền thành công!", updated));
    }

    // DELETE /api/groups/{groupId}/permissions/{permissionId}
    @DeleteMapping("/{groupId}/permissions/{permissionId}")
    @RequirePermission(screen = "PERMISSION_MANAGEMENT", screenName = "Quản lý phân quyền", module = "ADMIN", level = AccessLevel.EDIT)
    public ResponseEntity<ResponseObject> revokePermission(
            @PathVariable Long groupId,
            @PathVariable Long permissionId) {
        String message = groupService.revokePermission(groupId, permissionId);
        return ResponseEntity.ok(new ResponseObject("success", message, null));
    }
}