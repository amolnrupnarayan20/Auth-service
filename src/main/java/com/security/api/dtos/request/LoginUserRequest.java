package com.security.api.dtos.request;

public record LoginUserRequest(
        String email,
        String password
) {
}
