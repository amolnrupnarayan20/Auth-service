package com.security.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.api.security.JWTUtil;
import com.security.api.dtos.request.RoleRequest;
import com.security.api.entity.Role;
import com.security.api.security.JWTAuthFilter;
import com.security.api.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.*;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoleController.class)
@AutoConfigureMockMvc(addFilters = false) // skip Spring Security filters unless needed
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RoleService roleService;

    @MockitoBean
    JWTUtil jwtUtil;

    @MockitoBean
    JWTAuthFilter authFilter;

    @MockitoBean
    private Role mockRole;
    @BeforeEach
    void setUp() {
        mockRole = new Role(1L, "ADMIN", "Admin can add");
    }

    @Test
    void shouldCreateRole() throws Exception {
        RoleRequest request = new RoleRequest("ADMIN", "admin can add", 2L);
        given(roleService.createRole(any(RoleRequest.class))).willReturn(mockRole);

        mockMvc.perform(post("/api/v1/role/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Role saved successfully!"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void shouldUpdateRole() throws Exception {
        RoleRequest request = new RoleRequest("MANAGER", "Manager can add", 3L);

        Role updatedRole = new Role(1L, "USER", "User can not add"); // ✔️ Define the object

        // Mocking the service method to return updatedRole
        given(roleService.updateRole(eq(1L), any())).willReturn(updatedRole);

        mockMvc.perform(put("/api/v1/role/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Role updated successfully!"))
                .andExpect(jsonPath("$.data").doesNotExist()); // Correct assertion for Void response
    }

    @Test
    void shouldGetAllRoles() throws Exception {
        List<Role> roles = List.of(mockRole, new Role(2L, "USER","User can not add"));

        given(roleService.getAllRole()).willReturn(roles);

        mockMvc.perform(get("/api/v1/role/get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("ADMIN"));
    }

    @Test
    void shouldGetRoleById() throws Exception {
        given(roleService.getRoleById(1L)).willReturn(mockRole);

        mockMvc.perform(get("/api/v1/role/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("ADMIN"));
    }

    @Test
    void shouldDeleteRoleById() throws Exception {
        doNothing().when(roleService).deleteRole(1L);

        mockMvc.perform(delete("/api/v1/role/delete/1"))
                .andExpect(status().isOk()) // ✅ Match controller's return status
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Role deleted successfully!"))
                .andExpect(jsonPath("$.data").doesNotExist()); // Because ApiResponse<Void> returns null data
    }

}

