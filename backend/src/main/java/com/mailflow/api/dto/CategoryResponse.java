package com.mailflow.api.dto;

public record CategoryResponse(
        String name,
        long totalCount,
        long unreadCount) {
}
