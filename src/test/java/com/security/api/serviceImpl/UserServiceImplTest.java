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

    private List<User> mockUsers;


    @BeforeEach
    public void setUp(){


        registerUserRequest = new RegisterUserRequest("john","cena","johncena@gmail.com","123",1L,"1234567890","Yash","tower 1 maggarptta","Pune");

        loginUserRequest = new LoginUserRequest("johncena@gmail.com", "123");

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        mockUsers = List.of(new User(), new User());
    }

    private User buildUser(UUID id,
                           String firstName,
                           String lastName,
                           String email,
                           String rawPass,
                           String phoneNumber,
                           String company,
                           String address,
                           String city
                            ) {
        User u = new User();
        u.setId(id);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        // assume passwordEncoder.encode(rawPass) => "encoded:"+rawPass
        u.setPassword("encoded:" + rawPass);
        u.setPhoneNumber(phoneNumber);
        u.setCompany(company);
        u.setAddress(address);
        u.setCity(city);
        u.setRoleId(1L);
        return u;
    }

    @Test
    void registerUser() {
        when(userRepository.findByEmail(registerUserRequest.email())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(registerUserRequest.password())).thenReturn("encodedPassword");
        User saved = buildUser(UUID.randomUUID(),"john","cena","johncena@gmail.com","123","1234567890","Yash","tower 1 maggarptta","Pune");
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
        userDetails.setRoleId(1L);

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
        User user1 = new User(UUID.randomUUID(),"john","cena","johncena@gmail.com","123","1234567890","Yash","tower 1 maggarptta","Pune",1L);
        User user2 = new User(UUID.randomUUID(),"john","cena","johncena@gmail.com","123","1234567890","Yash","tower 1 maggarptta","Pune",1L);
        List<User> mockUsers = List.of(user1, user2);
        when(userRepository.findAll()).thenReturn(mockUsers);
        List<User> databaseUser= userService.getAllUsers();
        System.out.println(databaseUser);
        assertNotNull(databaseUser);
    }

    @Test
    void getUserByIdtest(){
        User user1 = buildUser(UUID.randomUUID(),"john","cena","johncena@gmail.com","123","1234567890","Yash","tower 1 maggarptta","Pune");
        when(userRepository.findById(user1.getId())).thenReturn(Optional.of(user1));
        User u=userService.getUserById(user1.getId());
        assertEquals(user1.getId(),u.getId());

    }

    @Test
    void deleteUserTest_WhenUserExist(){

        User user1 = buildUser(UUID.randomUUID(),"john","cena","johncena@gmail.com","123","1234567890","Yash","tower 1 maggarptta","Pune");
        when(userRepository.existsById(user1.getId())).thenReturn(true);
        userService.deleteUser(user1.getId());
        verify(userRepository,times(1)).existsById(user1.getId());
        verify(userRepository,times(1)).deleteById(user1.getId());

    }

    @Test
    void deleteUserTest_WhenUserDoesNotExist(){

        User user1 = buildUser(UUID.randomUUID(),"john","cena","johncena@gmail.com","123","1234567890","Yash","tower 1 maggarptta","Pune");
        when(userRepository.existsById(user1.getId())).thenReturn(false);
        RuntimeException exception = assertThrows(RuntimeException.class,()-> userService.deleteUser(user1.getId()));
        assertEquals("Cannot delete. User not found with ID: " + user1.getId(),exception.getMessage());
        verify(userRepository, times(1)).existsById(user1.getId());
        verify(userRepository, never()).deleteById(any());

    }

    @Test
    void testUpdateUser_SuccessfulUpdate() {
        UUID userId = UUID.randomUUID();
        User existing = buildUser(userId, "old","cena","johncena@gmail.com","123","1234567890","Yash","tower 1 maggarptta","Pune");
        UserRequest req = new UserRequest("new","cena1","johncena@gmail.com12","12345",1L,"0987654321","Yash","tower 1 maggarptta","Pune");
        User updated = buildUser(userId, "new",req.lastName(),req.email(),req.password(),req.phoneNumber(),"Yash","tower 1 maggarptta","Pune");

        given(userRepository.findById(userId)).willReturn(Optional.of(existing));
        given(passwordEncoder.encode(req.password())).willReturn("encoded:new");
        given(userRepository.save(any(User.class))).willReturn(updated);

        User result = userService.updateUser(userId, req);
        assertThat(result.getFirstName()).isEqualTo("new");
        // Assert
        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testUpdateUser_UserNotFound() {
        UUID userId = UUID.randomUUID();
        UserRequest request = new UserRequest("john","cena","johncena@gmail.com","123",1L,"1234567890","Yash","tower 1 maggarptta","Pune");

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
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Invalid username or password"));
        BadCredentialsException ex = assertThrows(BadCredentialsException.class,
                () -> userService.loginUser(loginUserRequest));

        assertEquals("Invalid username or password", ex.getMessage());
    }


    @Test
    void getAllUsers_noFilter_shouldReturnAllUsers() {
        UserRequest request = new UserRequest(null, "", "  ","123",1L,"1234567890","Yash","tower 1 maggarptta","Pune");

        when(userRepository.findAll()).thenReturn(mockUsers);

        List<User> result = userService.getAllUsers(request);

        verify(userRepository).findAll();
        verify(userRepository, never()).searchUsers(any(), any(), any());
        assertEquals(2, result.size());
    }

    @Test
    void getAllUsers_withFilter_shouldSearchUsers() {
        UserRequest request = new UserRequest("John", null, null,"123",1L,"1234567890","Yash","tower 1 maggarptta","Pune");

        when(userRepository.searchUsers("John", null, null)).thenReturn(mockUsers);

        List<User> result = userService.getAllUsers(request);

        verify(userRepository).searchUsers("John", null, null);
        verify(userRepository, never()).findAll();
        assertEquals(2, result.size());
    }

}