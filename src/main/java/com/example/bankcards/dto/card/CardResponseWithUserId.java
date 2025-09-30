package com.example.bankcards.dto.card;

import com.example.bankcards.entity.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CardResponseWithUserId {
    @Schema(description = "Id карты")
    private long id;
    @Schema(description = "Замаскированный номер карты")
    private String maskedCardNumber;
    @Schema(description = "Дата окончания работы карты")
    private LocalDate expiryDate;
    @Schema(description = "Статус карты (ACTIVE, BLOCKED, EXPIRED, BLOCK_REQUEST)")
    private CardStatus status;
    @Schema(description = "Баланс карты в младшей валюте")
    private String balance;
    @Schema(description = "Id пользователя")
    private long userId;
}
