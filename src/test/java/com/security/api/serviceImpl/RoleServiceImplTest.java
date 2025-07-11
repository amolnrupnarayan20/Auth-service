package com.security.api.serviceImpl;

import com.security.api.dtos.request.RoleRequest;
import com.security.api.entity.Role;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.repository.RoleRepository;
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

    enum TestRole {
        USER, ADMIN, SUPER_ADMIN
    }

    @InjectMocks
    private RoleServiceImpl roleService;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private Authentication authentication;

    private RoleRequest sampleRequest;
    private Role sampleRole;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleRequest = new RoleRequest("USER", "Basic user role");
        sampleRole = new Role(1L, "USER", "Basic user role");
    }

    private void mockSecurityContext(TestRole testRole) {
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getAuthorities())
                .thenReturn((Collection)List.of(new SimpleGrantedAuthority(testRole.name())));
        when(authentication.getName()).thenReturn(testRole.name().toLowerCase() + "@example.com");
        SecurityContextHolder.setContext(securityContext);
    }
    @ParameterizedTest
    @EnumSource(TestRole.class)
    void testCreateRole(TestRole testRole) {
        mockSecurityContext(testRole);
        RoleRequest request = new RoleRequest("USER", "Can only view");
        RoleRequest request1 = new RoleRequest("ADMIN", "Admin can add");
        RoleRequest request2 = new RoleRequest("SUPER_ADMIN", "SUPER_Admin can add");

        when(roleRepository.findByName("USER")).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

        if (testRole == TestRole.USER) {
            AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
                roleService.createRole(request1);
            });
            AccessDeniedException exception1 = assertThrows(AccessDeniedException.class, () -> {
                roleService.createRole(request2);
            });
            assertEquals("You are not authorized to access this resource.", exception.getMessage());
            assertEquals("You are not authorized to access this resource.", exception1.getMessage());

            verify(roleRepository, never()).save(any());
            Role r= roleService.createRole(request);
            assertEquals("USER", r.getName());
            assertEquals("Can only view", r.getDescription());
        } else {
            Role saved = roleService.createRole(request);
            assertEquals("USER", saved.getName());
            assertEquals("Can only view", saved.getDescription());
            verify(roleRepository).save(any());
        }
    }

    @ParameterizedTest
    @EnumSource(TestRole.class)
    void testCreateDuplicateRole(TestRole testRole) {
        mockSecurityContext(testRole);
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(sampleRole));

        if (testRole == TestRole.USER) {
            DuplicateUserException exception = assertThrows(DuplicateUserException.class, () -> {
                roleService.createRole(sampleRequest);
            });
            assertEquals("Role is already present.", exception.getMessage());
            verify(roleRepository, never()).save(any());
        } else {
            DuplicateUserException exception = assertThrows(DuplicateUserException.class, () -> {
                roleService.createRole(sampleRequest);
            });
            assertEquals("Role is already present.", exception.getMessage());
            verify(roleRepository, never()).save(any());
        }
    }


    @Test
    void testCreateRole_AdminCannotCreateSuperAdmin() {
        mockSecurityContext(TestRole.ADMIN);
        RoleRequest request = new RoleRequest("SUPER_ADMIN", "Top role");
        assertThrows(AccessDeniedException.class, () -> roleService.createRole(request));
    }

    // GET ALL ROLES
    @ParameterizedTest
    @EnumSource(TestRole.class)
    void testGetAllRoles(TestRole testRole) {
        mockSecurityContext(testRole);
        List<Role> roles = List.of(
                new Role(1L, "USER", "User role"),
                new Role(2L, "ADMIN", "Admin role"),
                new Role(3L, "SUPER_ADMIN", "Super admin role")
        );
        when(roleRepository.findAll()).thenReturn(roles);

        List<Role> result = roleService.getAllRole();

        if (testRole == TestRole.SUPER_ADMIN) {
            assertEquals(3, result.size());
        }
        else if(testRole==TestRole.ADMIN){
            assertEquals(1, result.size());
        }
        else {
            assertEquals(1, result.size());
            assertEquals("USER", result.get(0).getName());
        }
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

    // UPDATE ROLE
    @ParameterizedTest
    @EnumSource(TestRole.class)
    void testUpdateRole(TestRole testRole) {
        mockSecurityContext(testRole);
        RoleRequest updateRequest = new RoleRequest("GUEST", "Guest role");
        Role existing = new Role(1L, "USER", "Old desc");

        RoleRequest updateRequestForAdmin = new RoleRequest("ADMIN", "Guest role");
        RoleRequest updateRequestForSuperAdmin = new RoleRequest("SUPER_ADMIN", "Guest role");

        when(roleRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(roleRepository.findByName("GUEST")).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

        if (testRole == TestRole.USER) {
            assertThrows(AccessDeniedException.class, () -> roleService.updateRole(1L, updateRequest));
        }
        else if(testRole==TestRole.ADMIN && (updateRequestForAdmin.name().equals("ADMIN")) ||(updateRequestForAdmin.name().equals("SUPER_ADMIN"))){
            AccessDeniedException ex=  assertThrows(AccessDeniedException.class, () -> roleService.updateRole(1L, updateRequestForAdmin));
            assertEquals("You are not authorized to access this resource.",ex.getMessage());
        }
        else {
            Role updated = roleService.updateRole(1L, updateRequest);
            assertEquals("GUEST", updated.getName());
        }
    }

    @Test
    void testUpdateRole_duplicateName() {
        mockSecurityContext(TestRole.SUPER_ADMIN);
        Role existing = new Role(1L, "USER", "Old desc");
        Role duplicate = new Role(2L, "GUEST", "Already exists");

        when(roleRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(roleRepository.findByName("GUEST")).thenReturn(Optional.of(duplicate));

        RoleRequest updateRequest = new RoleRequest("GUEST", "New desc");
        assertThrows(IllegalArgumentException.class, () -> roleService.updateRole(1L, updateRequest));
    }

    @Test
    void testUpdateRole_notFound() {
        mockSecurityContext(TestRole.SUPER_ADMIN);
        when(roleRepository.findById(50L)).thenReturn(Optional.empty());
        RoleRequest updateRequest = new RoleRequest("GUEST", "New desc");
        assertThrows(RuntimeException.class, () -> roleService.updateRole(50L, updateRequest));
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
        assertEquals("You are not authorized to access this resource.", exception.getMessage());
        verify(roleRepository, never()).deleteById(anyLong());
    }

    @Test
    void testToString() {
        Role role = new Role(1L, "ADMIN", "Administrator role with full access");
        role.setId(1L);
        String expected = "Role{id=1, name='ADMIN', description='Administrator role with full access'}";

        String actual = role.toString();

        assertEquals(expected, actual);
    }

}
