package com.security.api.serviceImpl;

import com.security.api.common.constants.ControllerConstants;
import com.security.api.common.constants.RoleConstants;
import com.security.api.common.constants.ServiceConstants;
import com.security.api.dtos.request.*;
import com.security.api.entity.Group;
import com.security.api.repository.GroupRepository;
import com.security.api.security.JWTUtil;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.ApprovalStatus;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.repository.RoleRepository;
import com.security.api.repository.UserRepository;
import com.security.api.security.UserDetailsImpl;
import com.security.api.service.UserService;
import com.security.api.service.impl.RoleServiceImpl;
import com.security.api.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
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
    private GroupRepository groupRepository;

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
        registerUserRequest = new RegisterUserRequest("john", "cena", "johncena@gmail.com", "123", 1L, 1L,"1234567890", "Yash", "tower 1 maggarptta", "Pune");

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

        // Mock the role and its group
        Group group = new Group();
        group.setId(99L);
        Role role = new Role(targetRoleId, targetRoleName, "desc");
        role.setGroup(group);
        when(roleRepository.findById(targetRoleId)).thenReturn(Optional.of(role));

        // Set groupId to 0 to trigger fallback group assignment in registerByAuthority()
        RegisterUserRequest request = new RegisterUserRequest(
                "Jane", "Doe", "jane@example.com", "pass123", targetRoleId,
                0L, "1234567890", "Org", "Addr", "City"
        );
        if (!shouldThrow && targetRoleName.equals("TriggerFailure")) {
            when(userService.registerByAuthority(request)).thenReturn(null);

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.registerUser(request));
            assertEquals(ServiceConstants.USER_REGISTER_FAILED, ex.getMessage());
            return; // Exit early since the failure scenario is handled
        }

        if (shouldThrow) {
            AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                    () -> userService.registerUser(request));
            assertEquals("You do not have permission to perform this action.", ex.getMessage());
        } else {
            when(userRepository.findByEmail(request.email())).thenReturn(Optional.empty());
            when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");

            User expectedUser = buildUser(
                    UUID.randomUUID(), request.firstName(), request.lastName(), request.email(),
                    request.password(), request.phoneNumber(), request.company(),
                    request.address(), request.city(), role
            );
            expectedUser.setGroupId(99L);
            expectedUser.setForcePasswordChange(true);
            expectedUser.setStatus(ApprovalStatus.APPROVED);

            when(userRepository.save(any())).thenReturn(expectedUser);

            User result = userService.registerUser(request);
            assertNotNull(result);
            assertEquals(request.email(), result.getEmail());
            assertEquals(99L, result.getGroupId());
            assertTrue(result.isForcePasswordChange());
            assertEquals(ApprovalStatus.APPROVED, result.getStatus());

        }
    }

    @Test
    void registerUser_shouldThrowDuplicateUserException_whenUserAlreadyExists() {
        when(userRepository.findByEmail(registerUserRequest.email())).thenReturn(Optional.of(new User()));
        assertThrows(DuplicateUserException.class, () -> {
            userService.registerUser(registerUserRequest);
        });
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


    @Test
    void loginUser() {
        UserDetailsImpl userDetails = new UserDetailsImpl();
        userDetails.setEmail("john@example.com");
        userDetails.setFirstName("john");
        userDetails.setLastName("cena");
        userDetails.setRole(new Role(1L, "ADMIN", "desc"));
        userDetails.setStatus(ApprovalStatus.APPROVED);

        // Case: Successful login
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtil.generateToken("john@example.com", "ADMIN")).thenReturn("mocked-jwt-token");

        LoginResponse loginResponse = userService.loginUser(loginUserRequest);
        assertNotNull(loginResponse);

        // Case: Principal causes ClassCastException
        when(authentication.getPrincipal()).thenReturn("unexpectedPrincipal");
        assertThrows(ClassCastException.class, () -> userService.loginUser(loginUserRequest));

        // Case: Principal fails instanceof check (covers USER_INVALID_PRINCIPLE)
        class FakeUserDetails extends UserDetailsImpl {}
        FakeUserDetails fakePrincipal = new FakeUserDetails();

        when(authentication.getPrincipal()).thenReturn(fakePrincipal);
        assertThrows(RuntimeException.class, () -> userService.loginUser(loginUserRequest));

        // Case: User is not approved
        UserDetailsImpl unapprovedUser = new UserDetailsImpl();
        unapprovedUser.setEmail("nope@example.com");
        unapprovedUser.setFirstName("nope");
        unapprovedUser.setLastName("nope");
        unapprovedUser.setRole(new Role(2L, "USER", "desc"));
        unapprovedUser.setStatus(ApprovalStatus.PENDING);

        when(authentication.getPrincipal()).thenReturn(unapprovedUser);
        assertThrows(RuntimeException.class, () -> userService.loginUser(loginUserRequest));

        // Case: Bad credentials
        when(authentication.isAuthenticated()).thenReturn(false);
        assertThrows(BadCredentialsException.class, () -> userService.loginUser(loginUserRequest));
    }


    @ParameterizedTest
    @MethodSource("provideUpdateUserScenarios")
    void updateUser_roleBasedAccessTest(String currentRole, Long targetRoleId, String targetRoleName,
                                        String requestEmail, boolean isSelfUpdate, boolean shouldThrow,
                                        boolean isPrivileged, boolean isUnknownRole) {

        UUID userId = UUID.randomUUID();
        String currentUserEmail = isSelfUpdate ? requestEmail : "someone@else.com";

        Role role = new Role(targetRoleId, targetRoleName, "desc");
        User target = buildUser(userId, "Jane", "Target", requestEmail, "rawPass", "999", "Org", "Addr", "City", role);

        when(userRepository.findById(userId)).thenReturn(Optional.of(target));
        when(roleRepository.findById(targetRoleId)).thenReturn(Optional.of(role));
        when(authentication.getAuthorities()).thenReturn((Collection) List.of(new SimpleGrantedAuthority(currentRole)));
        when(authentication.getName()).thenReturn(currentUserEmail);

        UserRequest request = new UserRequest("New", "Name", requestEmail, targetRoleId, "9755554544", "yashtest", "pune maga", "pune", ApprovalStatus.APPROVED);

        try (MockedStatic<RoleConstants> roleConstantsMock = mockStatic(RoleConstants.class)) {
            roleConstantsMock.when(() -> RoleConstants.isPrivilegedRole(targetRoleName)).thenReturn(isPrivileged);
            roleConstantsMock.when(() -> RoleConstants.isAdmin(currentRole)).thenReturn(currentRole.equals("ADMIN") && !isUnknownRole);
            roleConstantsMock.when(() -> RoleConstants.isSuperAdmin(currentRole)).thenReturn(currentRole.equals("SUPER_ADMIN") && !isUnknownRole);

            if (shouldThrow) {
                AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                        () -> userService.updateUser(userId, request));
                assertEquals("You do not have permission to perform this action.", ex.getMessage());
            } else {
                when(userRepository.save(any())).thenReturn(target);
                User result = userService.updateUser(userId, request);
                assertNotNull(result);
                verify(userRepository).save(any());
            }
        }
    }

    private static Stream<Arguments> provideUpdateUserScenarios() {
        return Stream.of(
                Arguments.of("SUPER_ADMIN", 1L, "ADMIN", "target@example.com", false, false, false, false),
                Arguments.of("ADMIN", 1L, "ADMIN", "admin@example.com", true, false, false, false),
                Arguments.of("ADMIN", 3L, "SUPER_ADMIN", "sa@example.com", false, true, true, false),
                Arguments.of("ADMIN", 2L, "USER", "user@example.com", false, false, false, false),
                Arguments.of("USER", 1L, "ADMIN", "admin@example.com", false, true, true, false),
                Arguments.of("USER", 2L, "USER", "user@example.com", true, false, false, false),
                Arguments.of("USER", 2L, "USER", "user@example.com", false, true, false, false),
                Arguments.of("VIEWER", 2L, "USER", "viewer@example.com", false, true, false, true)
        );
    }
    @Test
    void updateUserByAuthority_shouldThrowExceptionsForInvalidEmailAndUnauthorizedApproval() {
        UUID userId = UUID.randomUUID();
        Role role = new Role(1L, "USER", "desc");

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setEmail("original@example.com");
        existingUser.setStatus(ApprovalStatus.PENDING);
        existingUser.setRole(role);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(authentication.getAuthorities()).thenReturn((Collection)List.of(new SimpleGrantedAuthority("USER")));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserRequest emailMismatchRequest = new UserRequest(
                "John",
                "Doe",
                "mismatch@example.com",
                1L,
                "9876543210",
                "AcmeCorp",
                "123 Elm Street",
                "Pune",
                ApprovalStatus.PENDING
        );

        assertThrows(RuntimeException.class,
                () -> userService.updateUserByAuthority(userId, emailMismatchRequest));

        UserRequest unauthorizedStatusChangeRequest = new UserRequest(
                "John",
                "Doe",
                "original@example.com",
                1L,
                "9876543210",
                "AcmeCorp",
                "123 Elm Street",
                "Pune",
                ApprovalStatus.APPROVED
        );

        assertThrows(AccessDeniedException.class,
                () -> userService.updateUserByAuthority(userId, unauthorizedStatusChangeRequest));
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
            assertEquals("You do not have permission to perform this action.", ex.getMessage());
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

    // GET ALL USERS
    @Test
    void shouldReturnFilteredUsersWhenValidEmailIsGiven() {
        UUID id = UUID.randomUUID();

        List<User> filteredUsers = List.of(
                new User(id, "Jane", "Doe", "jane.doe@example.com", "secret", "9876543210", "NextTech", "42 Galaxy Ave", "NeoCity", ApprovalStatus.APPROVED)
        );

        UserRequest request = new UserRequest(
                null,
                null,
                "jane.doe@example.com",
                2L,
                "9876543210",
                "NextTech",
                "42 Galaxy Ave",
                "NeoCity",
                ApprovalStatus.APPROVED
        );

        when(userRepository.searchUsers(null, null, "jane.doe@example.com")).thenReturn(filteredUsers);

        List<User> result = userService.getAllUsersAuthority(request);

        assertEquals(1, result.size());
        assertEquals("Jane", result.get(0).getFirstName());
        verify(userRepository).searchUsers(null, null, "jane.doe@example.com");
        verify(userRepository, never()).findAll();
    }

    @Test
    void shouldReturnAllUsersWhenRequestHasNoFilters() {
        List<User> allUsers = List.of(
                new User(UUID.randomUUID(), "Alpha", "One", "alpha@example.com", "pw", "1234567890", "Alpha Inc", "Street 1", "CityX", ApprovalStatus.APPROVED),
                new User(UUID.randomUUID(), "Beta", "Two", "beta@example.com", "pw", "0987654321", "Beta LLC", "Street 2", "CityY", ApprovalStatus.APPROVED)
        );

        UserRequest request = new UserRequest(
                "", "", "", 2L, "1234567890", "Alpha Inc", "Street 1", "CityX", ApprovalStatus.APPROVED
        );

        when(userRepository.findAll()).thenReturn(allUsers);

        List<User> result = userService.getAllUsersAuthority(request);

        assertEquals(2, result.size());
        verify(userRepository).findAll();
        verify(userRepository, never()).searchUsers(any(), any(), any());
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
//
//    @Test
//    void deleteUserByAuthority_shouldThrow_whenUserDoesNotExist() {
//        UUID userId = UUID.randomUUID();
//
//        when(userRepository.existsById(userId)).thenReturn(false);
//
//        RuntimeException ex = assertThrows(RuntimeException.class,
//                () -> userService.deleteUserByAuthority(userId));
//        assertEquals("Cannot delete. User not found with ID: " + userId, ex.getMessage());
//
//        verify(userRepository, never()).deleteById(any());
//    }
//
//    @Test
//    void deleteUser_shouldCallDeleteUserByAuthority_whenSuperAdminDeletesUser() {
//        UUID userId = UUID.randomUUID();
//        Role userRole = new Role(2L, "USER", "basic");
//        User target = buildUser(
//                userId, "Jane", "Doe", "user@example.com", "123", "9876543210",
//                "Org", "Street", "City", userRole
//        );
//
//        when(authentication.getAuthorities()).thenReturn((Collection) List.of(new SimpleGrantedAuthority("SUPER_ADMIN")));
//        when(userRepository.findById(userId)).thenReturn(Optional.of(target));
//        when(roleRepository.findById(2L)).thenReturn(Optional.of(new Role(2L, "USER", "basic")));
//        when(userRepository.existsById(userId)).thenReturn(true);
//
//        userService.deleteUser(userId);
//
//        verify(userRepository).existsById(userId);
//        verify(userRepository).deleteById(userId); // means deleteUserByAuthority was invoked
//    }
//
//    @Test
//    void deleteUserTest_WhenUserDoesNotExist() {
//        UUID userId = UUID.randomUUID();
//        when(userRepository.findById(userId)).thenReturn(Optional.empty());
//        RuntimeException exception = assertThrows(RuntimeException.class,
//                () -> userService.deleteUser(userId));
//        assertEquals("User not found with ID: " + userId, exception.getMessage());
//        verify(userRepository).findById(userId);
//        verify(userRepository, never()).deleteById(any());
//    }
//
//    @Test
//    void deleteUser_shouldThrowRuntimeException_whenUserNotFound() {
//        UUID userId = UUID.randomUUID();
//        when(userRepository.existsById(userId)).thenReturn(false);
//
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            userService.deleteUser(userId);
//        });
//        assertEquals("User not found with ID: " + userId, exception.getMessage());
//    }

    @Test
    void deleteUser_shouldDeleteSuccessfully_whenSuperAdminDeletesNormalUser() {
        UUID userId = UUID.randomUUID();
        Role role = new Role(2L, "USER", "desc");
        User user = buildUser(userId, "Alice", "Smith", "alice@example.com", "pass",
                "9876543210", "Company", "Address", "City", role);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));
        when(userRepository.existsById(userId)).thenReturn(true);
        when(authentication.getAuthorities()).thenReturn((Collection)List.of(new SimpleGrantedAuthority("SUPER_ADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        userService.deleteUser(userId);

        verify(userRepository).deleteById(userId);
    }


    @Test
    void deleteUser_shouldThrowAccessDenied_whenRegularUserAttemptsDeletion() {
        UUID userId = UUID.randomUUID();
        Role role = new Role(2L, "USER", "desc");
        User user = buildUser(userId, "Bob", "Jones", "bob@example.com", "pass",
                "9876543210", "Company", "Address", "City", role);

        setSecurityContext("USER", "bob@example.com");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));

        AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                () -> userService.deleteUser(userId));
        assertEquals(ControllerConstants.ACCESS_DENIED, ex.getMessage());
    }
    @Test
    void deleteUserByAuthority_shouldThrowException_whenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();

        when(userRepository.existsById(userId)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.deleteUserByAuthority(userId));

        assertEquals(ServiceConstants.USER_NOT_FOUND_CANNOT_DELETE + userId, exception.getMessage());
        verify(userRepository, never()).deleteById(any());
    }



    private void setSecurityContext(String role, String username) {
        User mockUser = new User();
        mockUser.setEmail(username);
        mockUser.setGroupId(1L); // or any appropriate ID

        UserDetailsImpl userDetails = new UserDetailsImpl(mockUser, role);

        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, List.of());
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    private UserRequest createRequestWithoutFilter() {
        return new UserRequest(null, null, null, null, null, null, null, null, ApprovalStatus.APPROVED);
    }

    @Test
    void getAllUsers_asRegularUser_shouldReturnOnlySelf() {
        String role = "USER";
        String username = "user@example.com";
        Long groupId = 200L;

        setSecurityContext(role, username);
        when(roleRepository.findByName(role)).thenReturn(Optional.of(new Role(4L, role,"Sample role")));
        when(userRepository.findAll()).thenReturn(mockUsers);

        for (User user : mockUsers) {
            user.setEmail("someoneelse@example.com");
            user.setGroupId(groupId);
        }
        mockUsers.get(0).setEmail(username); // Simulate self

        List<User> result = userService.getAllUsers(createRequestWithoutFilter());

        assertEquals(1, result.size());
        assertEquals(username, result.get(0).getEmail());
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


    // for change password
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
                Arguments.of("Mismatched confirm", "123", "NewPass@1", "Mismatch@1", "encoded:123", true, false, "New password and confirmation do not match."),
                Arguments.of("New and current password same", "SamePass123", "SamePass123", "SamePass123", "encoded:SamePass123", true, false, "Current and new passwords cannot be the same.")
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

    @Test
    public void testToString() {
        User user = new User();
        UUID id=UUID.randomUUID();
        user.setId(id);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("securePassword");
        user.setPhoneNumber("1234567890");
        user.setCompany("TechCorp");
        user.setAddress("123 Main St");
        user.setCity("Metropolis");
        user.setStatus(ApprovalStatus.APPROVED);

        String expected = "User{" +
                "id=" + id + ", firstName='John', lastName='Doe', email='john.doe@example.com', " +
                "password='securePassword', phoneNumber='1234567890', company='TechCorp', " +
                "address='123 Main St', city='Metropolis', status=APPROVED}";

        assertEquals(expected, user.toString());
    }

   // ###################################################

    private void setSecurityContext(String roleName, String email, Long groupId) {
        Role role = new Role();
        role.setId(1L);
        role.setName(roleName);

        User mockUser = new User();
        mockUser.setEmail(email);
        mockUser.setRole(role);
        mockUser.setGroupId(groupId);

        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
        when(userDetails.getUser()).thenReturn(mockUser);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(authentication.getAuthorities()).thenReturn((Collection)List.of(new SimpleGrantedAuthority(roleName)));
        when(authentication.getName()).thenReturn(email);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

    private User createUser(String email, String roleName, Long groupId) {
        Long roleId = switch (roleName) {
            case "SUPER_ADMIN" -> 1L;
            case "ADMIN" -> 2L;
            case "USER" -> 3L;
            default -> throw new IllegalArgumentException("Unknown role: " + roleName);
        };

        Role role = new Role();
        role.setId(roleId);
        role.setName(roleName);

        User user = new User();
        user.setEmail(email);
        user.setPassword("secret");
        user.setRole(role);
        user.setGroupId(groupId);
        return user;
    }

    @Test
    void shouldReturnAllUsersForSuperAdmin() {
        setSecurityContext("SUPER_ADMIN", "superadmin@example.com", 100L);

        List<User> mockUsers = List.of(
                createUser("user1@example.com", "USER", 100L),
                createUser("admin@example.com", "ADMIN", 101L),
                createUser("superadmin@example.com", "SUPER_ADMIN", 100L)
        );

        when(userRepository.findAll()).thenReturn(mockUsers);
        UserRequest request = new UserRequest(null, null, null, null, null, "Company", "Address", "City", ApprovalStatus.APPROVED);
        List<User> result = userService.getAllUsers(request);

        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(user -> "**".equals(user.getPassword())));
    }


    @Test
    void shouldReturnOnlySelfForRegularUser() {
        SecurityContext securityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(securityContext);
        setSecurityContext("user1@example.com", "USER", 99L);

        List<User> mockUsers = List.of(
                createUser("user1@example.com", "USER", 99L),
                createUser("user2@example.com", "USER", 99L)
        );
        when(userRepository.findAll()).thenReturn(mockUsers);

        UserRequest request = new UserRequest(null, null, null, null, null, "Company", "Address", "City", ApprovalStatus.APPROVED);
        setSecurityContext("USER", "user1@example.com");

        List<User> result = userService.getAllUsers(request);

        assertEquals(1, result.size());
        assertEquals("user1@example.com", result.get(0).getEmail());
    }

    @Test
    void shouldThrowExceptionWhenNoUsersFound() {
        setSecurityContext("user@example.com","USER",1L);
        when(userRepository.findAll()).thenReturn(List.of());
        UserRequest request = new UserRequest(null, null, null, null, null, "Company", "Address", "City", ApprovalStatus.APPROVED);
        assertThrows(RuntimeException.class, () -> userService.getAllUsers(request));
    }


}

