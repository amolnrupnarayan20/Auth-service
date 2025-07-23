package com.security.api.service.impl;

import com.security.api.common.constants.ControllerConstants;
import com.security.api.common.constants.RoleConstants;
import com.security.api.common.constants.ServiceConstants;
import com.security.api.dtos.request.RoleRequest;
import com.security.api.entity.Group;
import com.security.api.entity.Role;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.entity.User;
import com.security.api.repository.GroupRepository;
import com.security.api.repository.RoleRepository;
import com.security.api.security.UserDetailsImpl;
import com.security.api.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Override
    public Role createRole(RoleRequest request) {
        Role role;
        String currentRole = getCurrentRole();
        String targetRole = request.name();
        if (RoleConstants.isSuperAdmin(currentRole) && !RoleConstants.isSuperAdmin(targetRole)) {
            role = createRoleByAuthority(request);
        } else if (RoleConstants.isAdmin(currentRole)) {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            }
            role = createRoleByAuthority(request);
        } else {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            }
            role = createRoleByAuthority(request);
        }
        return role;
    }

    public Role createRoleByAuthority(RoleRequest request) {
        Role role = new Role();
        Group group;
        if (request.groupId() == null) {
            group = groupRepository.findById(getCurrentUser().getGroupId()).orElseThrow();
        } else {
            group = groupRepository.findById(request.groupId()).orElseThrow();
        }
        role.setGroup(group);
        Optional<Role> opt = roleRepository.findByNameAndGroup(request.name(), group);
        if (opt.isPresent()) {
            throw new DuplicateUserException(ServiceConstants.ROLE_ALREADY_PRESENT);
        }
        role.setName(request.name());
        role.setDescription(request.description());
        return roleRepository.save(role);
    }

    @Override
    public List<Role> getAllRole() {
        String currentRole = getCurrentRole();
        List<Role> allRoles = roleRepository.findAll();
        List<Role> filteredRoles;
        Long groupIdCurrent;
        if (currentRole != null && currentRole != ServiceConstants.ROLE_ANONYMOUS) {
            groupIdCurrent = getCurrentUser().getGroupId();
        } else {
            groupIdCurrent = null;
        }
        if (RoleConstants.isSuperAdmin(currentRole)) {
            filteredRoles = allRoles;
        } else {
            filteredRoles = allRoles.stream()
                    .filter(role -> {
                        String targetRole = role.getName();
                        return !RoleConstants.isAdmin(targetRole) && !RoleConstants.isSuperAdmin(targetRole);
                    })
                    .collect(Collectors.toList());
            if(currentRole != null && currentRole != ServiceConstants.ROLE_ANONYMOUS){
                filteredRoles = filteredRoles.stream()
                        .filter(role -> groupIdCurrent.equals(role.getGroupId()))
                        .collect(Collectors.toList());
            }
        }
        return filteredRoles.stream().
                sorted(Comparator.comparing(Role::getGroupName, Comparator.nullsLast(String::compareToIgnoreCase))).
                collect(Collectors.toList());
    }

    @Override
    public Role getRoleById(long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(ServiceConstants.ROLE_NOT_FOUND_WITH_ID + id));
    }

    @Override
    public Role updateRole(long id, RoleRequest request) {
        Role role;
        String currentRole = getCurrentRole();
        String targetRole = request.name();
        Group group = groupRepository.findById(request.groupId()).orElseThrow();
        Optional<Role> existingRole = roleRepository.findByNameAndGroup(targetRole, group);

        if (existingRole.isPresent() && !existingRole.get().getId().equals(id)) {
            throw new IllegalArgumentException(
                    String.format(ServiceConstants.ROLE_ALREADY_EXISTS_FOR_GROUP, targetRole));
        }
        if (RoleConstants.isSuperAdmin(currentRole) && !RoleConstants.isSuperAdmin(targetRole)) {
            role = updateRoleByAuthority(id, request);
        } else if (RoleConstants.isAdmin(currentRole)) {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            }
            role = updateRoleByAuthority(id, request);
        } else {
            throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
        }
        return role;
    }

    public Role updateRoleByAuthority(long id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(ServiceConstants.ROLE_NOT_FOUND_WITH_ID + id));

        role.setName(request.name());
        role.setDescription(request.description());

        return roleRepository.save(role);
    }

    @Override
    public void deleteRole(long id) {
        String currentRole = getCurrentRole();
        String targetRole = getTargetRoleById(id);
        if (RoleConstants.isSuperAdmin(currentRole) && !RoleConstants.isSuperAdmin(targetRole)) {
            deleteRoleByAuthority(id);
        } else if (RoleConstants.isAdmin(currentRole)) {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            }
            deleteRoleByAuthority(id);
        } else {
            throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
        }
    }

    public void deleteRoleByAuthority(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new RuntimeException(ServiceConstants.ROLE_NOT_FOUND_CANNOT_DELETE + id);
        }
        roleRepository.deleteById(id);
    }

    public List<Role> getRolesByGroupId(Long groupId) {
        List<Role> filteredRoles;
        List<Role> allRoles = roleRepository.findByGroup(
                groupRepository.findById(groupId)
                        .orElseThrow(() -> new IllegalArgumentException(ServiceConstants.GROUP_NOT_FOUND)));

        String currentRole = getCurrentRole();
        if (RoleConstants.isSuperAdmin(currentRole)) {
            filteredRoles = allRoles;
        } else {
            filteredRoles = allRoles.stream()
                    .filter(role -> {
                        String targetRole = role.getName();
                        return !RoleConstants.isAdmin(targetRole) && !RoleConstants.isSuperAdmin(targetRole);
                    })
                    .collect(Collectors.toList());
        }

        return filteredRoles;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetailsImpl userDetails) {
            return userDetails.getUser();
        }
        throw new RuntimeException(ServiceConstants.USER_NOT_AUTHENTICATED);
    }

    public static String getCurrentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentRole = auth.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse(ServiceConstants.ROLE_NO_ROLE);
        return currentRole;
    }

    public String getTargetRoleById(Long id) {
        return roleRepository.findById(id)
                .map(Role::getName)
                .orElseThrow(() -> new RuntimeException(ServiceConstants.ROLE_NOT_FOUND_WITH_ID + id));
    }
}
