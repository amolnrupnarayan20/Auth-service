package com.security.api.security;

import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.repository.RoleRepository;
import com.security.api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UserDetailServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        String roleName = roleRepository.findById(user.getRole().getId())
                .map(Role::getName)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + user.getRole().getId()));

        return new UserDetailsImpl(user, roleName);
    }
}
