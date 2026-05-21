package com.example.demo.response;

import lombok.Getter;

import java.util.List;

/**
 * Wrapper response cho danh sách có phân trang.
 * Generic <T> để dùng được với mọi loại data (UserResponse, GroupResponse,
 * ...).
 *
 * Ví dụ response trả về client:
 * {
 * "status": "success",
 * "message": "...",
 * "data": {
 * "content": [...], // danh sách items trang hiện tại
 * "page": 0, // trang hiện tại
 * "size": 10, // số item mỗi trang
 * "totalElements": 35, // tổng số bản ghi
 * "totalPages": 4, // tổng số trang
 * "isFirst": true, // có phải trang đầu không
 * "isLast": false // có phải trang cuối không
 * }
 * }
 */
@Getter
public class PageResponse<T> {

    private final List<T> content;
    private final Pagination pagination;

    private PageResponse(List<T> content, int page, int size, long totalElements) {
        this.content = content;
        this.pagination = Pagination.of(page, size, totalElements);
    }

    /**
     * Factory method — Service gọi cái này sau khi query xong.
     *
     * @param content       danh sách item của trang hiện tại
     * @param page          trang hiện tại (từ PageRequest)
     * @param size          size mỗi trang (từ PageRequest)
     * @param totalElements tổng bản ghi (từ câu COUNT(*) riêng)
     */
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        return new PageResponse<>(content, page, size, totalElements);
    }

    @Getter
    public static class Pagination {
        private final int page;
        private final int size;
        private final long totalElements;
        private final int totalPages;
        private final boolean isFirst;
        private final boolean isLast;

        private Pagination(int page, int size, long totalElements) {
            this.page = page;
            this.size = size;
            this.totalElements = totalElements;
            this.totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
            this.isFirst = page == 0;
            this.isLast = page >= this.totalPages - 1;
        }

        public static Pagination of(int page, int size, long totalElements) {
            return new Pagination(page, size, totalElements);
        }
    }
}