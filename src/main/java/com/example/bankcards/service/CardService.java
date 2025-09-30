package com.example.bankcards.service;

import com.example.bankcards.dto.card.*;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface CardService {
    Page<CardResponse> getAllUserCards(int page, int size);

    CardResponse getUserCard(long cardId);

    CardResponse createCard(CreateCardRequest request);

    CardResponse requestCardBlock(long cardId);

    TransferResponse transferBetweenOwnCards(TransferRequest request);

    Page<CardResponseWithUserId> getAllCards(int page, int size);

    Page<CardResponseWithUserId> getAllCardsByUserId(long userId, int page, int size);

    Page<CardResponseWithUserId> getAllCardsWithBlockRequest(int page, int size);

    CardResponseWithUserId activateCardById(long cardId);

    CardResponseWithUserId blockCardById(long cardId);

    void deleteCardById(long cardId);

    CardResponseWithUserId updateCardDate(long cardId, LocalDate newExpiryDate);

    CardResponseWithCardNumAndUserId revealCardNumber(long cardId);
}
