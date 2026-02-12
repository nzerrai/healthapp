package com.healthapp.adapter.inbound.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO for paginated Food responses
 * Story 2.4: Extraction Data API
 */
public class FoodPageDto {

    @JsonProperty("data")
    private List<FoodDto> data;

    @JsonProperty("pagination")
    private PaginationMetadata pagination;

    // Default constructor
    public FoodPageDto() {
    }

    // Full constructor
    public FoodPageDto(List<FoodDto> data, PaginationMetadata pagination) {
        this.data = data;
        this.pagination = pagination;
    }

    // Getters and Setters
    public List<FoodDto> getData() {
        return data;
    }

    public void setData(List<FoodDto> data) {
        this.data = data;
    }

    public PaginationMetadata getPagination() {
        return pagination;
    }

    public void setPagination(PaginationMetadata pagination) {
        this.pagination = pagination;
    }

    /**
     * Nested class for pagination metadata
     */
    public static class PaginationMetadata {

        @JsonProperty("total")
        private long total;

        @JsonProperty("limit")
        private int limit;

        @JsonProperty("offset")
        private int offset;

        @JsonProperty("hasMore")
        private boolean hasMore;

        // Default constructor
        public PaginationMetadata() {
        }

        // Full constructor
        public PaginationMetadata(long total, int limit, int offset, boolean hasMore) {
            this.total = total;
            this.limit = limit;
            this.offset = offset;
            this.hasMore = hasMore;
        }

        // Getters and Setters
        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public int getLimit() {
            return limit;
        }

        public void setLimit(int limit) {
            this.limit = limit;
        }

        public int getOffset() {
            return offset;
        }

        public void setOffset(int offset) {
            this.offset = offset;
        }

        public boolean isHasMore() {
            return hasMore;
        }

        public void setHasMore(boolean hasMore) {
            this.hasMore = hasMore;
        }
    }
}
