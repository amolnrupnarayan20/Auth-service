package com.security.api.service;

import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.entity.User;

public interface UserService {

    User registerUser(RegisterUserRequest registerUserRequest);
}
