package com.security.api.serviceImpl;

import com.security.api.dtos.request.ChangePasswordRequest;
import com.security.api.security.JWTUtil;
import com.security.api.dtos.request.LoginUserRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.request.UserRequest;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.ApprovalStatus;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.repository.RoleRepository;
import com.security.api.repository.UserRepository;
import com.security.api.security.UserDetailsImpl;
import com.security.api.service.impl.RoleServiceImpl;
import com.security.api.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private RoleServiceImpl roleService;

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

    @Mock
    private RoleRepository roleRepository;

    @BeforeEach
    public void setUp() {
        registerUserRequest = new RegisterUserRequest("john", "cena", "johncena@gmail.com", "123", 1L, "1234567890", "Yash", "tower 1 maggarptta", "Pune");

        loginUserRequest = new LoginUserRequest("johncena@gmail.com", "123");
        Role role = new Role(1L, "ADMIN", "desc");
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(authentication.getAuthorities())
                .thenReturn((Collection) List.of(new SimpleGrantedAuthority("SUPER_ADMIN")));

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
                           String city,
                           Role role
    ) {
        User u = new User();
        u.setId(id);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        u.setPassword("encoded:" + rawPass);
        u.setPhoneNumber(phoneNumber);
        u.setCompany(company);
        u.setAddress(address);
        u.setCity(city);
        u.setRole(role);
        u.setStatus(ApprovalStatus.APPROVED);
        return u;
    }

    @ParameterizedTest
    @MethodSource("provideRegistrationScenarios")
    void registerUser_roleBasedAccessTest(String currentRole, Long targetRoleId, String targetRoleName, boolean shouldThrow) {
        // Mock authenticated user's role
        when(authentication.getAuthorities())
                .thenReturn((Collection) List.of(new SimpleGrantedAuthority(currentRole)));
        // Mock the role being assigned in the request
        Role role = new Role(targetRoleId, targetRoleName, "desc");
        when(roleRepository.findById(targetRoleId)).thenReturn(Optional.of(role));
        RegisterUserRequest request = new RegisterUserRequest(
                "Jane", "Doe", "jane@example.com", "pass123", targetRoleId,
                "1234567890", "Org", "Addr", "City"
        );
        if (shouldThrow) {
            AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                    () -> userService.registerUser(request));
            assertEquals("You are not authorized to access this resource.", ex.getMessage());
        } else {
            when(userRepository.findByEmail(request.email())).thenReturn(Optional.empty());
            when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");
            when(userRepository.save(any())).thenReturn(buildUser(
                    UUID.randomUUID(), request.firstName(), request.lastName(), request.email(),
                    request.password(), request.phoneNumber(), request.company(),
                    request.address(), request.city(), role
            ));
            User result = userService.registerUser(request);
            assertNotNull(result);
            assertEquals(request.email(), result.getEmail());
        }
    }

    private static Stream<Arguments> provideRegistrationScenarios() {
        return Stream.of(
                Arguments.of("USER", 1L, "ADMIN", true),
                Arguments.of("USER", 2L, "USER", false),
                Arguments.of("ADMIN", 2L, "USER", false),
                Arguments.of("ADMIN", 1L, "ADMIN", true),
                Arguments.of("SUPER_ADMIN", 1L, "ADMIN", false)
        );
    }

    @ParameterizedTest
    @MethodSource("provideUpdateUserScenarios")
    void updateUser_roleBasedAccessTest(String currentRole, Long targetRoleId, String targetRoleName,
                                        String requestEmail, boolean isSelfUpdate, boolean shouldThrow) {
        UUID userId = UUID.randomUUID();
        String currentUserEmail = isSelfUpdate ? requestEmail : "someone@else.com";

        Role role = new Role(targetRoleId, targetRoleName, "desc");
        User target = buildUser(userId, "Jane", "Target", requestEmail, "rawPass", "999", "Org", "Addr", "City", role);

        when(userRepository.findById(userId)).thenReturn(Optional.of(target));
        when(roleRepository.findById(targetRoleId)).thenReturn(Optional.of(role));
        when(authentication.getAuthorities()).thenReturn((Collection) List.of(new SimpleGrantedAuthority(currentRole)));
        when(authentication.getName()).thenReturn(currentUserEmail);

        UserRequest request = new UserRequest("New", "Name", requestEmail,1L , "9755554544", "yashtest", "pune maga", "pune", ApprovalStatus.APPROVED);

        if (shouldThrow) {
            AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                    () -> userService.updateUser(userId, request));
            assertEquals("You are not authorized to access this resource.", ex.getMessage());
        } else {
            when(userRepository.save(any())).thenReturn(target);
            User result = userService.updateUser(userId, request);

            assertNotNull(result);
            verify(userRepository).save(any());
        }
    }

    private static Stream<Arguments> provideUpdateUserScenarios() {
        return Stream.of(
                // currentRole, targetRoleId, targetRoleName, requestEmail, isSelfUpdate, shouldThrow
                Arguments.of("USER", 1L, "ADMIN", "admin@example.com", false, true), // denied
                Arguments.of("USER", 2L, "USER", "user@example.com", true, false),   // allowed: self-update
                Arguments.of("ADMIN", 2L, "USER", "target@example.com", false, false), // allowed: admin→user
                Arguments.of("ADMIN", 1L, "ADMIN", "admin@example.com", false, true),  // denied: admin→admin
                Arguments.of("ADMIN", 3L, "SUPER_ADMIN", "sa@example.com", false, true), // denied: admin→super admin
                Arguments.of("SUPER_ADMIN", 1L, "ADMIN", "target@example.com", false, false) // allowed: super admin
        );
    }

    @ParameterizedTest
    @MethodSource("provideDeleteUserScenarios")
    void deleteUser_roleBasedAccessTest(String currentRole, Long targetRoleId, String targetRoleName,
                                        boolean userExists, boolean shouldThrowAccessDenied, boolean shouldThrowNotFound) {
        UUID userId = UUID.randomUUID();
        Role role = new Role(targetRoleId, targetRoleName, "desc");

        if (userExists) {
            User targetUser = buildUser(userId, "Target", "User", "target@example.com", "pass", "000",
                    "Company", "Addr", "City", role);
            when(userRepository.findById(userId)).thenReturn(Optional.of(targetUser));
            when(userRepository.existsById(userId)).thenReturn(true);
        } else {
            when(userRepository.findById(userId)).thenReturn(Optional.empty());
            when(userRepository.existsById(userId)).thenReturn(false);
        }

        when(authentication.getAuthorities())
                .thenReturn((Collection) List.of(new SimpleGrantedAuthority(currentRole)));
        when(roleRepository.findById(targetRoleId)).thenReturn(Optional.of(role)); // reuse existing role mock

        if (shouldThrowAccessDenied) {
            AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                    () -> userService.deleteUser(userId));
            assertEquals("You are not authorized to access this resource.", ex.getMessage());
            verify(userRepository, never()).deleteById(any());

        } else if (shouldThrowNotFound) {
            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.deleteUser(userId));
            assertEquals("User not found with ID: " + userId, ex.getMessage());
            verify(userRepository, never()).deleteById(any());

        } else {
            assertDoesNotThrow(() -> userService.deleteUser(userId));
            verify(userRepository).existsById(userId);
            verify(userRepository).deleteById(userId);
        }
    }


    private static Stream<Arguments> provideDeleteUserScenarios() {
        return Stream.of(
                Arguments.of("ADMIN", 2L, "USER", true, false, false),
                Arguments.of("ADMIN", 1L, "ADMIN", true, true, false),
                Arguments.of("ADMIN", 3L, "SUPER_ADMIN", true, true, false),
                Arguments.of("ADMIN", 2L, "USER", false, false, true)
        );
    }

    @ParameterizedTest
    @MethodSource("getAllUsersScenarios")
    void getAllUsers_roleBasedVisibilityTest(String currentRole, String currentEmail,
                                             List<User> allUsers,
                                             Map<Long, String> roleIdToName,
                                             List<String> expectedEmails) {
        when(authentication.getAuthorities())
                .thenReturn((Collection) List.of(new SimpleGrantedAuthority(currentRole)));
        when(authentication.getName()).thenReturn(currentEmail);
        when(userRepository.findAll()).thenReturn(allUsers);
        roleIdToName.forEach((id, name) ->
                when(roleRepository.findById(id)).thenReturn(Optional.of(new Role(id, name, "desc"))));

        when(roleRepository.findById(78L)).thenThrow(new IllegalArgumentException("Invalid role ID"));
        UserRequest dummyRequest = new UserRequest(null, null, null, null, null, "", "", null, ApprovalStatus.APPROVED);

        List<User> result = userService.getAllUsers(dummyRequest);

        List<String> actualEmails = result.stream().map(User::getEmail).toList();
        assertEquals(expectedEmails, actualEmails);

    }

    @MethodSource("getAllUsersScenarios")
    private static Stream<Arguments> getAllUsersScenarios() {
        UserServiceImplTest testInstance = new UserServiceImplTest();
        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.randomUUID();
        UUID u3 = UUID.randomUUID();

        Role userRole = new Role(2L, "USER", "desc");
        Role adminRole = new Role(1L, "ADMIN", "desc");
        Role superAdminRole = new Role(3L, "SUPER_ADMIN", "desc");

        List<User> users = List.of(
                testInstance.buildUser(u1, "John", "User", "user1@example.com", "123", "1234", "Co", "Addr", "City", userRole),
                testInstance.buildUser(u2, "Admin", "Guy", "admin@example.com", "123", "5678", "Co", "Addr", "City", adminRole),
                testInstance.buildUser(u3, "Super", "Admin", "superadmin@example.com", "123", "9999", "Co", "Addr", "City", superAdminRole)
        );

        return Stream.of(
                Arguments.of("ADMIN", "admin@example.com", users,
                        Map.of(1L, "ADMIN", 2L, "USER", 3L, "SUPER_ADMIN"),
                        List.of("user1@example.com","admin@example.com")
                ),
                Arguments.of("USER", "user1@example.com", users,
                        Map.of(2L, "USER"),
                        List.of("user1@example.com")
                )
        );
    }


    @Test
    void loginUser() {

        UserDetailsImpl userDetails = new UserDetailsImpl();
        userDetails.setEmail("john@example.com");
        userDetails.setFirstName("john");
        userDetails.setLastName("cena");
        userDetails.setRole(new Role(1L, "ADMIN", "desc"));
        userDetails.setStatus(ApprovalStatus.APPROVED);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtil.generateToken("johncena@gmail.com", "ADMIN")).thenReturn("mocked-jwt-token");

        LoginResponse loginResponse = userService.loginUser(loginUserRequest);
        assertNotNull(loginResponse);
        when(authentication.getPrincipal()).thenReturn("unexpectedPrincipal");

       assertThrows(RuntimeException.class, () -> {
            userService.loginUser(loginUserRequest);
        });
       //assertEquals("Unexpected principal typ",exx.getMessage());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(false);
        assertThrows(BadCredentialsException.class, () -> {
            userService.loginUser(loginUserRequest);
        });

        userDetails.setStatus(ApprovalStatus.PENDING);
        assertThrows(RuntimeException.class, () -> {
            userService.loginUser(loginUserRequest);
        });

    }

    @Test
    void getUserByIdtest() {
        Role role = new Role(2L, "USER", "desc");
        User user1 = buildUser(
                UUID.randomUUID(), "john", "cena", "johncena@gmail.com",
                "123", "1234567890", "Yash", "tower 1 maggarptta", "Pune", role
        );
        when(userRepository.findById(user1.getId())).thenReturn(Optional.of(user1));
        User u = userService.getUserById(user1.getId());
        assertEquals(user1.getId(), u.getId());
    }

    @Test
    void deleteUserByAuthority_shouldThrow_whenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();

        when(userRepository.existsById(userId)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.deleteUserByAuthority(userId));
        assertEquals("Cannot delete. User not found with ID: " + userId, ex.getMessage());

        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void deleteUser_shouldCallDeleteUserByAuthority_whenSuperAdminDeletesUser() {
        UUID userId = UUID.randomUUID();
        Role userRole = new Role(2L, "USER", "basic");
        User target = buildUser(
                userId, "Jane", "Doe", "user@example.com", "123", "9876543210",
                "Org", "Street", "City", userRole
        );

        when(authentication.getAuthorities()).thenReturn((Collection) List.of(new SimpleGrantedAuthority("SUPER_ADMIN")));
        when(userRepository.findById(userId)).thenReturn(Optional.of(target));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(new Role(2L, "USER", "basic")));
        when(userRepository.existsById(userId)).thenReturn(true);

        userService.deleteUser(userId);

        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId); // means deleteUserByAuthority was invoked
    }


    @Test
    void deleteUserTest_WhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.deleteUser(userId));
        assertEquals("User not found with ID: " + userId, exception.getMessage());
        verify(userRepository).findById(userId);
        verify(userRepository, never()).deleteById(any());
    }


    @Test
    void deleteUser_shouldThrowRuntimeException_whenUserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.deleteUser(userId);
        });
        assertEquals("User not found with ID: " + userId, exception.getMessage());
    }

    @Test
    void registerUser_shouldThrowDuplicateUserException_whenUserAlreadyExists() {
        when(userRepository.findByEmail(registerUserRequest.email())).thenReturn(Optional.of(new User()));
        assertThrows(DuplicateUserException.class, () -> {
            userService.registerUser(registerUserRequest);
        });
    }

    @Test
    void getAllUsers_noFilter_shouldReturnAllUsers() {
        UserRequest request = new UserRequest(
                null,
                "",
                "  ",
                null,
                "",
                "",
                "",
                null,
                ApprovalStatus.PENDING
        );
        when(userRepository.findAll()).thenReturn(mockUsers);

        List<User> result = userService.getAllUsers(request);

        verify(userRepository).findAll();
        verify(userRepository, never()).searchUsers(any(), any(), any());
        assertEquals(2, result.size());
    }

    @Test
    void getAllUsers_withFilter_shouldSearchUsers() {
        UserRequest request = new UserRequest("John",
                null, null, null,
                "", "", "",
                null,ApprovalStatus.PENDING);

        when(userRepository.searchUsers("John", null, null)).thenReturn(mockUsers);

        List<User> result = userService.getAllUsers(request);

        verify(userRepository).searchUsers("John", null, null);
        verify(userRepository, never()).findAll();
        assertEquals(2, result.size());
    }


    @Test
    void getAllUsers_withoutRequest_shouldReturnAllUsers() {
        List<User> mockUsers = List.of(
                new User(),
                new User()
        );
        when(userRepository.findAll()).thenReturn(mockUsers);

        List<User> result = userService.getAllUsers();

        verify(userRepository).findAll();
        assertEquals(2, result.size());
    }

    private void mockSecurityContextWithUser(User user) {
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
        when(userDetails.getUser()).thenReturn(user);

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userDetails);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(context);
    }
    @ParameterizedTest
    @MethodSource("providePasswordChangeScenarios")
    void changePassword_tests(String scenario, String currentPassword, String newPassword, String confirmPassword,
                              String storedPassword, boolean matchesCurrent, boolean expectSuccess, String expectedMessage) {
        User user = buildUser(UUID.randomUUID(), "John", "Cena", "johncena@gmail.com", "123", "1234567890", "Yash", "tower 1 maggarptta", "Pune", new Role(1L, "ADMIN", "desc"));
        user.setPassword(storedPassword);
        mockSecurityContextWithUser(user);


        when(passwordEncoder.matches(currentPassword, storedPassword)).thenReturn(matchesCurrent);
        if (expectSuccess) {
            when(passwordEncoder.encode(newPassword)).thenReturn("encodedNewPassword");
            when(userRepository.save(user)).thenReturn(user);
        }

        ChangePasswordRequest request = new ChangePasswordRequest(currentPassword, newPassword, confirmPassword);

        if (!expectSuccess) {
            Exception ex = assertThrows(Exception.class, () -> userService.changePassword(request));
            assertEquals(expectedMessage, ex.getMessage());
            verify(userRepository, never()).save(any());
        } else {
            userService.changePassword(request);
            assertEquals("encodedNewPassword", user.getPassword());
            assertFalse(user.isForcePasswordChange());
            verify(userRepository).save(user);
        }
    }

    private static Stream<Arguments> providePasswordChangeScenarios() {
        return Stream.of(
                Arguments.of("Valid change", "123", "NewPass@1", "NewPass@1", "encoded:123", true, true, null),
                Arguments.of("Wrong current password", "wrong", "NewPass@1", "NewPass@1", "encoded:123", false, false, "Current password is incorrect."),
                Arguments.of("Mismatched confirm", "123", "NewPass@1", "Mismatch@1", "encoded:123", true, false, "New password and confirmation do not match.")
        );
    }

    @Test
    void changePassword_noAuth_shouldFail() {
        ChangePasswordRequest request = new ChangePasswordRequest("old", "Password@1", "Password@1");
        SecurityContextHolder.clearContext();

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.changePassword(request));
        assertEquals("No authenticated user found", ex.getMessage());
    }
}

