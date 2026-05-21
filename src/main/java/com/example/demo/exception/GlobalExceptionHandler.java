package com.example.demo.exception;

import com.example.demo.exception.AppExceptions.BadRequestException;
import com.example.demo.exception.AppExceptions.ConflictException;
import com.example.demo.exception.AppExceptions.NotFoundException;
import com.example.demo.exception.AppExceptions.UnauthorizedException;
import com.example.demo.response.ResponseObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Bắt toàn bộ exception trong app và trả về JSON thống nhất.
 *
 * Thứ tự ưu tiên:
 * 1. Exception cụ thể (NotFoundException, UnauthorizedException...) → HTTP
 * status đúng
 * 2. MethodArgumentNotValidException → 400 + chi tiết lỗi từng field
 * 3. RuntimeException chung → 400
 * 4. Exception còn lại → 500
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ----------------------------------------------------------------
    // 1. Các custom exception — HTTP status rõ ràng
    // ----------------------------------------------------------------

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ResponseObject> handleNotFound(NotFoundException ex) {
        log.warn("[404] {}", ex.getMessage());
        // [SỬA] Dùng ResponseObject.error(status, message) thay vì
        // new ResponseObject("failed", ex.getMessage(), null)
        // để nhất quán với static factory pattern của ResponseObject
        return ResponseObject.error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ResponseObject> handleUnauthorized(UnauthorizedException ex) {
        log.warn("[401] {}", ex.getMessage());
        // [SỬA] Như trên
        return ResponseObject.error(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ResponseObject> handleConflict(ConflictException ex) {
        log.warn("[409] {}", ex.getMessage());
        // [SỬA] Như trên
        return ResponseObject.error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ResponseObject> handleBadRequest(BadRequestException ex) {
        log.warn("[400] {}", ex.getMessage());
        // [SỬA] Như trên
        return ResponseObject.error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // ----------------------------------------------------------------
    // 2. Validation exception — @Valid thất bại
    // ----------------------------------------------------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseObject> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });

        log.warn("[400] Validation failed: {}", errors);
        // [SỬA] Dùng ResponseObject.error(status, message, data) thay vì new
        // ResponseObject(...)
        return ResponseObject.error(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ!", errors);
    }

    // ----------------------------------------------------------------
    // 3. RuntimeException chung — bắt những throw new RuntimeException()
    // còn sót chưa được đổi sang custom exception
    // ----------------------------------------------------------------

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ResponseObject> handleRuntime(RuntimeException ex) {
        log.warn("[400] RuntimeException: {}", ex.getMessage());
        // [SỬA] Như trên
        return ResponseObject.error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // ----------------------------------------------------------------
    // 4. Catch-all — lỗi không mong muốn, log đầy đủ để debug
    // ----------------------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseObject> handleException(Exception ex) {
        log.error("[500] Unexpected error: ", ex);
        // [SỬA] Như trên
        return ResponseObject.error(HttpStatus.INTERNAL_SERVER_ERROR,
                "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau!");
    }
}