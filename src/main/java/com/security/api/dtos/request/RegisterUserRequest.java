package com.security.api.dtos.request;



public record RegisterUserRequest(

        String firstName,
        String lastName ,
        String email,
        String password,
        String role) {
}

