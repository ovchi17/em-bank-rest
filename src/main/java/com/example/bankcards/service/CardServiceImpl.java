package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardResponse;
import com.example.bankcards.dto.card.CardResponseWithCardNumAndUserId;
import com.example.bankcards.dto.card.CardResponseWithUserId;
import com.example.bankcards.dto.card.CreateCardRequest;
import com.example.bankcards.dto.card.TransferRequest;
import com.example.bankcards.dto.card.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.exceptions.ConflictException;
import com.example.bankcards.exception.exceptions.ForbiddenException;
import com.example.bankcards.exception.exceptions.NotFoundException;
import com.example.bankcards.exception.exceptions.ValidationException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardMask;
import com.example.bankcards.util.CardNumberEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final CardMask cardMask;
    private final UserRepository userRepository;
    private final CardNumberEncryptor cardNumberEncryptor;
    private final TransferRepository transferRepository;
    private final Clock clockUtc = Clock.systemUTC();


    @Autowired
    public CardServiceImpl(CardRepository cardRepository, CardMask cardMask, UserRepository userRepository, CardNumberEncryptor cardNumberEncryptor, TransferRepository transferRepository) {
        this.cardRepository = cardRepository;
        this.cardMask = cardMask;
        this.userRepository = userRepository;
        this.cardNumberEncryptor = cardNumberEncryptor;
        this.transferRepository = transferRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardResponse> getAllUserCards(int page, int size) {
        long userId = getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Card> pageCards = cardRepository.findAllByUserId(userId, pageable);
        return pageCards.map((card) -> createCardResponse(card));
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponse getUserCard(long cardId) {
        long userId = getCurrentUserId();
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found: " + cardId));
        if (card.getUser() == null || card.getUser().getId() != userId) {
            throw new ForbiddenException("Card does not belong to current user");
        }
        return createCardResponse(card);
    }

    @Override
    @Transactional
    public CardResponse createCard(CreateCardRequest request) {

        if (request == null) {
            throw new ValidationException("Request is empty");
        }

        long userId = request.getUserId();
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        String cardNumber = request.getCardNumber();
        if (cardNumber.isEmpty() || !cardNumber.chars().allMatch(Character::isDigit) || cardNumber.length() != 16) {
            throw new ConflictException("Invalid card number format");
        }

        int month = request.getExpiryMonth();
        int year = request.getExpiryYear();
        if (month < 1 || month > 12) {
            throw new ValidationException("Expiry month must be between 1 and 12");
        }
        int currentYear = LocalDate.now().getYear();
        if (year < currentYear) {
            throw new ValidationException("Expiry year must be current or in the future");
        }
        LocalDate expiry = LocalDate.of(year, month, 1)
                .withDayOfMonth(LocalDate.of(year, month, 1).lengthOfMonth());
        if (expiry.isBefore(LocalDate.now())) {
            throw new ValidationException("Card expiry date must be in the future");
        }

        if (request.getSeniorAmount() < 0 || request.getMinorAmount() < 0) {
            throw new ValidationException("Transfer amount must be positive");
        }

        if (request.getMinorAmount() > 99) {
            throw new ValidationException("Minor transfer amount must be less than 100");
        }

        if (cardRepository.existsByNumberEncrypted(cardNumberEncryptor.encrypt(cardNumber))){
            throw new ValidationException("Card number already exists");
        }

        long totalAmount = request.getSeniorAmount() * 100 + request.getMinorAmount();

        String last4 = cardNumber.substring(cardNumber.length() - 4);

        Card card = new Card();
        card.setUser(owner);
        card.setNumberEncrypted(cardNumberEncryptor.encrypt(cardNumber));
        card.setCardNumberLast4Digit(last4);
        card.setExpiryDate(expiry);
        card.setBalance(totalAmount);
        card.setStatus(CardStatus.ACTIVE);
        card.setCreatedAt(LocalDateTime.now(clockUtc));

        cardRepository.save(card);

        return createCardResponse(card);
    }

    @Override
    @Transactional
    public CardResponse requestCardBlock(long cardId) {
        long userId = getCurrentUserId();
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found: " + cardId));
        if (card.getUser() == null || card.getUser().getId() != userId) {
            throw new ForbiddenException("Card does not belong to current user");
        }
        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new ConflictException("Card already expired");
        }
        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new ConflictException("Card already blocked");
        }
        if (card.getStatus() == CardStatus.BLOCK_REQUEST) {
            throw new ConflictException("Card already has block request");
        }

        card.setStatus(CardStatus.BLOCK_REQUEST);
        return createCardResponse(card);
    }

    @Override
    @Transactional
    public TransferResponse transferBetweenOwnCards(TransferRequest request) {
        long userId = getCurrentUserId();
        if (request == null) {
            throw new ValidationException("Request is empty");
        }
        if (request.getFromCardId() == request.getToCardId()) {
            throw new ValidationException("Source and destination cards must be different");
        }
        if (request.getSeniorAmount() <= 0) {
            throw new ValidationException("Amount must be positive");
        }
        if (request.getMinorAmount() < 0) {
            throw new ValidationException("Amount must be positive");
        }

        Card from = cardRepository.findById(request.getFromCardId())
                .orElseThrow(() -> new NotFoundException("Card not found: " + request.getFromCardId()));
        Card to = cardRepository.findById(request.getToCardId())
                .orElseThrow(() -> new NotFoundException("Card not found: " + request.getToCardId()));

        if (from.getUser() == null || from.getUser().getId() != userId
                || to.getUser() == null || to.getUser().getId() != userId) {
            throw new ForbiddenException("Both cards must belong to current user");
        }

        if (from.getExpiryDate() != null && from.getExpiryDate().isBefore(LocalDate.now())) {
            from.setStatus(CardStatus.EXPIRED);
        }
        if (to.getExpiryDate() != null && to.getExpiryDate().isBefore(LocalDate.now())) {
            to.setStatus(CardStatus.EXPIRED);
        }

        if (from.getStatus() == CardStatus.EXPIRED) {
            throw new ConflictException("Expired card: " + request.getFromCardId());
        }
        if (to.getStatus() == CardStatus.EXPIRED) {
            throw new ConflictException("Expired card: " + request.getToCardId());
        }

        if (from.getStatus() != CardStatus.ACTIVE || to.getStatus() != CardStatus.ACTIVE) {
            throw new ConflictException("Both cards must be active");
        }

        if (request.getSeniorAmount() < 0 || request.getMinorAmount() < 0) {
            throw new ValidationException("Transfer amount must be positive");
        }

        if (request.getMinorAmount() > 99) {
            throw new ValidationException("Minor transfer amount must be less than 100");
        }

        long totalAmount = request.getSeniorAmount() * 100 + request.getMinorAmount();

        if (from.getBalance() < totalAmount) {
            throw new ConflictException("Insufficient funds");
        }

        from.setBalance(from.getBalance() - totalAmount);
        to.setBalance(to.getBalance() + totalAmount);

        Transfer transfer = new Transfer();
        transfer.setUser(from.getUser());
        transfer.setFromCard(from);
        transfer.setToCard(to);
        transfer.setAmount(totalAmount);
        transfer.setCreatedAt(LocalDateTime.now(clockUtc));

        transferRepository.save(transfer);

        return new TransferResponse(
                transfer.getId(),
                from.getId(),
                to.getId(),
                request.getSeniorAmount(),
                request.getMinorAmount(),
                transfer.getCreatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardResponseWithUserId> getAllCards(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Card> pageCards = cardRepository.findAll(pageable);
        return pageCards.map((card -> createCardResponseWithId(card)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardResponseWithUserId> getAllCardsByUserId(long userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with id " + userId));
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Card> pageCards = cardRepository.findAllByUserId(user.getId(), pageable);
        return pageCards.map((card -> createCardResponseWithId(card)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardResponseWithUserId> getAllCardsWithBlockRequest(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Card> pageCards = cardRepository.findAllByStatus(CardStatus.BLOCK_REQUEST, pageable);
        return pageCards.map((card -> createCardResponseWithId(card)));
    }

    @Override
    @Transactional
    public CardResponseWithUserId activateCardById(long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found: " + cardId));
        if (card.getExpiryDate() != null && card.getExpiryDate().isBefore(LocalDate.now())) {
            card.setStatus(CardStatus.EXPIRED);
        }
        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new ConflictException("Cannot activate expired card");
        }
        card.setStatus(CardStatus.ACTIVE);
        return createCardResponseWithId(card);
    }

    @Override
    @Transactional
    public CardResponseWithUserId blockCardById(long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found: " + cardId));
        card.setStatus(CardStatus.BLOCKED);
        return createCardResponseWithId(card);
    }

    @Override
    @Transactional
    public void deleteCardById(long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found: " + cardId));
        cardRepository.delete(card);
    }

    @Override
    @Transactional
    public CardResponseWithUserId updateCardDate(long cardId, LocalDate newExpiryDate) {
        if (newExpiryDate == null) {
            throw new ConflictException("Expiry date is required");
        }
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found: " + cardId));
        card.setExpiryDate(newExpiryDate);
        if (card.getExpiryDate() != null && card.getExpiryDate().isBefore(LocalDate.now())) {
            card.setStatus(CardStatus.EXPIRED);
        }else{
            if (card.getStatus() == CardStatus.EXPIRED) {
                card.setStatus(CardStatus.ACTIVE);
            }
        }
        return createCardResponseWithId(card);
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponseWithCardNumAndUserId revealCardNumber(long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found: " + cardId));
        String cardNumber = cardNumberEncryptor.decrypt(card.getNumberEncrypted());

        long ownerId = card.getUser().getId();
        return new CardResponseWithCardNumAndUserId(
                card.getId(),
                cardNumber,
                card.getExpiryDate(),
                card.getStatus(),
                Long.toString(card.getBalance()),
                ownerId
        );
    }

    private long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new ForbiddenException("Unauthorized");
        }
        Object details = authentication.getDetails();
        if (details instanceof Number) {
            Number num = (Number) details;
            return num.longValue();
        }
        throw new ForbiddenException("There is no user id in security context");
    }

    private CardResponse createCardResponse(Card card){
        CardResponse response = new CardResponse();
        response.setId(card.getId());
        response.setMaskedCardNumber(cardMask.createCardMask(card.getCardNumberLast4Digit()));
        response.setExpiryDate(card.getExpiryDate());
        response.setBalance(String.valueOf(card.getBalance()));
        response.setStatus(card.getStatus());
        return response;
    }

    private CardResponseWithUserId createCardResponseWithId(Card card){
        CardResponseWithUserId response = new CardResponseWithUserId();
        response.setId(card.getId());
        response.setMaskedCardNumber(cardMask.createCardMask(card.getCardNumberLast4Digit()));
        response.setExpiryDate(card.getExpiryDate());
        response.setStatus(card.getStatus());
        response.setBalance(String.valueOf(card.getBalance()));
        response.setUserId(card.getUser().getId());
        return response;
    }

}
