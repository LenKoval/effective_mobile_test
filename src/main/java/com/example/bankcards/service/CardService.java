package com.example.bankcards.service;

import com.example.bankcards.dto.responses.CardResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Optional;

public interface CardService {

    CardResponseDto createCard(Long id, BigDecimal balance);

    Optional<CardResponseDto> getById(Long id, User currentUser);

    Page<CardResponseDto> getAllCards(User currentUser, CardStatus status, Pageable pageable);

    void deleteCard(Long id);

    Optional<CardResponseDto> changeCardStatus(Long id, CardStatus newStatus, User currentUser);

    Card findCardByNumber(String cardNumber);

    void updateCardBalance(User owner, Card card, BigDecimal newBalance);
}
