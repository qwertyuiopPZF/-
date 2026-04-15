package com.heima.dianping.api.vo;

import java.util.List;

public class PageResponse<T> {

    private List<T> content;
    private long totalElements;
    private int number;
    private int size;
    private int totalPages;

    public PageResponse() {}

    public PageResponse(List<T> content, long totalElements, int number, int size, int totalPages) {
        this.content = content;
        this.totalElements = totalElements;
        this.number = number;
        this.size = size;
        this.totalPages = totalPages;
    }

    public List<T> getContent() {
        return content;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
