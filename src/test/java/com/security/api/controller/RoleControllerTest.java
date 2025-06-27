package com.security.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.api.configuration.JWTUtil;
import com.security.api.dtos.request.RoleRequest;
import com.security.api.entity.Role;
import com.security.api.filter.JWTAuthFilter;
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
        mockRole = new Role(1L, "ADMIN", "Admin can add"); // or use builder if available
    }

    @Test
    void shouldCreateRole() throws Exception {
        RoleRequest request = new RoleRequest("ADMIN", "admin can add");

        given(roleService.createRole(any())).willReturn(mockRole);

        mockMvc.perform(post("/api/v1/role/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("ADMIN"));
    }
    @Test
    void shouldUpdateRole() throws Exception {
        RoleRequest request = new RoleRequest("MANAGER","Manager can add");

        Role updatedRole = new Role(1L, "USER","User can not add");
        given(roleService.updateRole(eq(1L), any())).willReturn(updatedRole);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/role/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("USER"));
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
                .andExpect(status().isNoContent());
    }
}

