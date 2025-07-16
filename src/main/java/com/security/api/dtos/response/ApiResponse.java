package com.security.api.dtos.response;

public record ApiResponse<T>(boolean success,
          String message,
        T data) {
}
