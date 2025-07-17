package com.security.api.service.impl;

import com.security.api.common.constants.RoleConstants;
import com.security.api.dtos.request.RoleRequest;
import com.security.api.dtos.response.RoleResponse;
import com.security.api.entity.Group;
import com.security.api.entity.Role;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.repository.GroupRepository;
import com.security.api.repository.RoleRepository;
import com.security.api.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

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
                throw new AccessDeniedException("You are not authorized to access this resource.");
            }
            role = createRoleByAuthority(request);
        } else {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException("You are not authorized to access this resource.");
            }
            role = createRoleByAuthority(request);
        }
        return role;
    }

    public Role createRoleByAuthority(RoleRequest request) {
        if(roleRepository !=null) {
            Optional<Role> opt= roleRepository.findByName(request.name());
            if(opt.isPresent()) {
                throw new DuplicateUserException("Role is already present.");
            }
        }
        Group group = groupRepository.findById(request.groupId()).orElseThrow();
        Role role = new Role();
        role.setName(request.name());
        role.setDescription(request.description());
        role.setGroup(group);
        return roleRepository.save(role);
    }

    @Override
    public List<RoleResponse> getAllRole() {
        String currentRole = getCurrentRole();
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<Role> allRoles = roleRepository.findAll();
        List<Role> filteredRoles;
        if (RoleConstants.isSuperAdmin(currentRole)) {
            filteredRoles = allRoles;
        } else {
            filteredRoles = allRoles.stream()
                    .filter(role -> {
                        String targetRole = role.getName();
                        return !RoleConstants.isAdmin(targetRole) && !RoleConstants.isSuperAdmin(targetRole);
                    })
                    .collect(Collectors.toList());        }
        return filteredRoles.stream()
                .map(role -> new RoleResponse(
                        role.getId(),
                        role.getName(),
                        role.getDescription(),
                        role.getGroupId(),
                        role.getGroupName()
                ))
                .collect(Collectors.toList());
//        return filteredRoles;
    }

    @Override
    public Role getRoleById(long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with ID: " + id));
    }

    @Override
    public Role updateRole(long id, RoleRequest request) {
        Role role;
        String currentRole = getCurrentRole();
        String targetRole = request.name();
        Optional<Role> existingRole = roleRepository.findByName(targetRole);
        if (existingRole.isPresent() && existingRole.get().getId() != id) {
            throw new IllegalArgumentException("Role name '" + targetRole + "' is already in use.");
        }
        if (RoleConstants.isSuperAdmin(currentRole) && !RoleConstants.isSuperAdmin(targetRole)) {
            role = updateRoleByAuthority(id, request);
        } else if (RoleConstants.isAdmin(currentRole)) {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException("You are not authorized to access this resource.");
            }
            role = updateRoleByAuthority(id, request);
        } else {
                throw new AccessDeniedException("You are not authorized to access this resource.");
        }
        return role;
    }

    public Role updateRoleByAuthority(long id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with ID: " + id));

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
                throw new AccessDeniedException("You are not authorized to access this resource.");
            }
            deleteRoleByAuthority(id);
        } else {
            throw new AccessDeniedException("You are not authorized to access this resource.");
        }
    }

    public void deleteRoleByAuthority(Long id){
        if (!roleRepository.existsById(id)) {
            throw new RuntimeException("Cannot delete. Role not found with ID: " + id);
        }
        roleRepository.deleteById(id);
    }

    public static String getCurrentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentRole = auth.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("NO_ROLE");
        return currentRole;
    }

    public String getTargetRoleById(Long id) {
        return roleRepository.findById(id)
                .map(Role::getName)
                .orElseThrow(() -> new RuntimeException("Role not found with ID: " + id));
    }
}
