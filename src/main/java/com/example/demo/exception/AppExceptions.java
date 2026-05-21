package com.example.demo.exception;

/**
 * Gom toàn bộ custom exception vào 1 file duy nhất bằng nested static class.
 *
 * Cách dùng ở Service/Handler:
 * import com.example.demo.exception.AppExceptions.*; // wildcard — gọn nhất
 *
 * Sau đó dùng bình thường:
 * throw new NotFoundException("...");
 * throw NotFoundException.user(id);
 * throw new ConflictException("...");
 */
public class AppExceptions {

    // ----------------------------------------------------------------
    // 404 — Không tìm thấy resource
    // ----------------------------------------------------------------
    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) {
            super(message);
        }

        public static NotFoundException user(Long id) {
            return new NotFoundException("Không tìm thấy người dùng ID: " + id);
        }

        public static NotFoundException group(Long id) {
            return new NotFoundException("Không tìm thấy nhóm ID: " + id);
        }

        public static NotFoundException permission(Long id) {
            return new NotFoundException("Không tìm thấy permission ID: " + id);
        }

        public static NotFoundException permissionByScreenCode(String screenCode) {
            return new NotFoundException("Không tìm thấy screen code: " + screenCode);
        }
    }

    // ----------------------------------------------------------------
    // 409 — Conflict, dữ liệu đã tồn tại
    // ----------------------------------------------------------------
    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    // ----------------------------------------------------------------
    // 400 — Bad request, dữ liệu không hợp lệ
    // ----------------------------------------------------------------
    public static class BadRequestException extends RuntimeException {
        public BadRequestException(String message) {
            super(message);
        }
    }

    // ----------------------------------------------------------------
    // 401 — Chưa đăng nhập hoặc token hết hạn
    // ----------------------------------------------------------------
    public static class UnauthorizedException extends RuntimeException {
        public UnauthorizedException(String message) {
            super(message);
        }
    }
}