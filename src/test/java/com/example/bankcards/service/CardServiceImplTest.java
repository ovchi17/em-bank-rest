package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardResponse;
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
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock CardRepository cardRepository;
    @Mock CardMask cardMask;
    @Mock UserRepository userRepository;
    @Mock CardNumberEncryptor encryptor;
    @Mock TransferRepository transferRepository;

    @InjectMocks CardServiceImpl service;

    private Authentication auth;
    private SecurityContext securityContext;

    @BeforeEach
    void setUpSecurity() {
        auth = mock(Authentication.class);
        when(auth.getDetails()).thenReturn(100L);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    private static User user(long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    private static Card card(long id, long ownerId, String last4, long balance, CardStatus status, LocalDate expiry) {
        Card card = new Card();
        card.setId(id);
        card.setUser(user(ownerId));
        card.setCardNumberLast4Digit(last4);
        card.setBalance(balance);
        card.setStatus(status);
        card.setExpiryDate(expiry);
        card.setCreatedAt(LocalDateTime.now());
        card.setNumberEncrypted(("enc-" + id).getBytes());
        return card;
    }


    @Test
    void getAllUserCards_returnsPagedMasked() {
        Card card = card(1L, 100L, "1234", 5000L, CardStatus.ACTIVE, LocalDate.now().plusYears(1));
        Page<Card> pageCards = new PageImpl<Card>(List.of(card), PageRequest.of(0, 30, Sort.by("id").descending()), 1);

        when(cardRepository.findAllByUserId(eq(100L), any(Pageable.class))).thenReturn(pageCards);
        when(cardMask.createCardMask("1234")).thenReturn("**** **** **** 1234");

        Page<CardResponse> page = service.getAllUserCards(0, 30);

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getId()).isEqualTo(1L);
        assertThat(page.getContent().get(0).getMaskedCardNumber()).isEqualTo("**** **** **** 1234");
    }

    @Test
    void getUserCard_success_whenOwnCard() {
        Card card = card(5L, 100L, "5678", 1000L, CardStatus.ACTIVE, LocalDate.now().plusMonths(6));
        when(cardRepository.findById(5L)).thenReturn(Optional.of(card));
        when(cardMask.createCardMask("5678")).thenReturn("MASK-5678");

        CardResponse response = service.getUserCard(5L);

        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getMaskedCardNumber()).isEqualTo("MASK-5678");
    }

    @Test
    void getUserCard_notFound_throws() {
        when(cardRepository.findById(74L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getUserCard(74L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Card not found: 74");
    }

    @Test
    void getUserCard_foreignCard_forbidden() {
        Card card = card(1L, 2L, "9999", 0, CardStatus.ACTIVE, LocalDate.now().plusYears(1));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> service.getUserCard(1L))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("does not belong");
    }

    @Test
    void requestCardBlock_success() {
        Card c = card(1L, 100L, "1111", 0, CardStatus.ACTIVE, LocalDate.now().plusYears(1));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(c));

        CardResponse response = service.requestCardBlock(1L);

        assertThat(c.getStatus()).isEqualTo(CardStatus.BLOCK_REQUEST);
        assertThat(response.getStatus()).isEqualTo(CardStatus.BLOCK_REQUEST);
    }

    @Test
    void requestCardBlock_foreign_forbidden() {
        Card card = card(2L, 200L, "2222", 0, CardStatus.ACTIVE, LocalDate.now().plusYears(1));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> service.requestCardBlock(2L))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void requestCardBlock_alreadyBlocked_conflict() {
        Card card = card(3L, 100L, "3333", 0, CardStatus.BLOCKED, LocalDate.now().plusYears(1));
        when(cardRepository.findById(3L)).thenReturn(Optional.of(card));
        assertThatThrownBy(() -> service.requestCardBlock(3L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already blocked");
    }

    @Test
    void transferBetweenOwnCards_success() {
        TransferRequest req = new TransferRequest(10L, 11L, 12L, 34L);

        Card from = card(10L, 100L, "1010", 10000L, CardStatus.ACTIVE, LocalDate.now().plusYears(1));
        Card to = card(11L, 100L, "1111",  1000L, CardStatus.ACTIVE, LocalDate.now().plusYears(1));

        when(cardRepository.findById(10L)).thenReturn(Optional.of(from));
        when(cardRepository.findById(11L)).thenReturn(Optional.of(to));
        when(transferRepository.save(any(Transfer.class))).thenAnswer(inv -> {
            Transfer t = inv.getArgument(0);
            t.setId(999L);
            return t;
        });

        TransferResponse response = service.transferBetweenOwnCards(req);

        long amount = 12L * 100 + 34L;
        assertThat(from.getBalance()).isEqualTo(10000L - amount);
        assertThat(to.getBalance()).isEqualTo(1000L + amount);
        assertThat(response.getId()).isEqualTo(999L);
        assertThat(response.getFromCardId()).isEqualTo(10L);
        assertThat(response.getToCardId()).isEqualTo(11L);
        assertThat(response.getSeniorAmount()).isEqualTo(12L);
        assertThat(response.getMinorAmount()).isEqualTo(34L);
    }

    @Test
    void transferBetweenOwnCards_sameCard_validation() {
        TransferRequest request = new TransferRequest(10L, 10L, 1L, 0L);
        assertThatThrownBy(() -> service.transferBetweenOwnCards(request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("must be different");
    }

    @Test
    void transferBetweenOwnCards_negativeAmount_validation() {
        TransferRequest request = new TransferRequest(10L, 11L, 0L, -1L);
        assertThatThrownBy(() -> service.transferBetweenOwnCards(request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("must be positive");
    }

    @Test
    void transferBetweenOwnCards_notOwnCards_forbidden() {
        TransferRequest request = new TransferRequest(10L, 11L, 1L, 0L);
        Card from = card(10L, 100L, "1010", 1000L, CardStatus.ACTIVE, LocalDate.now().plusYears(1));
        Card to = card(11L, 200L, "1111", 1000L, CardStatus.ACTIVE, LocalDate.now().plusYears(1));

        when(cardRepository.findById(10L)).thenReturn(Optional.of(from));
        when(cardRepository.findById(11L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> service.transferBetweenOwnCards(request))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("Both cards must belong");
    }

    @Test
    void transferBetweenOwnCards_insufficientFunds_conflict() {
        TransferRequest request = new TransferRequest(10L, 11L, 50L, 0L);
        Card from = card(10L, 100L, "1010", 1000L, CardStatus.ACTIVE, LocalDate.now().plusYears(1));
        Card to = card(11L, 100L, "1111", 1000L, CardStatus.ACTIVE, LocalDate.now().plusYears(1));

        when(cardRepository.findById(10L)).thenReturn(Optional.of(from));
        when(cardRepository.findById(11L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> service.transferBetweenOwnCards(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Insufficient funds");
    }
}