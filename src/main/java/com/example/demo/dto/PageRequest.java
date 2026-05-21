package com.example.demo.dto;

import lombok.Getter;

/**
 * Object nhận tham số phân trang từ query string.
 * Dùng chung cho tất cả các endpoint có danh sách.
 *
 * Ví dụ: GET /api/users?page=0&size=10&sortBy=id&sortDir=asc
 */
@Getter
public class PageRequest {

    private final int page; // trang hiện tại, bắt đầu từ 0
    private final int size; // số bản ghi mỗi trang
    private final String sortBy;
    private final String sortDir;

    // Bộ giá trị mặc định dùng khi client không truyền
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100; // giới hạn tối đa tránh query quá nặng
    private static final String DEFAULT_SORT_BY = "id";
    private static final String DEFAULT_SORT_DIR = "asc";

    private PageRequest(int page, int size, String sortBy, String sortDir) {
        this.page = Math.max(page, 0); // không cho page âm
        this.size = Math.min(Math.max(size, 1), MAX_SIZE); // giới hạn 1–100
        this.sortBy = (sortBy == null || sortBy.isBlank()) ? DEFAULT_SORT_BY : sortBy;
        this.sortDir = (sortDir == null || sortDir.isBlank()) ? DEFAULT_SORT_DIR : sortDir;
    }

    /**
     * Factory method — Controller gọi cái này.
     * Tất cả validation/default nằm trong constructor, Controller không cần xử lý
     * gì thêm.
     */
    public static PageRequest of(Integer page, Integer size, String sortBy, String sortDir) {
        return new PageRequest(
                page != null ? page : DEFAULT_PAGE,
                size != null ? size : DEFAULT_SIZE,
                sortBy,
                sortDir);
    }

    /** Tính offset để dùng trong câu SQL LIMIT/OFFSET */
    public int getOffset() {
        return page * size;
    }

    /**
     * Tạo ORDER BY clause an toàn — chỉ cho phép "asc" hoặc "desc"
     * để tránh SQL injection qua tham số sortDir.
     * Lưu ý: sortBy nên được validate thêm ở Service tùy từng entity.
     */
    public String getOrderByClause() {
        String direction = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        return sortBy + " " + direction;
    }
}