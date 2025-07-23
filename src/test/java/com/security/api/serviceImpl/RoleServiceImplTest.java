package com.security.api.serviceImpl;

import com.security.api.common.constants.ServiceConstants;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.dtos.request.RoleRequest;
import com.security.api.dtos.response.RoleResponse;
import com.security.api.entity.Group;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.repository.GroupRepository;
import com.security.api.repository.RoleRepository;
import com.security.api.security.UserDetailsImpl;
import com.security.api.service.impl.RoleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoleServiceImplTest {

    @InjectMocks
    private RoleServiceImpl roleService;

    @Mock
    private RoleRepository roleRepository;
    @Mock
    private GroupRepository groupRepository;

    @Mock
    private Authentication authentication;

    private RoleRequest sampleRequest;
    private Role sampleRole;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleRequest = new RoleRequest("USER", "Basic user role",3L);
        sampleRole = new Role(1L, "USER", "Basic user role");

    }

    enum TestRole {
        USER, ADMIN, SUPER_ADMIN
    }


    private void mockSecurityContext(TestRole testRole) {
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getAuthorities())
                .thenReturn((Collection)List.of(new SimpleGrantedAuthority(testRole.name())));
        when(authentication.getName()).thenReturn(testRole.name().toLowerCase() + "@example.com");
        SecurityContextHolder.setContext(securityContext);
        securityContext.getAuthentication().getAuthorities().stream().forEach(i-> i.getAuthority());
    }

    @ParameterizedTest
    @EnumSource(value = TestRole.class, names = {"ADMIN", "SUPER_ADMIN"})
    void testCreateRole_withAdminOrSuperAdmin_shouldSucceed(TestRole role) {
        // Arrange
        mockSecurityContext(role);  // Simulate either ADMIN or SUPERADMIN
        Group mockGroup = new Group(3L, "Default Group","desc");

        when(groupRepository.findById(3L)).thenReturn(Optional.of(mockGroup));
        when(roleRepository.save(any(Role.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Role createdRole = roleService.createRole(sampleRequest);

        assertNotNull(createdRole);
        assertEquals("USER", createdRole.getName());
        assertEquals("Basic user role", createdRole.getDescription());
        verify(roleRepository, times(1)).save(any(Role.class));
    }
    @Test
    void testCreateRoleByAuthority_success() {
        // Setup
        Group group = new Group(2L, "Default Group", "Group desc");
        RoleRequest request = new RoleRequest("MANAGER", "Manager role", 2L);

        when(groupRepository.findById(2L)).thenReturn(Optional.of(group));
        when(roleRepository.findByNameAndGroup("MANAGER", group)).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

        // Execute
        Role createdRole = roleService.createRoleByAuthority(request);

        // Verify
        assertEquals("MANAGER", createdRole.getName());
        assertEquals("Manager role", createdRole.getDescription());
        assertEquals(group, createdRole.getGroup());
    }


    @ParameterizedTest
    @EnumSource(value = TestRole.class, names = {"USER", "ADMIN"})
    void testCreatePrivilegedRole_shouldThrowAccessDenied(TestRole testRole) {
        mockSecurityContext(testRole);

        RoleRequest request = new RoleRequest("SUPER_ADMIN", "High Privilege", null);

        assertThrows(AccessDeniedException.class, () -> roleService.createRole(request));
    }

    @Test
    void testCreateRole_AdminCannotCreateSuperAdmin() {
        mockSecurityContext(TestRole.ADMIN);
        RoleRequest request = new RoleRequest("SUPER_ADMIN", "Top role",1L);
        assertThrows(AccessDeniedException.class, () -> roleService.createRole(request));
    }


    // GET ROLE BY ID
    @Test
    void testGetRoleById_success() {
        when(roleRepository.findById(1L)).thenReturn(Optional.of(sampleRole));
        Role found = roleService.getRoleById(1L);
        assertEquals("USER", found.getName());
    }

    @Test
    void testGetRoleById_notFound() {
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> roleService.getRoleById(99L));
    }

@ParameterizedTest
@EnumSource(TestRole.class)
void testUpdateRole(TestRole testRole) {
    mockSecurityContext(testRole);

    // Setup test group and role
    Group group = new Group();
    group.setId(2L);

    Role existing = new Role(1L, "USER", "Old desc");
    existing.setGroup(group);

    // Use a non-privileged role name to allow SUPER_ADMIN to update
    RoleRequest updateRequest = new RoleRequest("GUEST", "Guest role", 2L);
    RoleRequest adminRestrictedRequest = new RoleRequest("ADMIN", "Admin role", 2L);

    // Mocks
    when(roleRepository.findById(1L)).thenReturn(Optional.of(existing));
    when(groupRepository.findById(2L)).thenReturn(Optional.of(group));
    when(roleRepository.findByNameAndGroup("GUEST", group)).thenReturn(Optional.empty());
    when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

    // Execution logic
    if (testRole == TestRole.USER) {
        assertThrows(AccessDeniedException.class, () -> roleService.updateRole(1L, updateRequest));
    } else if (testRole == TestRole.ADMIN &&
            ("ADMIN".equals(adminRestrictedRequest.name()) || "SUPER_ADMIN".equals(adminRestrictedRequest.name()))) {
        AccessDeniedException ex = assertThrows(AccessDeniedException.class, () -> roleService.updateRole(1L, adminRestrictedRequest));
        assertEquals("You do not have permission to perform this action.", ex.getMessage());
    } else {
        Role updated = roleService.updateRole(1L, updateRequest);

        // his confirms updateRoleByAuthority was executed
        assertEquals("GUEST", updated.getName());
        assertEquals("Guest role", updated.getDescription());
    }
}


    @Test
    void testUpdateRole_duplicateName() {
        mockSecurityContext(TestRole.SUPER_ADMIN);

        Group oldGroup = new Group(3L, "Yash", "Desc");
        Role existing = new Role(1L, "USER", "Old desc");
        existing.setGroup(oldGroup);

        Group newGroup = new Group(2L, "Yash", "desc");
        Role conflictingRole = new Role(2L, "GUEST", "Already exists");
        conflictingRole.setGroup(newGroup);

        RoleRequest updateRequest = new RoleRequest("GUEST", "New desc", 2L);

        when(roleRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(groupRepository.findById(2L)).thenReturn(Optional.of(newGroup));
        when(roleRepository.findByNameAndGroup("GUEST", newGroup)).thenReturn(Optional.of(conflictingRole));

        assertThrows(IllegalArgumentException.class, () -> roleService.updateRole(1L, updateRequest));
    }


    @Test
    void testUpdateRole_notFound() {
        mockSecurityContext(TestRole.SUPER_ADMIN);
        when(roleRepository.findById(50L)).thenReturn(Optional.empty());
        RoleRequest updateRequest = new RoleRequest("GUEST", "New desc",3L);
        assertThrows(RuntimeException.class, () -> roleService.updateRole(50L, updateRequest));
    }
    @Test
    void testUpdateRoleByAuthority_success() {
        // Setup
        Role existingRole = new Role(10L, "USER", "Old description");
        RoleRequest request = new RoleRequest("ADMIN", "Updated description", 2L);

        when(roleRepository.findById(10L)).thenReturn(Optional.of(existingRole));
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

        // Execute
        Role updatedRole = roleService.updateRoleByAuthority(10L, request);

        // Verify
        assertEquals("ADMIN", updatedRole.getName());
        assertEquals("Updated description", updatedRole.getDescription());
    }


    // DELETE ROLE
    @ParameterizedTest
    @EnumSource(TestRole.class)
    void testDeleteRole(TestRole testRole) {
        mockSecurityContext(testRole);
        Role roleToDelete = new Role(2L, "USER", "User role");

        when(roleRepository.findById(2L)).thenReturn(Optional.of(roleToDelete));
        when(roleRepository.existsById(2L)).thenReturn(true);

        if (testRole == TestRole.USER) {
            assertThrows(AccessDeniedException.class, () -> roleService.deleteRole(2L));
        } else {
            assertDoesNotThrow(() -> roleService.deleteRole(2L));
            verify(roleRepository).deleteById(2L);
        }
    }

    @Test
    void testDeleteRole_notFound() {
        mockSecurityContext(TestRole.SUPER_ADMIN);
        when(roleRepository.existsById(99L)).thenReturn(false);
        assertThrows(RuntimeException.class, () -> roleService.deleteRole(99L));
        RuntimeException exception= assertThrows(RuntimeException.class, () -> roleService.deleteRoleByAuthority(99L));
        assertEquals("Cannot delete. Role not found with ID: "+99,exception.getMessage());
    }

    @Test
    void testDeleteRole_adminCannotDeleteSuperAdmin() {
        mockSecurityContext(TestRole.ADMIN);
        Role superAdmin = new Role(3L, "SUPER_ADMIN", "Top role");

        when(roleRepository.findById(3L)).thenReturn(Optional.of(superAdmin));
        when(roleRepository.existsById(3L)).thenReturn(true);

        assertThrows(AccessDeniedException.class, () -> roleService.deleteRole(3L));
    }

    @Test
    void testDeleteRole_superAdminCannotDeleteSelf() {
        mockSecurityContext(TestRole.SUPER_ADMIN);
        when(authentication.getName()).thenReturn("super_admin@example.com");

        Role superAdmin = new Role(3L, "SUPER_ADMIN", "Top role");
        when(roleRepository.findById(3L)).thenReturn(Optional.of(superAdmin));
        when(roleRepository.existsById(3L)).thenReturn(true);

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            roleService.deleteRole(3L);
        });
        assertEquals("You do not have permission to perform this action.", exception.getMessage());
        verify(roleRepository, never()).deleteById(anyLong());
    }

    @Test
    void shouldThrowExceptionIfGroupNotFound() {
        mockSecurityContext(TestRole.USER);

        Long invalidGroupId = 404L;
        when(groupRepository.findById(invalidGroupId)).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                roleService.getRolesByGroupId(invalidGroupId));

        assertEquals("Group not found", ex.getMessage());
    }

    @Test
    void shouldFilterPrivilegedRolesForAdmin() {
        mockSecurityContext(TestRole.ADMIN);

        Long groupId = 3L;
        Group group = new Group(groupId, "Finance","");
        Role userRole = new Role(301L, "USER", "Accountant");
        userRole.setGroup(group);
        Role superAdminRole = new Role(302L, "SUPER_ADMIN", "Finance Chief");
        superAdminRole.setGroup(group);
        List<Role> roles = List.of(userRole, superAdminRole);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(roleRepository.findByGroup(group)).thenReturn(roles);

        List<Role> result = roleService.getRolesByGroupId(groupId);

        assertEquals(1, result.size());
        assertTrue(result.contains(userRole));
    }

    @Test
    void shouldFilterPrivilegedRolesForUser() {
        mockSecurityContext(TestRole.USER);

        Long groupId = 2L;
        Group group = new Group(groupId, "Yash","");
        Role userRole = new Role(201L, "USER", "Yash Rep");
        userRole.setGroup(group);
        Role adminRole = new Role(202L, "ADMIN", "Yash Admin");
        adminRole.setGroup(group);
        Role superAdminRole = new Role(203L, "SUPER_ADMIN", "Marketing Boss");
        superAdminRole.setGroup(group);

        List<Role> roles = List.of(userRole, adminRole, superAdminRole);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(roleRepository.findByGroup(group)).thenReturn(roles);

        List<Role> result = roleService.getRolesByGroupId(groupId);

        assertEquals(1, result.size());
        assertTrue(result.contains(userRole));
    }

    @Test
    void shouldReturnAllRolesForSuperAdmin() {
        mockSecurityContext(TestRole.SUPER_ADMIN);

        Long groupId = 1L;
        Group group = new Group(groupId, "JD","");
        List<Role> roles = List.of(
                new Role(101L, "USER", "Standard User"),
                new Role(102L, "ADMIN", "Admin Role"),
                new Role(103L, "SUPER_ADMIN", "Top Role")
        );
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(roleRepository.findByGroup(group)).thenReturn(roles);

        List<Role> result = roleService.getRolesByGroupId(groupId);

        assertEquals(3, result.size());
        assertTrue(result.containsAll(roles));
    }

    @Test
    void testToString() {
        Role role = new Role(1L, "ADMIN", "Administrator role with full access");
        role.setId(1L);
        String expected = "Role{id=1, name='ADMIN', description='Administrator role with full access'}";

        String actual = role.toString();

        assertEquals(expected, actual);
    }
