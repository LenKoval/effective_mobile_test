package com.example.bankcards.service;

import com.example.bankcards.dto.responses.TransactionResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.exception.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private User user;
    private Card fromCard;
    private Card toCard;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        fromCard = new Card();
        fromCard.setId(10L);
        fromCard.setOwner(user);
        fromCard.setBalance(new BigDecimal("1000"));
        fromCard.setStatus(CardStatus.ACTIVE);

        toCard = new Card();
        toCard.setId(20L);
        toCard.setOwner(user);
        toCard.setBalance(new BigDecimal("500"));
        toCard.setStatus(CardStatus.ACTIVE);
    }

    @Test
    @DisplayName("должен успешно выполнить перевод, если все условия выполнены")
    void shouldReturnTransactionResponseWhenTransferSuccessful() {
        when(authService.getCurrentUser()).thenReturn(user);
        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.of(toCard));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDto result = transactionService.transfer(10L, 20L, new BigDecimal("200"), "test transfer");

        assertEquals(new BigDecimal("800"), fromCard.getBalance());
        assertEquals(new BigDecimal("700"), toCard.getBalance());
        assertNotNull(result);
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    @DisplayName("должен выбросить исключение при попытке перевода на ту же карту")
    void shouldThrowSameCardTransferExceptionWhenFromAndToCardsAreSame() {
        when(authService.getCurrentUser()).thenReturn(user);

        assertThrows(SameCardTransferException.class,
                () -> transactionService.transfer(10L, 10L, new BigDecimal("100"), "transfer to same card"));
    }

    @Test
    @DisplayName("должен выбросить исключение, если карта не принадлежит текущему пользователю")
    void shouldThrowCardAccessDeniedExceptionWhenCardNotOwnedByUser() {
        when(authService.getCurrentUser()).thenReturn(user);
        when(cardRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(CardAccessDeniedException.class,
                () -> transactionService.transfer(10L, 20L, new BigDecimal("100"), "invalid ownership"));
    }

    @Test
    @DisplayName("должен выбросить исключение, если карта отправителя не активна")
    void shouldThrowCardInactiveExceptionWhenFromCardInactive() {
        when(authService.getCurrentUser()).thenReturn(user);

        fromCard.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.of(toCard));

        assertThrows(CardInactiveException.class,
                () -> transactionService.transfer(10L, 20L, new BigDecimal("100"), "from card inactive"));
    }

    @Test
    @DisplayName("должен выбросить исключение, если сумма перевода меньше или равна нулю")
    void shouldThrowInvalidTransferAmountExceptionWhenAmountInvalid() {
        when(authService.getCurrentUser()).thenReturn(user);
        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.of(toCard));

        assertThrows(InvalidTransferAmountException.class,
                () -> transactionService.transfer(10L, 20L, BigDecimal.ZERO, "zero amount"));

        assertThrows(InvalidTransferAmountException.class,
                () -> transactionService.transfer(10L, 20L, new BigDecimal("-10"), "negative amount"));
    }

    @Test
    @DisplayName("должен выбросить исключение, если баланс карты отправителя недостаточен")
    void shouldThrowInsufficientFundsExceptionWhenBalanceNotEnough() {
        when(authService.getCurrentUser()).thenReturn(user);
        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.of(toCard));

        BigDecimal transferAmount = new BigDecimal("2000");

        assertThrows(InsufficientFundsException.class,
                () -> transactionService.transfer(10L, 20L, transferAmount, "too large amount"));
    }
}
