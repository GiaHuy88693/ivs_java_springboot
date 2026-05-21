package com.example.demo.service;

import com.example.demo.dto.ChangePasswordRequest;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RefreshTokenRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.exception.AppExceptions.*; // wildcard — lấy hết nested class trong 1 dòng
import com.example.demo.model.RefreshToken;
import com.example.demo.model.User;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.response.AuthResponse;
import com.example.demo.response.UserResponse;
import com.example.demo.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Tên đăng nhập hoặc mật khẩu không chính xác!"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Tên đăng nhập hoặc mật khẩu không chính xác!");
        }

        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new UnauthorizedException("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ Admin!");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(user.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUsername());
        refreshTokenRepository.save(user.getId(), refreshToken, jwtTokenProvider.getRefreshTokenExpiration());
        return AuthResponse.of(accessToken, refreshToken, UserResponse.from(user));
    }

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Tên đăng nhập '" + request.getUsername() + "' đã có người sử dụng!");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email '" + request.getEmail() + "' đã có người sử dụng!");
        }

        User newUser = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .isActive(true)
                .build();

        User saved = userRepository.save(newUser);
        return UserResponse.from(saved);
    }

    // ----------------------------------------------------------------
    // REFRESH TOKEN
    // ----------------------------------------------------------------
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Refresh token không hợp lệ!"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.deleteByToken(request.getRefreshToken());
            throw new UnauthorizedException("Refresh token đã hết hạn. Vui lòng đăng nhập lại!");
        }

        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng!"));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new UnauthorizedException("Tai khoan cua ban da bi khoa!");
        }

        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getUsername());
        return AuthResponse.of(newAccessToken, request.getRefreshToken(), UserResponse.from(user));
    }

    // ----------------------------------------------------------------
    // LOGOUT
    // ----------------------------------------------------------------
    public String logout(RefreshTokenRequest request) {
        refreshTokenRepository.deleteByToken(request.getRefreshToken());
        return "Đăng xuất thành công!";
    }

    public String changePassword(ChangePasswordRequest request) {
        String currentUsername = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng!"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BadRequestException("Mật khẩu cũ không chính xác!");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Xác nhận mật khẩu mới không khớp!");
        }

        userRepository.updatePassword(user.getId(), passwordEncoder.encode(request.getNewPassword()));
        return "Đổi mật khẩu thành công!";
    }
}