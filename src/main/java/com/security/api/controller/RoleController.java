package com.security.api.controller;

import com.security.api.dtos.request.RoleRequest;
import com.security.api.dtos.response.ApiResponse;
import com.security.api.dtos.response.RoleResponse;
import com.security.api.entity.Role;
import com.security.api.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
                "Role saved successfully!", null);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update Role
    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateRole(@PathVariable long id,@Valid @RequestBody RoleRequest request) {
        roleService.updateRole(id, request);
        ApiResponse<Void> response = new ApiResponse<>(true,
                "Role updated successfully!", null);
        return ResponseEntity.ok(response);
    }

    // Read all Roles
    @GetMapping("/get")
    public ResponseEntity<List<RoleResponse>> getAllRoles() {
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
                "Role deleted successfully!", null);
        return ResponseEntity.ok(response);
    }

}
