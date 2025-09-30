package com.example.bankcards.controller;

import com.example.bankcards.config.SecurityConfig;
import com.example.bankcards.dto.card.CardResponse;
import com.example.bankcards.dto.card.CardResponseWithCardNumAndUserId;
import com.example.bankcards.dto.card.CardResponseWithUserId;
import com.example.bankcards.dto.card.CreateCardRequest;
import com.example.bankcards.dto.card.TransferRequest;
import com.example.bankcards.dto.card.TransferResponse;
import com.example.bankcards.security.JwtFilter;
import com.example.bankcards.service.CardService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = CardController.class,
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class),
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class)
        }
)
@AutoConfigureMockMvc(addFilters = false)
class CardControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CardService cardService;

    @Test
    void getAllUserCards_returnsOk() throws Exception {
        CardResponse item = Mockito.mock(CardResponse.class);
        Mockito.when(item.getId()).thenReturn(1L);

        var page = new PageImpl<>(List.of(item));
        Mockito.when(cardService.getAllUserCards(0, 30)).thenReturn(page);

        mockMvc.perform(get("/api/cards/my")
                        .param("page", "0")
                        .param("size", "30")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L));
    }

    @Test
    void getUserCard_returnsOk() throws Exception {
        CardResponse card = Mockito.mock(CardResponse.class);
        Mockito.when(card.getId()).thenReturn(1L);

        Mockito.when(cardService.getUserCard(1L)).thenReturn(card);

        mockMvc.perform(get("/api/cards/my/{cardId}", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void createCard_returnsOk() throws Exception {
        String reqJson = """
        {
          "cardNumber": "2202777788889999",
          "expiryMonth": 12,
          "expiryYear": 2026,
          "seniorAmount": 100,
          "minorAmount": 50,
          "userId": 1
        }
        """;

        CardResponse created = Mockito.mock(CardResponse.class);
        Mockito.when(created.getId()).thenReturn(1L);

        Mockito.when(cardService.createCard(any(CreateCardRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/cards/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void requestCardBlock_returnsOk() throws Exception {
        CardResponse resp = Mockito.mock(CardResponse.class);
        Mockito.when(resp.getId()).thenReturn(1L);

        Mockito.when(cardService.requestCardBlock(1L)).thenReturn(resp);

        mockMvc.perform(post("/api/cards/request-block/{cardId}", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void transferBetweenOwnCards_returnsOk() throws Exception {
        String reqJson = """
        {
          "fromCardId": 7,
          "toCardId": 8,
          "seniorAmount": 250,
          "minorAmount": 50
        }
        """;

        TransferResponse transferResp = new TransferResponse(
                1L,
                7L,
                8L,
                250,
                50,
                LocalDateTime.now()
        );

        Mockito.when(cardService.transferBetweenOwnCards(any(TransferRequest.class)))
                .thenReturn(transferResp);

        mockMvc.perform(post("/api/cards/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.fromCardId").value(7L))
                .andExpect(jsonPath("$.toCardId").value(8L))
                .andExpect(jsonPath("$.seniorAmount").value(250))
                .andExpect(jsonPath("$.minorAmount").value(50));
    }

    @Test
    void getAllCards_returnsOk() throws Exception {
        CardResponseWithUserId item = Mockito.mock(CardResponseWithUserId.class);
        Mockito.when(item.getId()).thenReturn(1L);
        Mockito.when(item.getUserId()).thenReturn(2L);

        var page = new PageImpl<>(List.of(item));
        Mockito.when(cardService.getAllCards(0, 30)).thenReturn(page);

        mockMvc.perform(get("/api/cards")
                        .param("page", "0")
                        .param("size", "30")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].userId").value(2L));
    }

    @Test
    void getAllCardsByUserId_returnsOk() throws Exception {
        CardResponseWithUserId item = Mockito.mock(CardResponseWithUserId.class);
        Mockito.when(item.getId()).thenReturn(1L);
        Mockito.when(item.getUserId()).thenReturn(2L);

        var page = new PageImpl<>(List.of(item));
        Mockito.when(cardService.getAllCardsByUserId(2L, 0, 30)).thenReturn(page);

        mockMvc.perform(get("/api/cards/{userId}", 2L)
                        .param("page", "0")
                        .param("size", "30")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].userId").value(2L));
    }

    @Test
    void getAllCardsWithBlockRequest_returnsOk() throws Exception {
        CardResponseWithUserId item = Mockito.mock(CardResponseWithUserId.class);
        Mockito.when(item.getId()).thenReturn(1L);
        Mockito.when(item.getUserId()).thenReturn(2L);

        var page = new PageImpl<>(List.of(item));
        Mockito.when(cardService.getAllCardsWithBlockRequest(0, 30)).thenReturn(page);

        mockMvc.perform(get("/api/cards/block-request")
                        .param("page", "0")
                        .param("size", "30")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].userId").value(2L));
    }

    @Test
    void activateCardById_returnsOk() throws Exception {
        CardResponseWithUserId resp = Mockito.mock(CardResponseWithUserId.class);
        Mockito.when(resp.getId()).thenReturn(1L);
        Mockito.when(resp.getUserId()).thenReturn(2L);

        Mockito.when(cardService.activateCardById(1L)).thenReturn(resp);

        mockMvc.perform(post("/api/cards/activate/{cardId}", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userId").value(2L));
    }

    @Test
    void blockCardById_returnsOk() throws Exception {
        CardResponseWithUserId resp = Mockito.mock(CardResponseWithUserId.class);
        Mockito.when(resp.getId()).thenReturn(1L);
        Mockito.when(resp.getUserId()).thenReturn(2L);

        Mockito.when(cardService.blockCardById(1L)).thenReturn(resp);

        mockMvc.perform(post("/api/cards/block/{cardId}", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userId").value(2L));
    }

    @Test
    void deleteCardById_returnsNoContent() throws Exception {
        Mockito.doNothing().when(cardService).deleteCardById(1L);

        mockMvc.perform(delete("/api/cards/delete/{cardId}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateCardDate_returnsOk() throws Exception {
        String body = "\"2028-12-12\"";

        CardResponseWithUserId resp = Mockito.mock(CardResponseWithUserId.class);
        Mockito.when(resp.getId()).thenReturn(1L);
        Mockito.when(resp.getUserId()).thenReturn(2L);

        Mockito.when(cardService.updateCardDate(1L, LocalDate.parse("2028-12-12")))
                .thenReturn(resp);

        mockMvc.perform(post("/api/cards/updateDate/{cardId}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userId").value(2L));
    }

    @Test
    void revealCardNumber_returnsOk() throws Exception {
        CardResponseWithCardNumAndUserId resp = Mockito.mock(CardResponseWithCardNumAndUserId.class);
        Mockito.when(resp.getId()).thenReturn(1L);
        Mockito.when(resp.getUserId()).thenReturn(2L);
        Mockito.when(resp.getCardNum()).thenReturn("1111222233334444");

        Mockito.when(cardService.revealCardNumber(1L)).thenReturn(resp);

        mockMvc.perform(get("/api/cards/reveal/{cardId}", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userId").value(2L))
                .andExpect(jsonPath("$.cardNum").value("1111222233334444"));
    }
}