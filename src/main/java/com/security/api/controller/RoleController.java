package com.security.api.controller;

import com.security.api.dtos.request.RoleRequest;
import com.security.api.entity.Role;
import com.security.api.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    // Create new Role
    @PostMapping("/save")
    public ResponseEntity<Role> saveRole(@Valid @RequestBody RoleRequest  request) {
        Role role = roleService.createRole(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(role);
    }

    // Update Role
    @PutMapping("/update/{id}")
    public ResponseEntity<Role> updateRole(@PathVariable long id,@Valid @RequestBody RoleRequest request) {
        Role role = roleService.updateRole(id, request);
        return ResponseEntity.ok(role);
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
    public ResponseEntity<Void> deleteRole(@PathVariable long id) {
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }

}
