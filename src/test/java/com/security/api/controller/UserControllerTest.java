package com.security.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.api.configuration.JWTUtil;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.request.UserRequest;
import com.security.api.entity.User;
import com.security.api.filter.JWTAuthFilter;
import com.security.api.serviceImpl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;


import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    UserServiceImpl userService;
    @MockitoBean
    JWTUtil jwtUtil;
    @MockitoBean
    JWTAuthFilter authFilter;
    @Autowired
    ObjectMapper objectMapper;
    String adminToken;

    @BeforeEach
    void setUp() {
        //  this is dummy token to check JWT utility for testing
        adminToken = "Bearer test_admin_jwt_token";
    }

    @Test
    void Handle_saveUser() throws Exception {
        RegisterUserRequest userDTO = new RegisterUserRequest("Test", "demo", "test@yash.com", "Test@1234", 2L, "7875176765", "TechVerse Inc.", "Ameerpeth", "Hyd");
        User mockUser = new User(UUID.randomUUID(), "Test",
                "demo",
                "test@yash.com",
                "Test@1234",
                "7875176765",
                "TechVerse Inc.",
                "Ameerpeth",
                "Hyd",
                2L
        );

        when(userService.registerUser(any())).thenReturn(mockUser);

        mockMvc.perform(post("/api/v1/user/save")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test@yash.com"));
    }

    @Test
    void Handle_getAllUsers() throws Exception {
        List<User> users = List.of(
                new User(UUID.randomUUID(), "Alice",
                        "Johnson",
                        "alice.johnson@example.com",
                        "Secure@123",
                        "9876543210",
                        "TechVerse Inc.",
                        "42 Galaxy Avenue",
                        "Pune",
                        2L
                ),
                new User(UUID.randomUUID(), "Johny",
                        "Johneee",
                        "Johneee@example.com",
                        "Test@123",
                        "9876543220",
                        "TechVerse Inc.",
                        "42 Galaxy Avenue",
                        "Pune",
                        2L
                ));

        UserRequest request = new UserRequest("", "", "", "", null, "", "", "", "");

        when(userService.getAllUsers(any(UserRequest.class))).thenReturn(users);

        mockMvc.perform(post("/api/v1/user/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(users.size()));
    }


    @Test
    void Handle_updateUser() throws Exception {
        UUID userId = UUID.randomUUID();
        RegisterUserRequest userDTO = new RegisterUserRequest("Test", "demo", "test@yash.com", "Test@1234", 2L, "7875176765", "TechVerse Inc.", "Ameerpeth", "Hyd");
        User updateUserRequest = new User(userId, "Alice",
                "Johnson",
                "test@yash.com",
                "Secure@123",
                "+91-9876543210",
                "TechVerse Inc.",
                "42 Galaxy Avenue",
                "Pune",
                2L
        );
        updateUserRequest.setId(userId);
        when(userService.updateUser(eq(userId), any())).thenReturn(updateUserRequest);

        mockMvc.perform(put("/api/v1/user/update/{id}", userId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateUserRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@yash.com"));
    }

    @Test
    public void Handle_GetById() throws Exception {
        User demoUser = new User(UUID.randomUUID(), "Alice",
                "Johnson",
                "alice.johnson@example.com",
                "Secure@123",
                "+91-9876543210",
                "TechVerse Inc.",
                "42 Galaxy Avenue",
                "Pune",
                2L
        );
        UUID userId = UUID.randomUUID();
        demoUser.setId(userId);
        when(userService.getUserById(userId)).thenReturn(demoUser);
        mockMvc.perform(get("/api/v1/user/get/{id}", userId)
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email").value("alice.johnson@example.com"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.firstName").value("Alice"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(userId.toString()));
    }

    @Test
    void Handle_deleteUser() throws Exception {
        UUID userId = UUID.randomUUID();

        doNothing().when(userService).deleteUser(userId);

        mockMvc.perform(delete("/api/v1/user/delete/{id}", userId)
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void GetAllByFirstNameFilter() throws Exception {
        UserRequest request = new UserRequest(
                "A",
                "",
                "",
                "",
                null,
                "",
                "",
                "",
                ""
        );
        List<User> matchingUsers = List.of(
                new User(UUID.randomUUID(), "Alice",
                        "Johnson",
                        "alice.johnson@example.com",
                        "Secure@123",
                        "+91-9876543210",
                        "TechVerse Inc.",
                        "42 Galaxy Avenue",
                        "Pune",
                        2L),
                new User(UUID.randomUUID(), "Alliya",
                        "Janifier",
                        "Jully@example.com",
                        "Seceeru@123",
                        "+91-9876543210",
                        "TechVerse Inc.",
                        "42 Galaxy Avenue",
                        "Pune",
                        2L
                ));

        when(userService.getAllUsers(any(UserRequest.class))).thenReturn(matchingUsers);

        mockMvc.perform(post("/api/v1/user/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("Alice"))
                .andExpect(jsonPath("$[1].firstName").value("Alliya"));
    }


    @Test
    void GetAllByEmailFilter() throws Exception {
        UserRequest request = new UserRequest(
                "A",
                "",
                "alice",
                "",
                null,
                "",
                "",
                "",
                ""
        );
        List<User> filteredUsers = List.of(
                new User(UUID.randomUUID(), "Alice",
                        "Johnson",
                        "alice.johnson@example.com",
                        "Secure@123",
                        "+91-9876543210",
                        "TechVerse Inc.",
                        "42 Galaxy Avenue",
                        "Pune",
                        2L),
                new User(UUID.randomUUID(), "Alice",
                        "Johnson",
                        "alice.Sammy@example.com",
                        "Secure@123",
                        "+91-9876543210",
                        "TechVerse Inc.",
                        "42 Galaxy Avenue",
                        "Pune",
                        2L));

        when(userService.getAllUsers(any(UserRequest.class))).thenReturn(filteredUsers);

        mockMvc.perform(post("/api/v1/user/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("alice.johnson@example.com"))
                .andExpect(jsonPath("$[1].email").value("alice.Sammy@example.com"));
    }

    @Test
    void GetAllwithNoFilter() throws Exception {
        UserRequest emptyRequest = new UserRequest("", "", "", "", null, "", "", "", "");
        List<User> filteredUsers = List.of(
                new User(UUID.randomUUID(), "Alice",
                        "Johnson",
                        "alice.johnson@example.com",
                        "Secure@123",
                        "+91-9876543210",
                        "TechVerse Inc.",
                        "42 Galaxy Avenue",
                        "Pune",
                        2L),
                new User(UUID.randomUUID(), "Alice",
                        "Johnson",
                        "alice.Sammy@example.com",
                        "Secure@123",
                        "+91-9876543210",
                        "TechVerse Inc.",
                        "42 Galaxy Avenue",
                        "Pune",
                        2L));

        when(userService.getAllUsers(any(UserRequest.class))).thenReturn(filteredUsers);

        mockMvc.perform(post("/api/v1/user/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }


}