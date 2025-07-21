package com.security.api.controller;

import com.security.api.common.constants.ControllerConstants;
import com.security.api.dtos.request.ChangePasswordRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.request.UserRequest;
import com.security.api.dtos.response.ApiResponse;
import com.security.api.entity.User;
import com.security.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    @Autowired
    private UserService userService;

    // Create new user
    @PostMapping("/save")
    public ResponseEntity<ApiResponse> saveUser(@Valid @RequestBody RegisterUserRequest  saveUserRequest) {
        User user = userService.registerUser(saveUserRequest);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.USER_SAVED_SUCCESS, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update user
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateUser(@PathVariable UUID id,@Valid @RequestBody UserRequest updateUserRequest) {
        userService.updateUser(id, updateUserRequest);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.USER_UPDATED_SUCCESS, null);
        return ResponseEntity.ok(response);
    }

    // Read all users
    @PostMapping("/get")
    public ResponseEntity<List<User>> getAllUsers(
            @RequestBody UserRequest request) {
        return ResponseEntity.ok(userService.getAllUsers(request));
    }

    // Read single user
    @GetMapping("/get/{id}")
    public ResponseEntity<User> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Delete user
    @DeleteMapping("delete/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.USER_DELETED_SUCCESS, null);
        return ResponseEntity.ok(response);
    }

    // Change password
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        try {
            userService.changePassword(request);
            return ResponseEntity.ok(ControllerConstants.USER_PASSWORD_CHANGED_SUCCESS);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ControllerConstants.USER_CURRENT_PASSWORD_INVALID);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
