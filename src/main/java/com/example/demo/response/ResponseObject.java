package com.example.demo.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Data
@NoArgsConstructor
public class ResponseObject {
    private String status;
    private String message;
    private Object data;
    private Object pagination;

    // Constructor cũ — dùng cho response thường (không phân trang)
    public ResponseObject(String status, String message, Object data) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.pagination = null;
    }

    // [MỚI] Constructor có pagination
    public ResponseObject(String status, String message, Object data, Object pagination) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.pagination = pagination;
    }

    // ----------------------------------------------------------------
    // Success — response thường, không phân trang
    // ----------------------------------------------------------------
    public static ResponseEntity<ResponseObject> success(String message, Object data) {
        return ResponseEntity.ok(new ResponseObject("success", message, data));
    }

    // [MỚI] Success — response có phân trang
    public static ResponseEntity<ResponseObject> success(String message, Object data, Object pagination) {
        return ResponseEntity.ok(new ResponseObject("success", message, data, pagination));
    }

    // ----------------------------------------------------------------
    // Error — giữ method cũ (400) để không break code hiện tại
    // ----------------------------------------------------------------
    public static ResponseEntity<ResponseObject> error(String message) {
        return ResponseEntity
                .badRequest()
                .body(new ResponseObject("failed", message, null));
    }

    // ----------------------------------------------------------------
    // Error — method mới nhận HttpStatus, dùng trong GlobalExceptionHandler
    // ----------------------------------------------------------------
    public static ResponseEntity<ResponseObject> error(HttpStatus status, String message) {
        return ResponseEntity
                .status(status)
                .body(new ResponseObject("failed", message, null));
    }

    public static ResponseEntity<ResponseObject> error(HttpStatus status, String message, Object data) {
        return ResponseEntity
                .status(status)
                .body(new ResponseObject("failed", message, data));
    }
}