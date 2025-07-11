package com.security.api.service;

import com.security.api.dtos.request.ChangePasswordRequest;
import com.security.api.dtos.request.LoginUserRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.request.UserRequest;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserService {

    User registerUser(RegisterUserRequest registerUserRequest);

    LoginResponse loginUser(LoginUserRequest loginUserRequest);

    List<User> getAllUsers();
    List<User> getAllUsers(UserRequest request);

    User getUserById(UUID id);
    User updateUser(UUID id, UserRequest request);
    void deleteUser(UUID id);
    void changePassword(ChangePasswordRequest request);

}
