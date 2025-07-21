package com.security.api.controller;

import com.security.api.common.constants.ControllerConstants;
import com.security.api.dtos.request.LoginUserRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.response.ApiResponse;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.Group;
import com.security.api.entity.Role;
import com.security.api.service.GroupService;
import com.security.api.service.RoleService;
import com.security.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private GroupService groupService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterUserRequest registerUserRequest){
        userService.registerUser(registerUserRequest);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.USER_REGISTER_SUCCESS, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginUserRequest loginUserRequest){
        LoginResponse loginResponse = userService.loginUser(loginUserRequest);
        return new ResponseEntity<>(loginResponse, HttpStatus.OK);
    }

    // Read all Groups
    @GetMapping("/getGroups")
    public ResponseEntity<List<Group>> getAllGroups() {
        return ResponseEntity.ok(groupService.getAllGroup());
    }

    // Read all Roles
    @GetMapping("/getRoles")
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRole());
    }

    @GetMapping("/groups/{groupId}/roles")
    public ResponseEntity<List<Role>> getRolesByGroup(@PathVariable Long groupId) {
        List<Role> roles = roleService.getRolesByGroupId(groupId);
        return ResponseEntity.ok(roles);
    }
}
