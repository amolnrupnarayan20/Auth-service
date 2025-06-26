package com.security.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.api.configuration.JWTUtil;
import com.security.api.dtos.request.LoginUserRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.exception.DuplicateUserException;
import com.security.api.filter.JWTAuthFilter;
import com.security.api.serviceImpl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;


import java.net.URI;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    JWTAuthFilter authFilter;
    @Autowired
    ObjectMapper objectMapper;

    @Test
    public void shouldUserRegistered() throws Exception {
        User user = new User("sample", "test", "sample@yash.com", "Test@1234", Role.USER);
        given(userService.registerUser(any())).willReturn(user);
        mockMvc.perform(post(URI.create("http://localhost:8080/api/v1/auth/register"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated());
    }

    @Test
    public void shouldHandleDuplicateUserExceptionWhileRegister() throws Exception {
        RegisterUserRequest userDTO = new RegisterUserRequest("Test", "demo", "test@yash.com", "Test@1234","USER");
        doThrow(new DuplicateUserException("User is already present with given mail id."))
                .when(userService).registerUser(any(RegisterUserRequest.class));
        mockMvc.perform(post("http://localhost:8080/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User is already present with given mail id."));

    }

    @Test
    void Handle_ValidationError_WhenRegisterUser() throws Exception {
        String InvalidRequest = """
        {
            "firstName": "1John",
            "lastName": "5Doe",
            "email": "johexample.com",
            "password": "password",
            "role": "USER"
        }
        """;
        mockMvc.perform(post("http://localhost:8080/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(InvalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.firstName").value("Firstname should not start with digits"))
                .andExpect(jsonPath("$.lastName").value("Lastname should not start with digits"))
                .andExpect(jsonPath("$.email").value("Invalid email format"))
                .andExpect(jsonPath("$.password").value("Password must include upper & lowercase letters, a digit, and a special character"));
    }

    @Test
    public void handleLoginSuccess() throws Exception {
        LoginUserRequest loginDTO=new LoginUserRequest("test@yash.com","Tiger@123");
        LoginResponse response=new LoginResponse("xbdhtffkbvhdfkskk","test","demo","test@gmail.com","USER");

        given(userService.loginUser(any())).willReturn(response);

        mockMvc.perform(post("http://localhost:8080/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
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
        given(userService.loginUser(any(LoginUserRequest.class)))
                .willThrow(new BadCredentialsException("Invalid username or password"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }
    @Test
    void HandleGetRoles() throws Exception {
        mockMvc.perform(get("/api/v1/auth/roles"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(Role.values().length));
    }

}