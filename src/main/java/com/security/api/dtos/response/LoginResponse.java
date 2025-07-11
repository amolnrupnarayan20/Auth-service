package com.security.api.dtos.response;

public record LoginResponse(String token, String firstName,String lastName, String email, String role,
                             boolean mustChangePassword) {

}
