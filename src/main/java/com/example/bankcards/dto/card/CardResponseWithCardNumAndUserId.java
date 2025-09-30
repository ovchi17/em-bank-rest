package com.example.bankcards.dto.card;

import com.example.bankcards.entity.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class CardResponseWithCardNumAndUserId {
    @Schema(description = "Id карты")
    private long id;
    @Schema(description = "Номер карты")
    private String cardNum;
    @Schema(description = "Дата окончания работы карты")
    private LocalDate expiryDate;
    @Schema(description = "Статус карты (ACTIVE, BLOCKED, EXPIRED, BLOCK_REQUEST)")
    private CardStatus status;
    @Schema(description = "Баланс карты в младшей валюте")
    private String balance;
    @Schema(description = "Id пользователя")
    private long userId;
}
