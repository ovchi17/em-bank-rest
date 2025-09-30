package com.example.bankcards.dto.card;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UpdateCardExpiryRequest {
    @Schema(description = "Месяц окончания работы карты")
    private int expiryMonth;
    @Schema(description = "Год окончания работы карты")
    private int expiryYear;
}