//    @Test
//    void shouldCreateRoleResponseRecordCorrectly() {
//        Long id = 101L;
//        String name = "Manager";
//        String description = "Manages team operations";
//        Long groupId = 20L;
//        String groupName = "Leadership";
//
//        RoleResponse response = new RoleResponse(id, name, description, groupId, groupName);
//        assertEquals(id, response.id());
//        assertEquals(name, response.name());
//        assertEquals(description, response.description());
//    }
@Test
void shouldCreateRoleResponseFromCreatedRole() {
    // Setup request
    RoleRequest request = new RoleRequest("Manager", "Manages team operations", 20L);

    Group group = new Group(20L, "Leadership", "desc");

    // Mock behavior
    when(groupRepository.findById(20L)).thenReturn(Optional.of(group));
    when(roleRepository.findByNameAndGroup("Manager", group)).thenReturn(Optional.empty());

    Role savedRole = new Role(101L, "Manager", "Manages team operations");
    savedRole.setGroup(group);

    when(roleRepository.save(any(Role.class))).thenReturn(savedRole);

    // Call method under test
    Role role = roleService.createRoleByAuthority(request);

    RoleResponse response = new RoleResponse(
            role.getId(),
            role.getName(),
            role.getDescription(),
            role.getGroup().getId(),
            role.getGroup().getName()
    );

    // Assertions
    assertEquals(101L, response.id());
    assertEquals("Manager", response.name());
    assertEquals("Manages team operations", response.description());
    assertEquals(20L, response.groupId());
    assertEquals("Leadership", response.groupName());
}


    @Test
    void testGetAllRole_asSuperAdmin_returnsAllRoles() {
        mockSecurityContext(TestRole.SUPER_ADMIN);

        // Mock User and UserDetailsImpl
        User mockUser = new User();
        mockUser.setGroupId(3L);

        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
        when(userDetails.getUser()).thenReturn(mockUser);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        List<Role> mockRoles = List.of(
                new Role(1L, "USER", "User role"),
                new Role(2L, "ADMIN", "Admin role"),
                new Role(3L, "SUPER_ADMIN", "SuperAdmin role")
        );

        when(roleRepository.findAll()).thenReturn(mockRoles);

        List<Role> result = roleService.getAllRole();

        assertEquals(3, result.size());
    }

    @Test
    void testGetAllRole_asAdmin_filtersPrivilegedRolesAndGroupOnly() {
        mockSecurityContext(TestRole.ADMIN);

        // Mock User with Group ID 3
        User mockUser = new User();
        mockUser.setGroupId(3L);

        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
        when(userDetails.getUser()).thenReturn(mockUser);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        // Mock Role objects
        Role role1 = mock(Role.class);
        when(role1.getName()).thenReturn("USER");
        when(role1.getGroupId()).thenReturn(3L);

        Role role2 = mock(Role.class);
        when(role2.getName()).thenReturn("SUPER_ADMIN");
        when(role2.getGroupId()).thenReturn(3L);

        Role role3 = mock(Role.class);
        when(role3.getName()).thenReturn("ADMIN");
        when(role3.getGroupId()).thenReturn(2L);

        Role role4 = mock(Role.class);
        when(role4.getName()).thenReturn("USER");
        when(role4.getGroupId()).thenReturn(4L);

        List<Role> mockRoles = List.of(role1, role2, role3, role4);
        when(roleRepository.findAll()).thenReturn(mockRoles);

        List<Role> result = roleService.getAllRole();

        // Only role1 should pass: non-privileged and same group
        assertEquals(1, result.size());
        assertEquals("USER", result.get(0).getName());
        assertEquals(3L, result.get(0).getGroupId());
    }

    @Test
    void testCreateRoleByAuthority_unauthenticatedUser_throwsException() {
        // Setup
        RoleRequest request = new RoleRequest("VIEWER", "View-only role", null); // groupId is null → triggers getCurrentUser()

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(null); // Simulate unauthenticated user
        SecurityContextHolder.setContext(securityContext);

        // Execute & Verify
        RuntimeException ex = assertThrows(RuntimeException.class, () -> roleService.createRoleByAuthority(request));
        assertEquals(ServiceConstants.USER_NOT_AUTHENTICATED, ex.getMessage());
    }
    @Test
    void testCreateRoleByAuthority_duplicateRoleThrowsException() {
        // Setup group and user
        Group group = new Group(4L, "AdminGroup", "desc");
        RoleRequest request = new RoleRequest("ADMIN", "Admin role", 4L);

        Role existingRole = new Role(99L, "ADMIN", "Already exists");
        existingRole.setGroup(group);

        when(groupRepository.findById(4L)).thenReturn(Optional.of(group));
        when(roleRepository.findByNameAndGroup("ADMIN", group)).thenReturn(Optional.of(existingRole));

        // Execute & Verify
        DuplicateUserException ex = assertThrows(DuplicateUserException.class, () -> roleService.createRoleByAuthority(request));
        assertEquals(ServiceConstants.ROLE_ALREADY_PRESENT, ex.getMessage());
    }
    @Test
    void testCreateRoleByAuthority_nullGroupId_resolvesWithCurrentUserGroup() {
        // Setup current user
        User currentUser = new User();
        currentUser.setGroupId(5L);

        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
        when(userDetails.getUser()).thenReturn(currentUser);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        Group resolvedGroup = new Group(5L, "CurrentUserGroup", "desc");
        RoleRequest request = new RoleRequest("REVIEWER", "Review permission", null);

        when(groupRepository.findById(5L)).thenReturn(Optional.of(resolvedGroup));
        when(roleRepository.findByNameAndGroup("REVIEWER", resolvedGroup)).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

        // Execute
        Role result = roleService.createRoleByAuthority(request);

        // Verify
        assertEquals("REVIEWER", result.getName());
        assertEquals("Review permission", result.getDescription());
        assertEquals(resolvedGroup, result.getGroup());
    }



}
