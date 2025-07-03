package com.security.api.serviceImpl;

import com.security.api.dtos.request.RoleRequest;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.exception.DuplicateUserException;
import com.security.api.repository.RoleRepository;
import com.security.api.repository.UserRepository;
import com.security.api.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public Role createRole(RoleRequest request) {
        Role role;
        String currentRole = getCurrentRole();
        String targetRole = request.name();
        if ("SUPER_ADMIN".equals(currentRole) && !"SUPER_ADMIN".equals(targetRole)) {
            role = createRoleByAuthority(request);
        } else if ("ADMIN".equals(currentRole)) {
            if ("SUPER_ADMIN".equals(targetRole) || "ADMIN".equals(targetRole)) {
                throw new AccessDeniedException("You are not authorized to access this resource.");
            }
            role = createRoleByAuthority(request);
        } else {
            if ("SUPER_ADMIN".equals(targetRole) || "ADMIN".equals(targetRole)) {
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
        Role role = new Role();
        role.setName(request.name());
        role.setDescription(request.description());
        return roleRepository.save(role);
    }

    @Override
    public List<Role> getAllRole() {
        String currentRole = getCurrentRole();
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<Role> allRoles = roleRepository.findAll();
        List<Role> filteredRoles;
        if ("SUPER_ADMIN".equals(currentRole)) {
            filteredRoles = allRoles;
        } else if ("ADMIN".equals(currentRole)) {
            filteredRoles = allRoles.stream()
                    .filter(role -> {
                        String targetRole = role.getName();
                        return !"ADMIN".equalsIgnoreCase(targetRole) && !"SUPER_ADMIN".equalsIgnoreCase(targetRole);
                    })
                    .collect(Collectors.toList());
        } else {
            throw new AccessDeniedException("You are not authorized to access this resource.");
        }
        return filteredRoles;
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
        if ("SUPER_ADMIN".equals(currentRole) && !"SUPER_ADMIN".equals(targetRole)) {
            role = updateRoleByAuthority(id, request);
        } else if ("ADMIN".equals(currentRole)) {
            if ("SUPER_ADMIN".equals(targetRole) || "ADMIN".equals(targetRole)) {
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
        if ("SUPER_ADMIN".equals(currentRole) && !"SUPER_ADMIN".equals(targetRole)) {
            deleteRoleByAuthority(id);
        } else if ("ADMIN".equals(currentRole)) {
            if ("SUPER_ADMIN".equals(targetRole) || "ADMIN".equals(targetRole)) {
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
