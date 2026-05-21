package com.example.demo.service;

import com.example.demo.dto.CreateUserRequest;
import com.example.demo.dto.PageRequest;
import com.example.demo.exception.AppExceptions.BadRequestException;
import com.example.demo.exception.AppExceptions.ConflictException;
import com.example.demo.exception.AppExceptions.NotFoundException;
import com.example.demo.model.User;
import com.example.demo.repository.GroupRepository;
import com.example.demo.repository.UserGroupRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.response.GroupResponse;
import com.example.demo.response.PageResponse;
import com.example.demo.response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final UserGroupRepository userGroupRepository;
    private final PasswordEncoder passwordEncoder;

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    public UserResponse createUser(CreateUserRequest request) {
        // 1. Kiểm tra username trùng
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Tên đăng nhập '" + request.getUsername() + "' đã tồn tại!");
        }

        // 2. Kiểm tra email trùng
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email '" + request.getEmail() + "' đã tồn tại!");
        }

        // 3. Tạo và lưu user mới
        User newUser = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .isActive(true)
                .build();

        User saved = userRepository.save(newUser);

        // 4. Gán vào các group nếu Admin truyền groupIds
        if (request.getGroupIds() != null && !request.getGroupIds().isEmpty()) {
            for (Long groupId : request.getGroupIds()) {
                // Validate group tồn tại trước khi gán
                groupRepository.findById(groupId)
                        .orElseThrow(() -> NotFoundException.group(groupId));
                userGroupRepository.save(saved.getId(), groupId);
            }
        }

        // 5. Trả về UserResponse kèm danh sách group
        List<GroupResponse> groups = groupRepository.findByUserId(saved.getId())
                .stream().map(GroupResponse::from).toList();

        return UserResponse.from(saved, groups);
    }

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> NotFoundException.user(id));

        List<GroupResponse> groups = groupRepository.findByUserId(id)
                .stream().map(GroupResponse::from).toList();

        return UserResponse.from(user, groups);
    }

    public PageResponse<UserResponse> getAllUsersPaged(PageRequest pageRequest) {
        List<UserResponse> content = userRepository.findAllPaged(pageRequest)
                .stream()
                .map(UserResponse::from)
                .toList();

        long totalElements = userRepository.countAll();

        return PageResponse.of(content, pageRequest.getPage(), pageRequest.getSize(), totalElements);
    }

    public List<UserResponse> getActiveUsers() {
        return userRepository.findByIsActive(true).stream()
                .map(UserResponse::from)
                .toList();
    }

    public List<UserResponse> getDisabledUsers() {
        return userRepository.findByIsActive(false).stream()
                .map(UserResponse::from)
                .toList();
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    public UserResponse updateUser(Long id, CreateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> NotFoundException.user(id));

        // Kiểm tra email mới có bị trùng với user khác không
        if (!user.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email '" + request.getEmail() + "' đã được sử dụng!");
        }

        User updated = User.builder()
                .id(user.getId())
                .username(user.getUsername()) // username không đổi
                .email(request.getEmail())
                .password(user.getPassword()) // password không đổi ở đây
                .fullName(request.getFullName())
                .isActive(user.getIsActive())
                .build();

        userRepository.update(updated);

        List<GroupResponse> groups = groupRepository.findByUserId(id)
                .stream().map(GroupResponse::from).toList();

        return UserResponse.from(updated, groups);
    }

    // ----------------------------------------------------------------
    // SOFT DELETE / ENABLE
    // ----------------------------------------------------------------

    public String softDeleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> NotFoundException.user(id));

        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new BadRequestException("Người dùng này vốn đã bị vô hiệu hóa rồi!");
        }

        User deactivated = User.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .fullName(user.getFullName())
                .isActive(false)
                .build();

        userRepository.update(deactivated);
        return "Đã vô hiệu hóa người dùng '" + user.getUsername() + "' thành công.";
    }

    public String enableUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> NotFoundException.user(id));

        if (Boolean.TRUE.equals(user.getIsActive())) {
            throw new BadRequestException("Người dùng này vốn đã đang hoạt động rồi!");
        }

        User activated = User.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .fullName(user.getFullName())
                .isActive(true)
                .build();

        userRepository.update(activated);
        return "Đã kích hoạt tài khoản cho '" + user.getUsername() + "' thành công.";
    }

    // ----------------------------------------------------------------
    // HARD DELETE
    // ----------------------------------------------------------------

    public void hardDeleteUser(Long id) {
        userRepository.findById(id)
                .orElseThrow(() -> NotFoundException.user(id));
        // Xóa khỏi tất cả group trước (phòng khi DB không có CASCADE)
        userGroupRepository.deleteAllByUserId(id);
        userRepository.deleteById(id);
    }
}