package com.example.bankcards.service;

import com.example.bankcards.dto.auth.AuthResponse;
import com.example.bankcards.dto.auth.LoginRequest;
import com.example.bankcards.dto.auth.RegisterRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.exceptions.ConflictException;
import com.example.bankcards.exception.exceptions.NotFoundException;
import com.example.bankcards.exception.exceptions.ValidationException;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtTokenGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock JwtTokenGenerator jwtTokenGenerator;
    @Mock PasswordEncoder passwordEncoder;

    @InjectMocks AuthServiceImpl authService;


    @Test
    void register_success() {
        RegisterRequest request = new RegisterRequest("John", "Bird", "johnbird", "pass");
        Role role = new Role();
        role.setName("USER");

        when(userRepository.existsByUsername("johnbird")).thenReturn(false);
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("pass")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtTokenGenerator.generate("johnbird", "USER", 1L)).thenReturn("jwt");

        AuthResponse response = authService.register(request);

        assertThat(response.getToken()).isEqualTo("jwt");
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void register_usernameAlreadyTaken_throwsConflict() {
        RegisterRequest request = new RegisterRequest("John", "Bird", "johnbird", "pass");

        when(userRepository.existsByUsername("johnbird")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Username is already taken");

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_validation_blankFields_throwValidation() {
        RegisterRequest noName = new RegisterRequest("  ", "Bird", "johnbird", "pass");
        assertThatThrownBy(() -> authService.register(noName))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Name is required");

        RegisterRequest noSurname = new RegisterRequest("John", null, "johnbird", "pass");
        assertThatThrownBy(() -> authService.register(noSurname))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Surname is required");

        RegisterRequest noUsername = new RegisterRequest("John", "Bird", " ", "pass");
        assertThatThrownBy(() -> authService.register(noUsername))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Username is required");

        RegisterRequest noPassword = new RegisterRequest("John", "Bird", "johnbird", null);
        assertThatThrownBy(() -> authService.register(noPassword))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Password is required");
    }

    @Test
    void login_success() {
        LoginRequest request = new LoginRequest("johnbird", "password");

        Role role = new Role();
        role.setName("USER");
        User user = new User();
        user.setId(1L);
        user.setUsername("johnbird");
        user.setHashedPassword("hashed");
        user.setRole(role);
        user.setActive(true);

        when(userRepository.findByUsername("johnbird")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashed")).thenReturn(true);
        when(jwtTokenGenerator.generate("johnbird", "USER", 1L)).thenReturn("jwt");

        AuthResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt");
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void login_userNotFound_throwsNotFound() {
        when(userRepository.findByUsername("iLoveTests")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("iLoveTests", "password")))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Username not found");
    }

    @Test
    void login_wrongPassword_throwsBadCredentials() {
        Role role = new Role();
        role.setName("USER");
        User user = new User();
        user.setUsername("john");
        user.setHashedPassword("hashed");
        user.setActive(true);
        user.setRole(role);

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("noPassword", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("john", "noPassword")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("Wrong password");
    }

    @Test
    void login_validation_blankFields_throwValidation() {
        assertThatThrownBy(() -> authService.login(new LoginRequest(" ", "password")))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Username is required");

        assertThatThrownBy(() -> authService.login(new LoginRequest("john", "")))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Password is required");
    }
}
