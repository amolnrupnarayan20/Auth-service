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
import static org.assertj.core.api.Assertions.assertThatList;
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


        registerUserRequest = new RegisterUserRequest("john","cena","johncena@gmail.com","123","USER");

        loginUserRequest = new LoginUserRequest("johncena@gmail.com", "123");

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    private User buildUser(UUID id,
                           String firstName,
                           String lastName,
                           String email,
                           String rawPass,
                           Role role) {
        User u = new User();
        u.setId(id);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        // assume passwordEncoder.encode(rawPass) => "encoded:"+rawPass
        u.setPassword("encoded:" + rawPass);
        u.setRole(role);
        return u;
    }

    @Test
    void registerUser() {
        when(userRepository.findByEmail(registerUserRequest.email())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(registerUserRequest.password())).thenReturn("encodedPassword");
        User saved = buildUser(UUID.randomUUID(), "john", "cena",
                registerUserRequest.email(),
                "encodedPassword", Role.USER);
        when(userRepository.save(any(User.class))).thenReturn(saved);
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

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
         when(authentication.isAuthenticated()).thenReturn(true);
         when(authentication.getPrincipal()).thenReturn(userDetails);
         when(jwtUtil.generateToken("johncena@gmail.com","USER")).thenReturn("mocked-jwt-token");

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
        User user1 = buildUser(UUID.randomUUID(),"John", "Doe", "john@example.com", "pass", Role.USER);
        when(userRepository.findById(user1.getId())).thenReturn(Optional.of(user1));
        User u=userService.getUserById(user1.getId());
        assertEquals(user1.getId(),u.getId());

    }

    @Test
    void deleteUserTest_WhenUserExist(){

        User user1 = buildUser(UUID.randomUUID(),"John", "Doe", "john@example.com", "pass", Role.USER);
        when(userRepository.existsById(user1.getId())).thenReturn(true);
        userService.deleteUser(user1.getId());
        verify(userRepository,times(1)).existsById(user1.getId());
        verify(userRepository,times(1)).deleteById(user1.getId());

    }

    @Test
    void deleteUserTest_WhenUserDoesNotExist(){

        User user1 = buildUser(UUID.randomUUID(),"John", "Doe", "john@example.com", "pass", Role.USER);
        when(userRepository.existsById(user1.getId())).thenReturn(false);
        RuntimeException exception = assertThrows(RuntimeException.class,()-> userService.deleteUser(user1.getId()));
        assertEquals("Cannot delete. User not found with ID: " + user1.getId(),exception.getMessage());
        verify(userRepository, times(1)).existsById(user1.getId());
        verify(userRepository, never()).deleteById(any());

    }

    @Test
    void testUpdateUser_SuccessfulUpdate() {
        UUID userId = UUID.randomUUID();
        User existing = buildUser(userId, "Old", "Name", "old@ex.com", "old", Role.USER);
        UserRequest req = new UserRequest("New", "User", "new@ex.com", "new", "USER");
        User updated = buildUser(userId, "New", "User", req.email(), req.password(), Role.USER);

        given(userRepository.findById(userId)).willReturn(Optional.of(existing));
        given(passwordEncoder.encode(req.password())).willReturn("encoded:new");
        given(userRepository.save(any(User.class))).willReturn(updated);

        User result = userService.updateUser(userId, req);
        assertThat(result.getFirstName()).isEqualTo("New");
        assertThat(result.getPassword()).isEqualTo("encoded:new");
        // Assert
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
        when(userRepository.findByEmail(registerUserRequest.email())).thenReturn(Optional.of(new User()));
        assertThrows(DuplicateUserException.class, () -> {
            userService.registerUser(registerUserRequest);
        });
    }

    @Test
    void loginUser_shouldThrowBadCredentialsException_whenAuthenticationFails() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Invalid credentials"));
        assertThrows(BadCredentialsException.class, () -> {
            userService.loginUser(loginUserRequest);
        });
    }

}