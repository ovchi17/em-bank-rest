package com.example.bankcards.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
public class ApiErrorResponse {
    @Schema(description = "Код ошибки")
    private String code;
    @Schema(description = "Описание ошибки")
    private String message;
    @Schema(description = "Путь")
    private String path;
    @Schema(description = "Время")
    private Instant timestamp;
}
