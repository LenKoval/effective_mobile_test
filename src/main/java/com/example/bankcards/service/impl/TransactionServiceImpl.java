package com.example.bankcards.service.impl;

import com.example.bankcards.dto.responses.TransactionResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.exception.*;
import com.example.bankcards.mapper.TransactionMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final CardRepository cardRepository;
    private final AuthService authService;


    @Autowired
    public TransactionServiceImpl(CardRepository cardRepository, AuthService authService) {
        this.cardRepository = cardRepository;
        this.authService = authService;
    }

    @Transactional
    @Override
    public TransactionResponseDto transfer(Long fromCardId, Long toCardId, BigDecimal amount, String description) {
        User user = authService.getCurrentUser();

        if (fromCardId.equals(toCardId)) {
            throw new SameCardTransferException("Cannot transfer to the same card");
        }

        Card fromCard = getCardForCurrentUser(fromCardId, user);
        Card toCard = getCardForCurrentUser(toCardId, user);

        validateCard(fromCard);
        validateCard(toCard);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransferAmountException("Amount must be greater than zero");
        }

        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient balance");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        return TransactionMapper.toDto(fromCard, toCard, amount, description);
    }

    private Card getCardForCurrentUser(Long cardId, User user) {
        return cardRepository.findById(cardId)
                .filter(card -> card.getOwner().getId().equals(user.getId()))
                .orElseThrow(() -> new CardAccessDeniedException("Card not found or does not belong to current user"));
    }

    private void validateCard(Card card) {
        if (!card.getStatus().equals(CardStatus.ACTIVE)) {
            throw new CardInactiveException("Card is not active");
        }
    }
}
