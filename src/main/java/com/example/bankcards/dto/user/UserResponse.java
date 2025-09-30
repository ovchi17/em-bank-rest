package com.example.bankcards.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    @Schema(description = "Id пользователя")
    private long id;
    @Schema(description = "Имя пользователя")
    private String name;
    @Schema(description = "Фамилия пользователя")
    private String surname;
    @Schema(description = "Логин пользователя")
    private String username;
    @Schema(description = "Статус пользователя")
    private boolean active;
    @Schema(description = "Роль пользователя (USER, ADMIN)")
    private String role;
}
