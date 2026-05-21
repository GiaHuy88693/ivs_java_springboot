package com.example.demo.service;

import com.example.demo.dto.AssignPermissionRequest;
import com.example.demo.dto.GroupRequest;
import com.example.demo.dto.PageRequest;
import com.example.demo.exception.AppExceptions.*; // wildcard — lấy hết nested class trong 1 dòng
import com.example.demo.model.Group;
import com.example.demo.model.GroupPermission;
import com.example.demo.model.Permission;
import com.example.demo.repository.GroupPermissionRepository;
import com.example.demo.repository.GroupRepository;
import com.example.demo.repository.PermissionRepository;
import com.example.demo.repository.UserGroupRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.response.GroupResponse;
import com.example.demo.response.PageResponse;
import com.example.demo.response.PermissionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final UserGroupRepository userGroupRepository;
    private final PermissionRepository permissionRepository;
    private final GroupPermissionRepository groupPermissionRepository;

    public GroupResponse createGroup(GroupRequest request) {
        if (groupRepository.existsByName(request.getName())) {
            throw new ConflictException("Tên nhóm '" + request.getName() + "' đã tồn tại!");
        }

        Group newGroup = Group.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isActive(true)
                .build();

        Group saved = groupRepository.save(newGroup);
        return GroupResponse.from(saved);
    }

    public PageResponse<GroupResponse> getAllGroups(PageRequest pageRequest) {
        List<GroupResponse> content = groupRepository.findAll(pageRequest).stream().map(GroupResponse::from).toList();
        long totalElements = groupRepository.countAll();
        return PageResponse.of(content, pageRequest.getPage(), pageRequest.getSize(), totalElements);
    }

    public GroupResponse getGroupById(Long id) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> NotFoundException.group(id));

        List<GroupPermission> groupPermissions = groupPermissionRepository.findByGroupId(id);
        List<PermissionResponse> permissionResponses = groupPermissions.stream()
                .map(gp -> {
                    Permission p = permissionRepository.findById(gp.getPermissionId())
                            .orElseThrow(() -> NotFoundException.permission(gp.getPermissionId()));
                    return PermissionResponse.from(p, gp.getAccessLevel());
                })
                .toList();

        return GroupResponse.from(group, permissionResponses);
    }

    public GroupResponse updateGroup(Long id, GroupRequest request) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> NotFoundException.group(id));

        if (!group.getName().equals(request.getName())
                && groupRepository.existsByName(request.getName())) {
            throw new ConflictException("Tên nhóm '" + request.getName() + "' đã được sử dụng!");
        }

        Group updated = Group.builder()
                .id(group.getId())
                .name(request.getName())
                .description(request.getDescription())
                .isActive(group.getIsActive())
                .build();

        groupRepository.update(updated);
        return GroupResponse.from(updated);
    }

    public void deleteGroup(Long id) {
        groupRepository.findById(id)
                .orElseThrow(() -> NotFoundException.group(id));

        userGroupRepository.deleteAllByGroupId(id);
        groupPermissionRepository.deleteAllByGroupId(id);
        groupRepository.deleteById(id);
    }

    public String assignUserToGroup(Long userId, Long groupId) {
        userRepository.findById(userId)
                .orElseThrow(() -> NotFoundException.user(userId));
        groupRepository.findById(groupId)
                .orElseThrow(() -> NotFoundException.group(groupId));

        if (userGroupRepository.existsByUserIdAndGroupId(userId, groupId)) {
            throw new ConflictException("User này đã thuộc nhóm rồi!");
        }

        userGroupRepository.save(userId, groupId);

        String username = userRepository.findById(userId).get().getUsername();
        String groupName = groupRepository.findById(groupId).get().getName();
        return "Đã đưa người dùng '" + username + "' vào nhóm '" + groupName + "'.";
    }

    public String removeUserFromGroup(Long userId, Long groupId) {
        if (!userGroupRepository.existsByUserIdAndGroupId(userId, groupId)) {
            throw new BadRequestException("User này không thuộc nhóm đó!");
        }
        userGroupRepository.deleteByUserIdAndGroupId(userId, groupId);
        return "Đã xóa user khỏi nhóm thành công.";
    }

    public GroupResponse assignPermission(Long groupId, AssignPermissionRequest request) {
        groupRepository.findById(groupId)
                .orElseThrow(() -> NotFoundException.group(groupId));
        permissionRepository.findById(request.getPermissionId())
                .orElseThrow(() -> NotFoundException.permission(request.getPermissionId()));

        if (groupPermissionRepository.existsByGroupIdAndPermissionId(groupId, request.getPermissionId())) {
            groupPermissionRepository.updateAccessLevel(groupId, request.getPermissionId(), request.getAccessLevel());
        } else {
            groupPermissionRepository.save(groupId, request.getPermissionId(), request.getAccessLevel());
        }

        return getGroupById(groupId);
    }

    public String revokePermission(Long groupId, Long permissionId) {
        if (!groupPermissionRepository.existsByGroupIdAndPermissionId(groupId, permissionId)) {
            throw new BadRequestException("Nhóm này không có quyền đó!");
        }
        groupPermissionRepository.deleteByGroupIdAndPermissionId(groupId, permissionId);
        return "Đã thu hồi quyền thành công.";
    }
}