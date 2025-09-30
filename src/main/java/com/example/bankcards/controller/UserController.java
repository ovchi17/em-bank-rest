package com.example.bankcards.controller;

import com.example.bankcards.dto.user.UserResponse;
import com.example.bankcards.dto.user.UserUpdateRequest;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Список всех пользователей (админ)")
    @GetMapping
    public ResponseEntity<Page<UserResponse>> getAllUsers(@Parameter(description = "Номер страницы") @RequestParam(defaultValue = "0") int page,
                                                          @Parameter(description = "Размер страницы") @RequestParam(defaultValue = "30") int size,
                                                          @Parameter(description = "Имя (частичное совпадение)") @RequestParam(required = false) String name,
                                                          @Parameter(description = "Фамилия (частичное совпадение)") @RequestParam(required = false) String surname,
                                                          @Parameter(description = "Активен ли пользователь") @RequestParam(required = false) Boolean active){
        Page<UserResponse> response = userService.getAllUsers(page, size, name, surname, active);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Получить пользователя по id (админ)")
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUser(@Parameter(description = "Id пользователя") @PathVariable long userId){
        UserResponse response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Обновить пользователя по id (админ)")
    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "Id пользователя") @PathVariable long userId,
            @RequestBody UserUpdateRequest request
    ) {
        UserResponse response = userService.updateUser(userId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Заблокировать пользователя по id (админ)")
    @PostMapping("/block/{userId}")
    public ResponseEntity<UserResponse> blockUserById(@Parameter(description = "Id пользователя") @PathVariable long userId){
        UserResponse response = userService.blockUserById(userId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Активировать пользователя по id (админ)")
    @PostMapping("/activate/{userId}")
    public ResponseEntity<UserResponse> activateUserById(@Parameter(description = "Id пользователя") @PathVariable long userId){
        UserResponse response = userService.activateUserById(userId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Удалить пользователя по id (админ)")
    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<Void> deleteUser (@Parameter(description = "Id пользователя") @PathVariable long userId){
        userService.deleteUserById(userId);
        return ResponseEntity.noContent().build();
    }
}
