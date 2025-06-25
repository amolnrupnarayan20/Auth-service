package com.security.api.serviceImpl;

import com.security.api.configuration.JWTUtil;
import com.security.api.dtos.request.LoginUserRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.request.UserRequest;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.exception.DuplicateUserException;
import com.security.api.repository.UserRepository;
import com.security.api.security.UserDetailsImpl;
import com.security.api.service.UserService;
import org.assertj.core.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    private RegisterUserRequest registerUserRequest;

    private LoginUserRequest loginUserRequest;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTUtil jwtUtil;

    @Mock
    private Authentication authentication;


    @BeforeEach
    public void setUp(){
         user = new User();
         user.setId(UUID.randomUUID());
         user.setRole(Role.USER);
         user.setFirstName("john");
         user.setLastName("cena");
         user.setPassword(passwordEncoder.encode("123"));
         user.setEmail("johncena@gmail.com");

         registerUserRequest = new RegisterUserRequest("john","cena","johncena@gmail.com",passwordEncoder.encode("123"),"USER");

          loginUserRequest = new LoginUserRequest("johncena@gmail.com", "123");

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void registerUser() {
        when(userRepository.findByEmail(registerUserRequest.email())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(registerUserRequest.password())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        given(userRepository.save(user)).willReturn(user);
        User user1=userService.registerUser(registerUserRequest);
        System.out.println(user1);
        assertThat(user1).isNotNull();
    }

    @Test
    void loginUser() {

        UserDetailsImpl userDetails =  new UserDetailsImpl();
        userDetails.setEmail("john@example.com");
        userDetails.setFirstName("john");
        userDetails.setLastName("cena");
        userDetails.setRole(Role.USER);
      //  when()

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
         when(authentication.isAuthenticated()).thenReturn(true);
         when(authentication.getPrincipal()).thenReturn(userDetails);
         when(jwtUtil.generateToken("johncena@gmail.com","123")).thenReturn("mocked-jwt-token");

       LoginResponse loginResponse =userService.loginUser(loginUserRequest);

       System.out.println(loginResponse);

       assertNotNull(loginResponse);


    }

    @Test
    void getAllUsersTest(){
        User user1 = new User("John", "Doe", "john@example.com", "pass", Role.USER);
        User user2 = new User("Jane", "Smith", "jane@example.com", "pass", Role.USER);
        List<User> mockUsers = List.of(user1, user2);
        when(userRepository.findAll()).thenReturn(mockUsers);
        List<User> databaseUser= userService.getAllUsers();
        System.out.println(databaseUser);
        assertNotNull(databaseUser);
    }

    @Test
    void getUserByIdtest(){
        User user1 = new User("John", "Doe", "john@example.com", "pass", Role.USER);
        UUID userid = UUID.randomUUID();
        user1.setId(userid);
        when(userRepository.findById(userid)).thenReturn(Optional.of(user1));
        User u=userService.getUserById(userid);
        assertEquals(userid,u.getId());
    }

    @Test
    void deleteUserTest_WhenUserExist(){
        User user1 = new User("John", "Doe", "john@example.com", "pass", Role.USER);
        UUID userid = UUID.randomUUID();
        user1.setId(userid);
        when(userRepository.existsById(userid)).thenReturn(true);
        userService.deleteUser(userid);

        verify(userRepository,times(1)).existsById(userid);
        verify(userRepository,times(1)).deleteById(userid);

    }

    @Test
    void deleteUserTest_WhenUserDoesNotExist(){
        User user1 = new User("John", "Doe", "john@example.com", "pass", Role.USER);
        UUID userid = UUID.randomUUID();
        user1.setId(userid);
        when(userRepository.existsById(userid)).thenReturn(false);

       RuntimeException exception = assertThrows(RuntimeException.class,()-> userService.deleteUser(userid));

       assertEquals("Cannot delete. User not found with ID: " + userid,exception.getMessage());

        verify(userRepository, times(1)).existsById(userid);
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void testUpdateUser_SuccessfulUpdate() {
        UUID userId = UUID.randomUUID();

        // Mock existing user
        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setFirstName("Old");
        existingUser.setLastName("Name");
        existingUser.setEmail("old@example.com");
        existingUser.setPassword("oldPassword");
        existingUser.setRole(Role.USER);

        UserRequest updatedRequest = new UserRequest("New", "User", "new@example.com", "newPassword", "USER");

        // Mocking behavior
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode(updatedRequest.password())).thenReturn("encodedNewPassword");

        // This is the user you expect to be returned after saving
        User updatedUser = new User();
        updatedUser.setId(userId);
        updatedUser.setFirstName("New");
        updatedUser.setLastName("User");
        updatedUser.setEmail("new@example.com");
        updatedUser.setPassword("encodedNewPassword");
        updatedUser.setRole(Role.USER);

        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        // Execute
        User result = userService.updateUser(userId, updatedRequest);

        // Assert
        assertEquals("New", result.getFirstName());
        assertEquals("User", result.getLastName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("encodedNewPassword", result.getPassword());
        assertEquals(Role.USER, result.getRole());

        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testUpdateUser_UserNotFound() {
        UUID userId = UUID.randomUUID();
        UserRequest request = new UserRequest("Test", "User", "test@example.com", "password", "USER");

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.updateUser(userId, request));
        assertEquals("User not found with ID: " + userId, exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUser_shouldThrowRuntimeException_whenUserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.deleteUser(userId);
        });
        assertEquals("Cannot delete. User not found with ID: " + userId, exception.getMessage());
    }

    @Test
    void registerUser_shouldThrowDuplicateUserException_whenUserAlreadyExists() {
        RegisterUserRequest request = new RegisterUserRequest("John", "Doe", "john@example.com", "password", "USER");
        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(new User()));

        assertThrows(DuplicateUserException.class, () -> {
            userService.registerUser(request);
        });
    }

    @Test
    void loginUser_shouldThrowBadCredentialsException_whenAuthenticationFails() {
        LoginUserRequest request = new LoginUserRequest("john@example.com", "wrongpassword");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class, () -> {
            userService.loginUser(request);
        });
    }

}