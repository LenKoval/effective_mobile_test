package com.example.bankcards.service;

import com.example.bankcards.dto.responses.CardResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.exception.CardAccessDeniedException;
import com.example.bankcards.exception.InvalidCardStatusChangeException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.CardServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardServiceImpl cardService;

    @Test
    @DisplayName("должен выбросить исключение, если пользователь не найден")
    void shouldThrowNotFoundExceptionWhenUserNotFoundOnCreateCard() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.createCard(1L, BigDecimal.TEN));

        verify(cardRepository, never()).save(any());
    }

    @Test
    @DisplayName("должен вернуть корректное дто, если создание карты прошло успешно")
    void shouldReturnCardResponseWhenCreateCardWithValidUser() {
        User user = new User();
        user.setId(1L);

        Card card = new Card();
        card.setId(10L);
        card.setOwner(user);
        card.setStatus(CardStatus.ACTIVE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cardRepository.save(any(Card.class))).thenReturn(card);

        CardResponseDto result = cardService.createCard(1L, BigDecimal.TEN);

        assertNotNull(result);
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    @DisplayName("должен выбросить исключение, если пользователь попытается получить карту без прав")
    void shouldThrowCardAccessDeniedExceptionWhenGetByIdWithoutAccess() {
        User owner = new User();
        owner.setId(2L);
        Card card = new Card();
        card.setOwner(owner);

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setRole(Role.ROLE_USER);

        when(cardRepository.findById(5L)).thenReturn(Optional.of(card));

        assertThrows(CardAccessDeniedException.class, () -> cardService.getById(5L, currentUser).get());
    }

    @Test
    @DisplayName("должен вернуть корректное дто, если пользователь читает свою карту")
    void shouldReturnCardResponseWhenGetByIdWithAccess() {
        User owner = new User();
        owner.setId(1L);
        Card card = new Card();
        card.setOwner(owner);
        card.setStatus(CardStatus.ACTIVE);

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setRole(Role.ROLE_USER);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        Optional<CardResponseDto> result = cardService.getById(1L, currentUser);

        assertTrue(result.isPresent());
    }

    @Test
    @DisplayName("должен изменить статус на EXPIRED, если срок действия карты истёк")
    void shouldSetStatusExpiredWhenCardExpiredOnChangeStatus() {
        User user = new User();
        user.setId(1L);

        Card card = new Card();
        card.setOwner(user);
        card.setExpiryDate(LocalDate.now().minusDays(1));

        when(cardRepository.findById(10L)).thenReturn(Optional.of(card));

        Optional<CardResponseDto> result = cardService.changeCardStatus(10L, CardStatus.ACTIVE, user);

        assertEquals(CardStatus.EXPIRED, card.getStatus());
        verify(cardRepository, times(1)).save(card);
    }

    @Test
    @DisplayName("должен выбросить исключение, если пользовтель пытается изменить статус карты без прав")
    void shouldThrowInvalidCardStatusChangeExceptionWhenNonAdminChangesToNonBlocked() {
        User owner = new User();
        owner.setId(1L);

        Card card = new Card();
        card.setOwner(owner);
        card.setExpiryDate(LocalDate.now().plusDays(1));

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setRole(Role.ROLE_USER);

        when(cardRepository.findById(10L)).thenReturn(Optional.of(card));

        assertThrows(InvalidCardStatusChangeException.class,
                () -> cardService.changeCardStatus(10L, CardStatus.ACTIVE, currentUser));
    }

    @Test
    @DisplayName("должен вернуть сущность, если номер карты существует")
    void shouldReturnCardWhenCardNumberExists() {
        Card card = new Card();
        card.setId(1L);

        when(cardRepository.findByNumber("123")).thenReturn(Optional.of(card));

        Card result = cardService.findCardByNumber("123");

        assertEquals(card, result);
    }

    @Test
    @DisplayName("должен выбросить исключение, если номер карты не существует")
    void shouldThrowNotFoundExceptionWhenCardNumberNotExists() {
        when(cardRepository.findByNumber("123")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.findCardByNumber("123"));
    }

    @Test
    @DisplayName("должен выбросить исключение, если карта пользовтелю не принадлежит")
    void shouldThrowCardAccessDeniedExceptionWhenUpdateBalanceWithoutAccess() {
        User owner = new User();
        owner.setId(1L);

        Card card = new Card();
        card.setOwner(owner);

        User otherUser = new User();
        otherUser.setId(2L);

        assertThrows(CardAccessDeniedException.class,
                () -> cardService.updateCardBalance(otherUser, card, BigDecimal.ONE));
    }

    @Test
    @DisplayName("должен изменить баланс, если карта принадлежит пользователю")
    void shouldUpdateBalanceWhenOwnerHasAccess() {
        User owner = new User();
        owner.setId(1L);

        Card card = new Card();
        card.setOwner(owner);

        cardService.updateCardBalance(owner, card, BigDecimal.TEN);

        assertEquals(BigDecimal.TEN, card.getBalance());
        verify(cardRepository, times(1)).save(card);
    }
}
