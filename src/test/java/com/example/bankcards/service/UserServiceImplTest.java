package com.example.bankcards.service;

import com.example.bankcards.dto.user.UserResponse;
import com.example.bankcards.dto.user.UserUpdateRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.exceptions.NotFoundException;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;

    @InjectMocks UserServiceImpl service;

    private static User user(long id, String name, String surname, String username, boolean active, String roleName) {
        Role role = new Role();
        role.setName(roleName);
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setSurname(surname);
        user.setUsername(username);
        user.setActive(active);
        user.setRole(role);
        return user;
    }


    @Test
    void getUserById_success() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user(1L, "John", "Bird", "john", true, "USER")));

        UserResponse response = service.getUserById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("John");
        assertThat(response.getSurname()).isEqualTo("Bird");
        assertThat(response.getUsername()).isEqualTo("john");
        assertThat(response.isActive()).isTrue();
        assertThat(response.getRole()).isEqualTo("USER");
    }

    @Test
    void getUserById_notFound_throws() {
        when(userRepository.findById(74L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserById(74L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User not found with id 74");
    }

    @Test
    void updateUser_updatesBasicFields_withoutRoleChange() {
        User existing = user(1L, "Gerald", "Somali", "user1", false, "USER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setName("John");
        request.setSurname("Bird");
        request.setActive(true);

        UserResponse response = service.updateUser(1L, request);

        assertThat(existing.getName()).isEqualTo("John");
        assertThat(existing.getSurname()).isEqualTo("Bird");
        assertThat(existing.isActive()).isTrue();
        assertThat(existing.getRole().getName()).isEqualTo("USER");
        assertThat(response.getName()).isEqualTo("John");
        assertThat(response.isActive()).isTrue();
    }

    @Test
    void updateUser_changesRole_success() {
        User existing = user(1L, "John", "Bird", "user1", true, "USER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        Role admin = new Role();
        admin.setName("ADMIN");
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(admin));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setActive(true);
        request.setRole("ADMIN");

        UserResponse response = service.updateUser(1L, request);

        assertThat(existing.getRole().getName()).isEqualTo("ADMIN");
        assertThat(response.getRole()).isEqualTo("ADMIN");
    }

    @Test
    void updateUser_roleNotFound_throws() {
        User existing = user(1L, "John", "Bird", "user3", true, "USER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(roleRepository.findByName("WORKER")).thenReturn(Optional.empty());

        UserUpdateRequest req = new UserUpdateRequest();
        req.setRole("WORKER");

        assertThatThrownBy(() -> service.updateUser(1L, req))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Role not found: WORKER");
    }

    @Test
    void blockUserById_setsActiveFalse() {
        User existing = user(1L, "Block", "Blockovich", "block", true, "USER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        UserResponse response = service.blockUserById(1L);

        assertThat(existing.isActive()).isFalse();
        assertThat(response.isActive()).isFalse();
    }

    @Test
    void activateUserById_setsActiveTrue() {
        User existing = user(1L, "Block", "Blockovich", "block", false, "USER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        UserResponse response = service.activateUserById(1L);

        assertThat(existing.isActive()).isTrue();
        assertThat(response.isActive()).isTrue();
    }

    @Test
    void blockUserById_notFound_throws() {
        when(userRepository.findById(74L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.blockUserById(74L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User not found with id 74");
    }

    @Test
    void deleteUserById_success_callsDelete() {
        User existing = user(1L, "Delete", "Deletovich", "delete", true, "USER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        service.deleteUserById(1L);

        verify(userRepository).delete(existing);
    }

}
