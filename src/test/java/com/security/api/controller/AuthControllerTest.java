package com.security.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.api.configuration.JWTUtil;
import com.security.api.dtos.request.LoginUserRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.ApprovalStatus;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.exception.DuplicateUserException;
import com.security.api.filter.JWTAuthFilter;
import com.security.api.service.RoleService;
import com.security.api.serviceImpl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = AuthController.class) //Enable web layer for testing
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    UserServiceImpl userService;
    @MockitoBean
    JWTUtil jwtUtil;
    @MockitoBean
    RoleService roleService;
    @MockitoBean
    JWTAuthFilter authFilter;
    @Autowired
    ObjectMapper objectMapper;

    @Test
    public void shouldUserRegistered() throws Exception {
        RegisterUserRequest userDTO = new RegisterUserRequest("Test", "demo", "test@yash.com", "Test@1234",2L,"7875176765","Yash","Ameerpeth","Hyd");

        User user=new User(UUID.randomUUID(),"Test","demo","test@yash.com","Test@1232","7878787887","Yash Tech","Pune magarpatta","Pune",ApprovalStatus.APPROVED);


        given(userService.registerUser(userDTO)).willReturn(user);
        mockMvc.perform(post(URI.create("http://localhost:8080/api/v1/auth/register"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO))).andExpect(status().isCreated());
    }

    @Test
    public void shouldHandleDuplicateUserExceptionWhileRegister() throws Exception {
        RegisterUserRequest userDTO = new RegisterUserRequest("Test", "demo", "test@yash.com", "Test@1234",2L,"7875176765","Yash","Ameerpeth","Hyd");
        //set up platform
        doThrow(new DuplicateUserException("User is already present with given mail id."))
                .when(userService).registerUser(any(RegisterUserRequest.class));
        //sending fake request to check result
        mockMvc.perform(post("http://localhost:8080/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User is already present with given mail id."));
    }

    @Test
    void Handle_ValidationError_WhenRegisterUser() throws Exception {
        String InvalidRequest = """
                {
                  "firstName": "2Alice",
                  "lastName": "6Walker",
                  "email": "walkerexample.com",
                  "password": "securepassword",
                  "roleId": 2,
                  "phoneNumber": "9876543210",
                  "company": "CodeFusion Pvt Ltd",
                  "address": "42 Galaxy Avenue",
                  "city": "Pune"
                }
                """;
        mockMvc.perform(post("http://localhost:8080/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(InvalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.firstName").value("First name must start with a letter and contain only letters or digits (max 50 characters)"))
                .andExpect(jsonPath("$.lastName").value("Last name must start with a letter and contain only letters or digits (max 50 characters)"))
                .andExpect(jsonPath("$.password").value("Password must include upper & lowercase letters, a digit, and a special character"));
    }

    @Test
    public void handleLoginSuccess() throws Exception {
        LoginUserRequest loginDTO = new LoginUserRequest("test@yash.com", "Tiger@123");
        LoginResponse response = new LoginResponse("xbdhtffkbvhdfkskk", "test", "demo", "test@gmail.com", "USER");

        given(userService.loginUser(loginDTO)).willReturn(response);

        mockMvc.perform(post("http://localhost:8080/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("xbdhtffkbvhdfkskk"))
                .andExpect(jsonPath("$.firstName").value("test"))
                .andExpect(jsonPath("$.lastName").value("demo"))
                .andExpect(jsonPath("$.email").value("test@gmail.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    public void handleLoginFailure_BadCredentials() throws Exception {
        LoginUserRequest loginDTO = new LoginUserRequest("gb@yash.com", "Root@8766");
        given(userService.loginUser(any(LoginUserRequest.class))).willThrow(new BadCredentialsException("Invalid username or password"));

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    public void handleGetAllRolesReturnSuccess() throws Exception {
        List<Role> rolesList = List.of(
                new Role(1L, "ADMIN", "admin can add"),
                new Role(2L, "USER", "user cannot add")
        );

        when(roleService.getAllRole()).thenReturn(rolesList);

        mockMvc.perform(get("/api/v1/auth/getRoles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("ADMIN"))
                .andExpect(jsonPath("$[1].name").value("USER"));
    }

}