package com.example.demo.security;

import com.example.demo.repository.GroupPermissionRepository;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final GroupPermissionRepository groupPermissionRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        try {
            // 1. Lấy JWT từ header Authorization
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                // 2. Lấy username từ token
                String username = tokenProvider.getUsernameFromJWT(jwt);

                // 3. Tìm user trong DB để lấy userId
                userRepository.findByUsername(username).ifPresent(user -> {
                    // 4. Load quyền từ DB (thay thế "Tạm thời chưa load Roles")
                    // Mỗi quyền được map thành GrantedAuthority theo format:
                    // SCREEN_CODE:ACCESS_LEVEL — ví dụ: USER_MANAGEMENT:EDIT
                    List<SimpleGrantedAuthority> authorities = groupPermissionRepository
                            .findByGroupId(user.getId()) // không dùng trực tiếp — xem bên dưới
                            .stream()
                            .map(gp -> new SimpleGrantedAuthority(
                                    gp.getPermissionId() + ":" + gp.getAccessLevel().name()))
                            .toList();

                    // 5. Tạo authentication với authorities đã load từ DB
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            username, null, authorities);
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));

                    // 6. Lưu userId vào request attribute để PermissionInterceptor dùng
                    // (tránh query DB lần nữa trong interceptor)
                    request.setAttribute("currentUserId", user.getId());

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                });
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}