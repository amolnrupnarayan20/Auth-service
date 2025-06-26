package com.security.api.serviceImpl;

import com.security.api.configuration.JWTUtil;
import com.security.api.dtos.request.LoginUserRequest;
import com.security.api.dtos.request.RegisterUserRequest;
import com.security.api.dtos.request.UserRequest;
import com.security.api.dtos.response.LoginResponse;
import com.security.api.entity.Role;
import com.security.api.entity.User;
import com.security.api.exception.DuplicateUserException;
import com.security.api.repository.UserRepository;
import com.security.api.security.UserDetailsImpl;
import com.security.api.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.net.Authenticator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

    @Override
    public User registerUser(RegisterUserRequest registerUserRequest) {
        //check whether user is already present or not
        if(userRepository !=null) {
            Optional<User> opt= userRepository.findByEmail(registerUserRequest.email());
             if(opt.isPresent()) {
                 throw new DuplicateUserException("User is already present with given mail id.");
             }
        }
        User user = new User();
        user.setFirstName(registerUserRequest.firstName());
        user.setLastName(registerUserRequest.lastName());
        user.setEmail(registerUserRequest.email());
        user.setPassword(passwordEncoder.encode(registerUserRequest.password()));
        user.setRoleId(registerUserRequest.roleId());

        user.setPhoneNumber(registerUserRequest.phoneNumber());
        user.setCompany(registerUserRequest.company());
        user.setAddress(registerUserRequest.address());
        user.setCity(registerUserRequest.city());
        return userRepository.save(user);
    }

    @Override
    public LoginResponse loginUser(LoginUserRequest loginUserRequest) {
        Authentication authentication  = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUserRequest.email(), loginUserRequest.password()));
        UserDetailsImpl userDetails=null;
        String token= null;
        String role= null;
        if (!authentication.isAuthenticated()) {
            throw new BadCredentialsException("Invalid username or password");
        }
        if(authentication.isAuthenticated()){
            Object principal=(UserDetailsImpl) authentication.getPrincipal();
            if (principal instanceof UserDetailsImpl) {
                userDetails = (UserDetailsImpl) principal;
            } else {
                throw new RuntimeException("Unexpected principal type");
            }
            role = userDetails.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .findFirst() // Get the first (and only) role
                    .orElseThrow(() -> new RuntimeException("Role not found for the user"));
           token = jwtUtil.generateToken(userDetails.getUsername(),role);
            SecurityContextHolder.getContext().setAuthentication(authentication);

        }
        LoginResponse loginResponse = new LoginResponse(token,userDetails.getFirstName(),userDetails.getLastName(),userDetails.getEmail(),role);
        return loginResponse;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));
    }

    @Override
    public User updateUser(UUID id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPassword(request.password());
        user.setRoleId(request.roleId());

        user.setPhoneNumber(request.phoneNumber());
        user.setCompany(request.company());
        user.setAddress(request.address());
        user.setCity(request.city());

        return userRepository.save(user);
    }

    @Override
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Cannot delete. User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public List<User> getAllUsers(UserRequest request) {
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



}
