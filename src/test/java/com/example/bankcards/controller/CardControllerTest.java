package com.example.bankcards.controller;

import com.example.bankcards.controller.config.ControllersConfig;
import com.example.bankcards.dto.responses.CardResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.security.UserDetailsServiceImpl;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CardController.class)
@ContextConfiguration(classes = {ControllersConfig.class})
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CardService cardService;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsServiceImpl;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setRole(Role.ROLE_USER);

        Card card1 = new Card();
        card1.setNumber("1234 5678 9012 3456");
        card1.setOwner(currentUser);
        card1.setExpiryDate(LocalDate.of(2026, 12, 31));
        card1.setStatus(CardStatus.ACTIVE);
        card1.setBalance(BigDecimal.valueOf(1000));

        Card card2 = new Card();
        card2.setNumber("9876 5432 1098 7654");
        card2.setOwner(currentUser);
        card2.setExpiryDate(LocalDate.of(2025, 6, 30));
        card2.setStatus(CardStatus.ACTIVE);
        card2.setBalance(BigDecimal.valueOf(2000));

        currentUser.setCards(List.of(card1, card2));

        when(authService.getCurrentUser()).thenReturn(currentUser);
    }

    @Test
    @DisplayName("должен создать карту и вернуть дто")
    void shouldCreateCard() throws Exception {
        CardResponseDto cardDto = new CardResponseDto();
        cardDto.setId(1L);
        cardDto.setBalance(BigDecimal.valueOf(1000));
        cardDto.setStatus(String.valueOf(CardStatus.ACTIVE));

        when(cardService.createCard(eq(1L), eq(BigDecimal.valueOf(1000)))).thenReturn(cardDto);

        mockMvc.perform(post("/api/v1/cards")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "userId": 1,
                              "balance": 1000
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.balance").value(1000))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("должен вернуть страницу с картами")
    void shouldReturnPageOfCards() throws Exception {
        CardResponseDto cardDto = new CardResponseDto();
        cardDto.setId(1L);
        cardDto.setBalance(BigDecimal.valueOf(500));
        cardDto.setStatus(String.valueOf(CardStatus.ACTIVE));

        Pageable pageable = PageRequest.of(0, 10);
        Page<CardResponseDto> page = new PageImpl<>(List.of(cardDto), pageable, 1);

        when(cardService.getAllCards(any(User.class), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/cards")
                        .with(user("user").roles("USER"))
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].balance").value(500));
    }

    @Test
    @DisplayName("должен вернуть карту по ID, если доступ разрешён")
    void shouldReturnCardById() throws Exception {
        CardResponseDto cardDto = new CardResponseDto();
        cardDto.setId(1L);
        cardDto.setBalance(BigDecimal.valueOf(100));
        cardDto.setStatus(String.valueOf(CardStatus.ACTIVE));

        when(cardService.getById(eq(1L), any(User.class))).thenReturn(Optional.of(cardDto));

        mockMvc.perform(get("/api/v1/cards/1")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("должен вернуть 403, если доступ запрещён")
    void shouldReturnForbiddenWhenAccessDenied() throws Exception {
        when(cardService.getById(eq(1L), any(User.class))).thenThrow(new AccessDeniedException("Access denied"));

        mockMvc.perform(get("/api/v1/cards/1")
                .with(user("user").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied"));
    }

    @Test
    @DisplayName("должен удалить карту и вернуть 204")
    void shouldDeleteCard() throws Exception {
        doNothing().when(cardService).deleteCard(1L);

        mockMvc.perform(delete("/api/v1/cards/1")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("должен обновить статус карты")
    void shouldUpdateCardStatus() throws Exception {
        CardResponseDto cardDto = new CardResponseDto();
        cardDto.setId(1L);
        cardDto.setStatus(String.valueOf(CardStatus.BLOCKED));

        when(cardService.changeCardStatus(eq(1L), eq(CardStatus.BLOCKED), any(User.class)))
                .thenReturn(Optional.of(cardDto));

        mockMvc.perform(patch("/api/v1/cards/1/status")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "newStatus": "BLOCKED"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    @DisplayName("должен вернуть 400, если параметр изменения статуса некорректный")
    void shouldReturnBadRequestOnInvalidStatusChange() throws Exception {
        when(cardService.changeCardStatus(eq(1L), eq(CardStatus.ACTIVE), any(User.class)))
                .thenThrow(new IllegalStateException("Invalid status change"));

        mockMvc.perform(patch("/api/v1/cards/1/status")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "newStatus": "ACTIVE"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid status change"));
    }
}
