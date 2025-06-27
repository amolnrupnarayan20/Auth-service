package com.security.api.serviceImpl;



import com.security.api.dtos.request.RoleRequest;
import com.security.api.entity.Role;
import com.security.api.exception.DuplicateUserException;
import com.security.api.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoleServiceImplTest {

    @InjectMocks
    private RoleServiceImpl roleService;

    @Mock
    private RoleRepository roleRepository;

    private Role sampleRole;

    private RoleRequest sampleRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleRequest = new RoleRequest("ADMIN", "Administrator role");
        sampleRole = new Role();
        sampleRole.setId(1L);
        sampleRole.setName("ADMIN");
        sampleRole.setDescription("Administrator role");
    }

    @Test
    void createRole_success() {
        RoleRequest request = new RoleRequest("ADMIN", "Administrator role");

        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

        Role saved = roleService.createRole(sampleRequest);

        assertEquals("ADMIN", saved.getName());
        assertEquals("Administrator role", saved.getDescription());
    }

    @Test
    void createRole_duplicateRole_throwsException() {
        RoleRequest request = new RoleRequest("ADMIN", "Admin role");
        Role existing = new Role();
        existing.setName("ADMIN");

        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateUserException.class, () -> roleService.createRole(sampleRequest));
    }

    @Test
    void getAllRole_success() {
        List<Role> roles = List.of(new Role(), new Role());
        when(roleRepository.findAll()).thenReturn(roles);

        List<Role> result = roleService.getAllRole();

        assertEquals(2, result.size());
    }

    @Test
    void getRoleById_success() {
        Role role = new Role();
        role.setId(1L);
        role.setName("USER");

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

        Role found = roleService.getRoleById(1L);

        assertEquals("USER", found.getName());
    }

    @Test
    void getRoleById_notFound_throwsException() {
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> roleService.getRoleById(99L));
        assertTrue(exception.getMessage().contains("Role not found"));
    }

    @Test
    void updateRole_success() {
        Role role = new Role();
        role.setId(1L);
        role.setName("USER");

        RoleRequest request = new RoleRequest("MODERATOR", "Moderator role");

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

        Role updated = roleService.updateRole(1L, sampleRequest);

        assertEquals("ADMIN", updated.getName());
        assertEquals("Administrator role", updated.getDescription());
    }

    @Test
    void updateRole_notFound_throwsException() {
        RoleRequest request = new RoleRequest("MOD", "desc");

        when(roleRepository.findById(50L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> roleService.updateRole(50L, sampleRequest));
        assertTrue(exception.getMessage().contains("Role not found"));
    }

    @Test
    void deleteRole_success() {
        when(roleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(roleRepository).deleteById(1L);

        assertDoesNotThrow(() -> roleService.deleteRole(1L));
        verify(roleRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteRole_notFound_throwsException() {
        when(roleRepository.existsById(2L)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> roleService.deleteRole(2L));
        assertTrue(exception.getMessage().contains("Role not found"));
    }
}
