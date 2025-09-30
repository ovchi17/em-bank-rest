package com.example.bankcards.dto.card;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CreateCardRequest {
    @Schema(description = "Номер карты", example = "2202777788889999")
    private String cardNumber;
    @Schema(description = "Месяц окончания работы карты")
    private int expiryMonth;
    @Schema(description = "Год окончания работы карты")
    private int expiryYear;
    @Schema(description = "Сумма в старшей валюте")
    private long seniorAmount;
    @Schema(description = "Сумма в младшей валюте")
    private long minorAmount;
    @Schema(description = "Id пользователя")
    private long userId;
}
