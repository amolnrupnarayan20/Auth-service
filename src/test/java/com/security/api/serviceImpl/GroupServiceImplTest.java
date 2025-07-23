package com.security.api.serviceImpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.api.common.constants.RoleConstants;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.dtos.request.GroupRequest;
import com.security.api.entity.Group;
import com.security.api.entity.Role;
import com.security.api.repository.GroupRepository;
import com.security.api.service.GroupService;
import com.security.api.service.impl.GroupServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class GroupServiceImplTest {

    @InjectMocks
    private GroupServiceImpl groupService;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    private GroupRequest request;
    private Group savedGroup;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Set up mock role as SUPER_ADMIN
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getAuthorities()).thenReturn((Collection)List.of(new SimpleGrantedAuthority(RoleConstants.SUPER_ADMIN)));
        SecurityContextHolder.setContext(securityContext);

        request = new GroupRequest("Developers", "Tech Team");
        savedGroup = new Group(1L, "Developers", "Tech Team");
    }

    @Test
    void shouldCreateGroup_ifNotDuplicateAndHasSuperAdminRole() {
        when(groupRepository.findByName("Developers")).thenReturn(Optional.empty());
        when(groupRepository.save(any(Group.class))).thenReturn(savedGroup);

        Group result = groupService.createGroup(request);

        assertThat(result.getName()).isEqualTo("Developers");
        verify(groupRepository).save(any(Group.class));
    }

    @Test
    void shouldThrowDuplicateUserException_ifGroupAlreadyExists() {
        when(groupRepository.findByName("Developers")).thenReturn(Optional.of(savedGroup));

        assertThatThrownBy(() -> groupService.createGroup(request))
                .isInstanceOf(DuplicateUserException.class)
                .hasMessage("Group is already present");
    }

    @Test
    void shouldThrowAccessDeniedException_whenNonSuperAdminCreatesGroup() {
        // Change role
        when(authentication.getAuthorities()).thenReturn((Collection)List.of(new SimpleGrantedAuthority("ADMIN")));

        assertThatThrownBy(() -> groupService.createGroup(request))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("You do not have permission to perform this action.");
    }

    @Test
    void shouldReturnAllGroups() {
        List<Group> groups = List.of(savedGroup);
        when(groupRepository.findAll()).thenReturn(groups);

        List<Group> result = groupService.getAllGroup();

        assertThat(result).hasSize(1).containsExactly(savedGroup);
    }

    @Test
    void shouldReturnGroupById_ifExists() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(savedGroup));

        Group result = groupService.getGroupById(1L);

        assertThat(result.getName()).isEqualTo("Developers");
    }

    @Test
    void shouldThrowException_ifGroupNotFoundById() {
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.getGroupById(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Group not found");
    }

    @Test
    void shouldUpdateGroup_ifSuperAdminAndExists() {
        GroupRequest updateRequest = new GroupRequest("QA", "Quality Assurance");
        when(groupRepository.findById(1L)).thenReturn(Optional.of(savedGroup));
        when(groupRepository.save(any(Group.class))).thenAnswer(i -> i.getArgument(0));

        Group updated = groupService.updateGroup(1L, updateRequest);

        assertThat(updated.getName()).isEqualTo("QA");
        assertThat(updated.getDescription()).isEqualTo("Quality Assurance");
    }

    @Test
    void shouldThrowException_whenUpdatingNonExistentGroup() {
        GroupRequest updateRequest = new GroupRequest("QA", "Quality Assurance");
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.updateGroup(1L, updateRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Group not found");
    }

    @Test
    void shouldDeleteGroup_ifSuperAdminAndExists() {
        when(groupRepository.existsById(1L)).thenReturn(true);

        groupService.deleteGroup(1L);

        verify(groupRepository).deleteById(1L);
    }

    @Test
    void shouldThrowException_ifGroupDoesNotExistForDelete() {
        when(groupRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> groupService.deleteGroup(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Cannot delete");
    }

    @Test
    void shouldThrowAccessDeniedException_whenNonSuperAdminDeletesGroup() {
        when(authentication.getAuthorities()).thenReturn((Collection)List.of(new SimpleGrantedAuthority("USER")));

        assertThatThrownBy(() -> groupService.deleteGroup(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
    @Test
    void shouldReturnFormattedGroupString() {
        Group group = new Group(1L, "DevOps", "Infrastructure team");

        String expected = "Group{id=1, name='DevOps', description='Infrastructure team'}";
        String actual = group.toString();

        assertEquals(expected, actual);
    }
    @Test
    void testGetGroupNameAndId() {
        Group mockGroup = new Group();
        mockGroup.setName("Admin");
        mockGroup.setId(101L);

        Role role = new Role();
        role.setGroup(mockGroup);

        assertEquals("Admin", role.getGroupName());
        assertEquals(101L, role.getGroupId());
        assertEquals(mockGroup, role.getGroup());
    }
    @Test
    void testJsonSerialization() throws JsonProcessingException {
        Group group = new Group();
        group.setName("Finance");
        group.setId(202L);

        Role role = new Role();
        role.setGroup(group);

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(role);

        assertTrue(json.contains("groupName"));
        assertTrue(json.contains("Finance"));
        assertTrue(json.contains("groupId"));
    }

}
