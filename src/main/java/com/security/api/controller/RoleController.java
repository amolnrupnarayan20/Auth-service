package com.security.api.controller;

import com.security.api.common.constants.ControllerConstants;
import com.security.api.dtos.request.RoleRequest;
import com.security.api.dtos.response.ApiResponse;
import com.security.api.entity.Role;
import com.security.api.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    // Create new Role
    @PostMapping("/save")
    public ResponseEntity<?> saveRole(@Valid @RequestBody RoleRequest  request) {
        roleService.createRole(request);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.ROLE_SAVED_SUCCESS, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update Role
    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateRole(@PathVariable long id,@Valid @RequestBody RoleRequest request) {
        roleService.updateRole(id, request);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.ROLE_UPDATED_SUCCESS, null);
        return ResponseEntity.ok(response);
    }

    // Read all Roles
    @GetMapping("/get")
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRole());
    }

    // Read single Role
    @GetMapping("/get/{id}")
    public ResponseEntity<Role> getRoleById(@PathVariable long id) {
        return ResponseEntity.ok(roleService.getRoleById(id));
    }

    // Delete Role
    @DeleteMapping("delete/{id}")
    public ResponseEntity<ApiResponse> deleteRole(@PathVariable long id) {
        roleService.deleteRole(id);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.ROLE_DELETED_SUCCESS, null);
        return ResponseEntity.ok(response);
    }

}
