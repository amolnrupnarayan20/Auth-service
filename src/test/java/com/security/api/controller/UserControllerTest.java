package com.security.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.api.configuration.JWTUtil;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.request.UserRequest;
import com.security.api.entity.Role;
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
        RegisterUserRequest request = new RegisterUserRequest("John", "Doe", "john@example.com", "John@8766","ADMIN");
        User mockUser = new User("john","conway","john@yash.com","John@8766",Role.ADMIN);

        when(userService.registerUser(any())).thenReturn(mockUser);

        mockMvc.perform(post("/api/v1/user/save")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("john@yash.com"));
    }

    @Test
    void Handle_getAllUsers() throws Exception {
        List<User> users = List.of(
                new User("john", "conway", "john@yash.com", "John@8766", Role.ADMIN),
                new User("sam", "conway", "sam@yash.com", "sam@8766", Role.USER)
        );

        UserRequest request = new UserRequest("", "", "", "", "");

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
        RegisterUserRequest updateReq = new RegisterUserRequest("Jane", "Smith", "jane@example.com", "Secure@pass123","ADMIN");
        User updatedUser = new User("sam","jiva","sam@yash.com","Secure@pass123",Role.ADMIN);
        updatedUser.setId(userId);
        when(userService.updateUser(eq(userId), any())).thenReturn(updatedUser);

        mockMvc.perform(put("/api/v1/user/update/{id}", userId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sam@yash.com"));
    }

    @Test
    public void Handle_GetById() throws Exception {
        User demoUser=new User("sammy","wall","sammy@yash.com","sammy@3434",Role.USER);
        UUID userId=UUID.randomUUID();
        demoUser.setId(userId);
        when(userService.getUserById(userId)).thenReturn(demoUser);
        mockMvc.perform(get("/api/v1/user/get/{id}",userId)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email").value("sammy@yash.com"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.firstName").value("sammy"))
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
        UserRequest request = new UserRequest("Ra", "", null,null,null);
        List<User> matchingUsers = List.of(
                new User("Raj", "Verma", "raj.verma@example.com","Raj@777",Role.USER),
                new User("Rajesh", "Kumar", "rajesh.k@example.com","CGF@787",Role.USER)
        );

        when(userService.getAllUsers(any(UserRequest.class))).thenReturn(matchingUsers);

        mockMvc.perform(post("/api/v1/user/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("Raj"))
                .andExpect(jsonPath("$[1].firstName").value("Rajesh"));
    }

    @Test
    void GetAllByEmailFilter() throws Exception {
        UserRequest request = new UserRequest(null, null, "alice@example.com",null,null);
        List<User> filteredUsers = List.of(
                new User("Alice", "Williams", "alice@example.com",null,null));

        when(userService.getAllUsers(any(UserRequest.class))).thenReturn(filteredUsers);

        mockMvc.perform(post("/api/v1/user/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("alice@example.com"));
    }

    @Test
    void GetAllwithNoFilter() throws Exception {
        UserRequest emptyRequest = new UserRequest("", "", " ",null,null);
        List<User> mockUsers = List.of(
                new User("Alice", "Smith", "alice@example.com","Pass@2222",Role.USER),
                new User("Bob", "Jones", "bob@example.com","Uat@8877",Role.USER)
        );

        when(userService.getAllUsers(any(UserRequest.class))).thenReturn(mockUsers);

        mockMvc.perform(post("/api/v1/user/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }


}