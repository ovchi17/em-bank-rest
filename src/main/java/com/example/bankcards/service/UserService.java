package com.example.bankcards.service;

import com.example.bankcards.dto.user.UserResponse;
import com.example.bankcards.dto.user.UserUpdateRequest;
import org.springframework.data.domain.Page;

public interface UserService {

    Page<UserResponse> getAllUsers(int page, int size, String name, String surname, Boolean active);
    UserResponse getUserById(Long id);
    UserResponse updateUser(long userId, UserUpdateRequest request);
    UserResponse blockUserById(long userId);
    UserResponse activateUserById(long userId);
    void deleteUserById(long id);

}
