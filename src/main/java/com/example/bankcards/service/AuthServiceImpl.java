package com.example.bankcards.service;

import com.example.bankcards.dto.auth.AuthResponse;
import com.example.bankcards.dto.auth.LoginRequest;
import com.example.bankcards.dto.auth.RegisterRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.exceptions.ConflictException;
import com.example.bankcards.exception.exceptions.ForbiddenException;
import com.example.bankcards.exception.exceptions.NotFoundException;
import com.example.bankcards.exception.exceptions.ValidationException;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtTokenGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenGenerator jwtTokenGenerator;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthServiceImpl(UserRepository userRepository, RoleRepository roleRepository, JwtTokenGenerator jwtTokenGenerator, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtTokenGenerator = jwtTokenGenerator;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {

        if (registerRequest.getName() == null || registerRequest.getName().isBlank()) {
            throw new ValidationException("Name is required");
        }
        if (registerRequest.getSurname() == null || registerRequest.getSurname().isBlank()) {
            throw new ValidationException("Surname is required");
        }
        if (registerRequest.getUsername() == null || registerRequest.getUsername().isBlank()) {
            throw new ValidationException("Username is required");
        }
        if (registerRequest.getPassword() == null || registerRequest.getPassword().isBlank()) {
            throw new ValidationException("Password is required");
        }
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new ConflictException("Username is already taken");
        }

        Role userRole = roleRepository.findByName("USER").orElseThrow(() -> new IllegalStateException("Role USER must be in database"));

        User user = new User();
        user.setName(registerRequest.getName());
        user.setSurname(registerRequest.getSurname());
        user.setUsername(registerRequest.getUsername());
        user.setHashedPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(userRole);
        user.setActive(true);

        userRepository.save(user);

        String token = jwtTokenGenerator.generate(user.getUsername(), user.getRole().getName(), user.getId());
        return new AuthResponse(token, user.getId());

    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {

        if (loginRequest.getUsername() == null || loginRequest.getUsername().isBlank()) {
            throw new ValidationException("Username is required");
        }
        if (loginRequest.getPassword() == null || loginRequest.getPassword().isBlank()) {
            throw new ValidationException("Password is required");
        }

        User user = userRepository.findByUsername(loginRequest.getUsername()).orElseThrow(() -> new NotFoundException("Username not found"));

        if (!user.isActive()){
            throw new ForbiddenException("User is not active");
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getHashedPassword())) {
            throw new BadCredentialsException("Wrong password");
        }

        String token = jwtTokenGenerator.generate(user.getUsername(), user.getRole().getName(), user.getId());
        return new AuthResponse(token, user.getId());
    }

}
