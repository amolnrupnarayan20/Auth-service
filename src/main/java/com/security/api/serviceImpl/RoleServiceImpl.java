package com.security.api.serviceImpl;

import com.security.api.dtos.request.RoleRequest;
import com.security.api.entity.Role;
import com.security.api.exception.DuplicateUserException;
import com.security.api.repository.RoleRepository;
import com.security.api.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    RoleRepository roleRepository;

    @Override
    public Role createRole(RoleRequest request) {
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
        return roleRepository.findAll();
    }

    @Override
    public Role getRoleById(long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with ID: " + id));
    }

    @Override
    public Role updateRole(long id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with ID: " + id));

        role.setName(request.name());
        role.setDescription(request.description());

        return roleRepository.save(role);
    }

    @Override
    public void deleteRole(long id) {
        if (!roleRepository.existsById(id)) {
            throw new RuntimeException("Cannot delete. Role not found with ID: " + id);
        }
        roleRepository.deleteById(id);
    }
}
