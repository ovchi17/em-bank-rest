package com.example.bankcards.controller;

import com.example.bankcards.dto.card.*;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Cards", description = "Операции с картами")
@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    @Autowired
    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @Operation(summary = "Список карт пользователя")
    @GetMapping("/my")
    public ResponseEntity<Page<CardResponse>> getAllUserCards(
            @Parameter(description = "Номер страницы")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы")
            @RequestParam(defaultValue = "30") int size
    ){
        Page<CardResponse> result = cardService.getAllUserCards(page, size);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Получить карту пользователя по id. (Только свои карты)")
    @GetMapping("/my/{cardId}")
    public ResponseEntity<CardResponse> getUserCard(@Parameter(description = "Id карты") @PathVariable long cardId){
        CardResponse result = cardService.getUserCard(cardId);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Создание карты (админ)")
    @PostMapping("/create")
    public ResponseEntity<CardResponse> createCard(@RequestBody CreateCardRequest card){
        CardResponse result = cardService.createCard(card);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Запросить блокировку карты по id")
    @PostMapping("/request-block/{cardId}")
    public ResponseEntity<CardResponse> requestCardBlock(@Parameter(description = "Id карты") @PathVariable long cardId){
        CardResponse result = cardService.requestCardBlock(cardId);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Перевести деньги с карты на карту")
    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transferBetweenOwnCards(@RequestBody TransferRequest transferRequest){
        TransferResponse result = cardService.transferBetweenOwnCards(transferRequest);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Получить все карты (админ)")
    @GetMapping
    public ResponseEntity<Page<CardResponseWithUserId>> getAllCards(
            @Parameter(description = "Номер страницы")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы")
            @RequestParam(defaultValue = "30") int size
            ){
        Page<CardResponseWithUserId> result = cardService.getAllCards(page, size);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Получить все карты пользователя по id (админ)")
    @GetMapping("/{userId}")
    public ResponseEntity<Page<CardResponseWithUserId>> getAllCardsByUserId(
            @Parameter(description = "Номер страницы")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы")
            @RequestParam(defaultValue = "30") int size,
            @Parameter(description = "Id пользователя")
            @PathVariable long userId
            ){
        Page<CardResponseWithUserId> result = cardService.getAllCardsByUserId(userId, page, size);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Получить все карты с запросом на блокировку (админ)")
    @GetMapping("/block-request")
    public ResponseEntity<Page<CardResponseWithUserId>> getAllCardsWithBlockRequest(
            @Parameter(description = "Номер страницы")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы")
            @RequestParam(defaultValue = "30") int size
            ){
        Page<CardResponseWithUserId> result = cardService.getAllCardsWithBlockRequest(page, size);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Активировать карту по id (админ)")
    @PostMapping("/activate/{cardId}")
    public ResponseEntity<CardResponseWithUserId> activateCardById(@Parameter(description = "Id карты") @PathVariable long cardId){
        CardResponseWithUserId result = cardService.activateCardById(cardId);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Заблокировать карту по id (админ)")
    @PostMapping("/block/{cardId}")
    public ResponseEntity<CardResponseWithUserId> blockCardById(@Parameter(description = "Id карты") @PathVariable long cardId){
        CardResponseWithUserId result = cardService.blockCardById(cardId);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Удалить карту по id (админ)")
    @DeleteMapping("/delete/{cardId}")
    public ResponseEntity<Void> deleteCardById(@Parameter(description = "Id карты") @PathVariable long cardId){
        cardService.deleteCardById(cardId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Обновить дату окончания работы карты по id (админ)")
    @PostMapping("/updateDate/{cardId}")
    public ResponseEntity<CardResponseWithUserId> updateCardDate(@RequestBody LocalDate date, @Parameter(description = "Id карты") @PathVariable long cardId){
        CardResponseWithUserId result = cardService.updateCardDate(cardId, date);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Получить номер карты по id (админ)")
    @GetMapping("/reveal/{cardId}")
    public ResponseEntity<CardResponseWithCardNumAndUserId> revealCardNumber(@Parameter(description = "Id карты") @PathVariable long cardId){
        CardResponseWithCardNumAndUserId result = cardService.revealCardNumber(cardId);
        return ResponseEntity.ok(result);
    }
}
