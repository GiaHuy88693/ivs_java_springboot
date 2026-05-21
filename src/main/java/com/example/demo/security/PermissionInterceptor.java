package com.example.demo.security;

import com.example.demo.model.GroupPermission.AccessLevel;
import com.example.demo.repository.GroupPermissionRepository;
import com.example.demo.response.ResponseObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * PermissionInterceptor — chạy SAU JwtAuthenticationFilter.
 *
 * Hỗ trợ 2 cấp annotation:
 *
 * ── Cấp 1: Method level (ưu tiên cao hơn) ──────────────────────────
 * Dùng khi method cần level khác với đa số trong Controller.
 *
 * @GetMapping("/{id}")
 * 
 * @RequirePermission(screen = "USER_MANAGEMENT", level = AccessLevel.EDIT)
 *                           public ResponseEntity<?> getById(...) { ... }
 *
 *                           ── Cấp 2: Class level (fallback khi method không có
 *                           annotation) ────
 *                           Dùng khi toàn bộ Controller thuộc cùng 1 screen.
 *                           Level được tự động suy ra từ HTTP method:
 *                           GET → VIEW
 *                           POST/PUT/PATCH/DELETE → EDIT
 *
 * @RestController
 * @RequirePermission(screen = "USER_MANAGEMENT", module = "ADMIN")
 *                           public class UserController { ... }
 *
 *                           ── Không có annotation → public endpoint, bỏ qua
 *                           kiểm tra ─────────
 *                           @PostMapping("/login")
 *                           public ResponseEntity<?> login(...) { ... } //
 *                           không cần @RequirePermission
 */
@Component
@RequiredArgsConstructor
public class PermissionInterceptor implements HandlerInterceptor {

    private final GroupPermissionRepository groupPermissionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        // Bỏ qua nếu không phải controller method (static resource, actuator...)
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // ── Bước 1: Xác định annotation và level cần dùng ──────────────

        RequirePermission methodAnnotation = handlerMethod.getMethodAnnotation(RequirePermission.class);
        RequirePermission classAnnotation = handlerMethod.getBeanType().getAnnotation(RequirePermission.class);

        String screen;
        AccessLevel level;

        if (methodAnnotation != null) {
            // Cấp 1: method annotation — dùng nguyên xi, không suy ra level
            screen = methodAnnotation.screen();
            level = methodAnnotation.level();

        } else if (classAnnotation != null) {
            // Cấp 2: class annotation — suy ra level từ HTTP method
            screen = classAnnotation.screen();
            level = inferLevelFromHttpMethod(request.getMethod());

        } else {
            // Không có annotation → public endpoint, cho qua
            return true;
        }

        // ── Bước 2: Lấy userId từ request attribute (JwtFilter đã set) ──

        Long userId = (Long) request.getAttribute("currentUserId");
        if (userId == null) {
            sendForbidden(response, "Bạn chưa đăng nhập hoặc token không hợp lệ!");
            return false;
        }

        // ── Bước 3: Kiểm tra quyền trong DB ────────────────────────────

        boolean hasAccess = groupPermissionRepository.hasPermission(userId, screen, level);

        if (!hasAccess) {
            sendForbidden(response,
                    "Bạn không có quyền " + level.name()
                            + " trên màn hình '" + screen + "'!");
            return false;
        }

        return true;
    }

    // ----------------------------------------------------------------
    // Suy ra AccessLevel từ HTTP method
    // GET, HEAD, OPTIONS → VIEW (đọc dữ liệu)
    // POST, PUT, PATCH, DELETE → EDIT (thay đổi dữ liệu)
    // ----------------------------------------------------------------
    private AccessLevel inferLevelFromHttpMethod(String httpMethod) {
        return switch (httpMethod.toUpperCase()) {
            case "GET", "HEAD", "OPTIONS" -> AccessLevel.VIEW;
            default -> AccessLevel.EDIT;
        };
    }

    // ----------------------------------------------------------------
    // Helper — trả JSON 403 thống nhất với EntryPoint
    // ----------------------------------------------------------------
    private void sendForbidden(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ResponseObject res = new ResponseObject("failed", message, null);
        objectMapper.writeValue(response.getOutputStream(), res);
    }
}