package com.example.bankcards.dto.card;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class TransferResponse {
    @Schema(description = "Id трансфера")
    private long id;
    @Schema(description = "Id карты отправления")
    private long fromCardId;
    @Schema(description = "Id карты получения")
    private long toCardId;
    @Schema(description = "Сумма в старшей валюте")
    private long seniorAmount;
    @Schema(description = "Сумма в младшей валюте")
    private long minorAmount;
    @Schema(description = "Время создания трансфера")
    private LocalDateTime createdAt;
}
