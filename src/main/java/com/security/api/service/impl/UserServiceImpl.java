package com.security.api.service.impl;

import com.security.api.common.constants.ControllerConstants;
import com.security.api.common.constants.RoleConstants;
import com.security.api.common.constants.ServiceConstants;
import com.security.api.dtos.request.ChangePasswordRequest;
import com.security.api.security.JWTUtil;
import com.security.api.dtos.request.LoginUserRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.request.UserRequest;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.ApprovalStatus;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.repository.RoleRepository;
import com.security.api.repository.UserRepository;
import com.security.api.security.UserDetailsImpl;
import com.security.api.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private JWTUtil jwtUtil;
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public User registerUser(RegisterUserRequest registerUserRequest) {
        User user = null;
        String currentRole = getCurrentRole();
        String targetRole = getTargetRoleByRoleId(registerUserRequest.roleId()).getName();

        if (RoleConstants.isSuperAdmin(currentRole)) {
            user = registerByAuthority(registerUserRequest);
            user.setForcePasswordChange(true);
            if(user.getStatus().equals(ApprovalStatus.PENDING)){
                user.setStatus(ApprovalStatus.APPROVED);
            }
        } else if (RoleConstants.isAdmin(currentRole)) {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            }
            user = registerByAuthority(registerUserRequest);
            user.setForcePasswordChange(true);
            if(user.getStatus().equals(ApprovalStatus.PENDING)){
                user.setStatus(ApprovalStatus.APPROVED);
            }
        } else {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            }
            user = registerByAuthority(registerUserRequest);
        }
        if(user != null){
            user = userRepository.save(user);
        } else {
            throw new RuntimeException(ServiceConstants.USER_REGISTER_FAILED);
        }
        return user;
    }

    public User registerByAuthority(RegisterUserRequest registerUserRequest) {
            Optional<User> opt = userRepository.findByEmail(registerUserRequest.email());
            if (opt.isPresent()) {
                throw new DuplicateUserException(ServiceConstants.USER_ALREADY_PRESENT);
            }
        User user = new User();
        user.setFirstName(registerUserRequest.firstName());
        user.setLastName(registerUserRequest.lastName());
        user.setEmail(registerUserRequest.email());
        user.setPassword(passwordEncoder.encode(registerUserRequest.password()));
        user.setRole(getTargetRoleByRoleId(registerUserRequest.roleId()));
        if(registerUserRequest.groupId() != null && registerUserRequest.groupId() != 0) {
            user.setGroupId(registerUserRequest.groupId());
        } else {
            user.setGroupId(getTargetRoleByRoleId(registerUserRequest.roleId()).getGroup().getId());
        }
        user.setPhoneNumber(registerUserRequest.phoneNumber());
        user.setCompany(registerUserRequest.company());
        user.setAddress(registerUserRequest.address());
        user.setCity(registerUserRequest.city());

        return user;
    }

    @Override
    public LoginResponse loginUser(LoginUserRequest loginUserRequest) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUserRequest.email(), loginUserRequest.password()));
        UserDetailsImpl userDetails = null;
        String token= null;
        String role= null;
        if (!authentication.isAuthenticated()) {
            throw new BadCredentialsException(ServiceConstants.USER_INVALID_CREDENTIALS);
        }

        if (authentication.isAuthenticated()) {
            Object principal = (UserDetailsImpl) authentication.getPrincipal();
            if (principal instanceof UserDetailsImpl) {
                userDetails = (UserDetailsImpl) principal;
            } else {
                throw new RuntimeException(ServiceConstants.USER_INVALID_PRINCIPLE);
            }
            if (!userDetails.isApproved()) {
                throw new RuntimeException(ServiceConstants.USER_NOT_APPROVED);
            }
            role = userDetails.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .findFirst() // Get the first (and only) role
                    .orElseThrow(() -> new RuntimeException(ServiceConstants.ROLE_NOT_FOUND_FOR_USER));
            token = jwtUtil.generateToken(userDetails.getUsername(), role);
            SecurityContextHolder.getContext().setAuthentication(authentication);

        }
        LoginResponse loginResponse = new LoginResponse(token, userDetails.getFirstName(), userDetails.getLastName(), userDetails.getEmail(), role, userDetails.isForcePasswordChange());
        return loginResponse;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User updateUser(UUID id, UserRequest request) {
        User user = null;
        String currentRole = getCurrentRole();
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        String targetRole = getTargetRoleById(id);
        if (RoleConstants.isSuperAdmin(currentRole)) {
            user = updateUserByAuthority(id, request);
        } else if (RoleConstants.isAdmin(currentRole)) {
            if (request.email().equals(currentUsername)) {
                user = updateUserByAuthority(id, request);
            } else if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            } else {
                user = updateUserByAuthority(id, request);
            }
        } else {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            } else if (request.email().equals(currentUsername)) {
                user = updateUserByAuthority(id, request);
            } else {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            }
        }
        return user;
    }

    public User updateUserByAuthority(UUID id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(ServiceConstants.USER_NOT_FOUND_WITH_ID + id));
        String currentRole = getCurrentRole();
        if(!user.getEmail().equalsIgnoreCase(request.email())) {
            throw new RuntimeException(ServiceConstants.USER_EMAIL_CANNOT_BE_UPDATED);
        }

        if (!(RoleConstants.isPrivilegedRole(currentRole)) &&
                !user.getStatus().equals(request.status())) {
            throw new AccessDeniedException(ServiceConstants.USER_NOT_AUTHORIZED_TO_APPROVE);
        }

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setRole(getTargetRoleByRoleId(request.roleId()));

        user.setPhoneNumber(request.phoneNumber());
        user.setCompany(request.company());
        user.setAddress(request.address());
        user.setCity(request.city());
        user.setStatus(request.status());
        user = userRepository.save(user);
        return user;
    }

    @Override
    public void deleteUser(UUID id) {
        String currentRole = getCurrentRole();
        String targetRole = getTargetRoleById(id);
        if (RoleConstants.isSuperAdmin(currentRole) && !RoleConstants.isSuperAdmin(targetRole)) {
            deleteUserByAuthority(id);
        } else if (RoleConstants.isAdmin(currentRole)) {
            if (RoleConstants.isPrivilegedRole(targetRole)) {
                throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
            }
            deleteUserByAuthority(id);
        } else {
            throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
        }
    }

    public void deleteUserByAuthority(UUID id){
        if (!userRepository.existsById(id)) {
            throw new RuntimeException(ServiceConstants.USER_NOT_FOUND_CANNOT_DELETE + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public List<User> getAllUsers(UserRequest request) {
        String currentRole = getCurrentRole();
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<User> allUsers = getAllUsersAuthority(request);
        allUsers.forEach(user -> user.setPassword("**"));
        if (allUsers.isEmpty()) {
            throw new RuntimeException(ServiceConstants.USER_NOT_FOUND);
        }
        Long groupIdCurrent = getCurrentUser().getGroupId();
        List<User> filteredUsers;
        if (RoleConstants.isSuperAdmin(currentRole)) {
            filteredUsers = allUsers;
        } else if (RoleConstants.isAdmin(currentRole)) {
            filteredUsers = allUsers.stream()
                    .filter(user -> {
                        String targetRole = getTargetRoleByRoleId(user.getRole().getId()).getName();
                        return user.getEmail().equalsIgnoreCase(currentUsername) ||
                                (!RoleConstants.isAdmin(targetRole) && !RoleConstants.isSuperAdmin(targetRole));
                    })
                    .collect(Collectors.toList());
            filteredUsers = filteredUsers.stream()
                    .filter(user -> groupIdCurrent.equals(user.getGroupId()))
                    .collect(Collectors.toList());
        } else {
            filteredUsers = allUsers.stream()
                    .filter(user -> user.getEmail().equalsIgnoreCase(currentUsername))
                    .collect(Collectors.toList());
        }

        return filteredUsers.stream().sorted(Comparator.comparing(User :: getFirstName, Comparator.nullsLast(String::compareToIgnoreCase))).
                collect(Collectors.toList());
    }

    public List<User> getAllUsersAuthority(UserRequest request) {
        boolean noFilter =
                (request.firstName() == null || request.firstName().isBlank()) &&
                        (request.lastName() == null || request.lastName().isBlank()) &&
                        (request.email() == null || request.email().isBlank());

        if (noFilter) {
            return userRepository.findAll();
        }

        return userRepository.searchUsers(
                request.firstName(),
                request.lastName(),
                request.email()
        );
    }

    public void changePassword(ChangePasswordRequest request) {
        User user = getCurrentUser();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BadCredentialsException(ServiceConstants.USER_INVALID_CURRENT_PASSWORD);
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw new IllegalArgumentException(ServiceConstants.USER_NEW_AND_OLD_PASSWORD_CANNOT_SAME);
        }
        if (!request.newPassword().equals(request.confirmNewPassword())) {
            throw new IllegalArgumentException(ServiceConstants.USER_NEW_AND_CONFIRM_PASSWORD_CANNOT_SAME);
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setForcePasswordChange(false);
        userRepository.save(user);
    }

    public User getCurrentUser() {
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

    public String getTargetRoleById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(ServiceConstants.USER_NOT_FOUND_WITH_ID + id));
        Role role = roleRepository.findById(user.getRole().getId())
                .orElseThrow(() -> new IllegalArgumentException(ServiceConstants.ROLE_INVALID));;
        String targetRole = role.getName();
        return targetRole;
    }

    public Role getTargetRoleByRoleId(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException(ServiceConstants.ROLE_INVALID));
        return role;
    }

    @Override
    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(ServiceConstants.USER_NOT_FOUND_WITH_ID + id));
    }

}
