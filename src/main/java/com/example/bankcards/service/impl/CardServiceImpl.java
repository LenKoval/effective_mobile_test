package com.example.bankcards.service.impl;

import com.example.bankcards.dto.responses.CardResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.exception.CardAccessDeniedException;
import com.example.bankcards.exception.InvalidCardStatusChangeException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.GenerateCardNumberUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;


    @Autowired
    public CardServiceImpl(CardRepository cardRepository, UserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public CardResponseDto createCard(Long id, BigDecimal balance) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id " + id));

        Card card = new Card();
        card.setOwner(user);
        card.setNumber(GenerateCardNumberUtil.generate());
        card.setExpiryDate(LocalDate.now().plusYears(2));
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(balance);

        Card saveCard = cardRepository.save(card);
        return CardMapper.toDto(saveCard);
    }

    @Override
    public Optional<CardResponseDto> getById(Long id, User currentUser) {
        return cardRepository.findById(id)
                .map(card -> {
                    checkCardAccess(card, currentUser);
                    return CardMapper.toDto(card);
                });
    }

    @Override
    public Page<CardResponseDto> getAllCards(User currentUser, CardStatus status, Pageable pageable) {
        Page<Card> cards;

        if (currentUser.getRole() == Role.ROLE_ADMIN) {
            cards = (status != null)
                    ? cardRepository.findAllByStatus(status, pageable)
                    : cardRepository.findAll(pageable);
        } else {
            cards = (status != null)
                    ? cardRepository.findAllByOwnerIdAndStatus(currentUser.getId(), status, pageable)
                    : cardRepository.findAllByOwnerId(currentUser.getId(), pageable);
        }

        return cards.map(CardMapper::toDto);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public void deleteCard(Long id) {
        cardRepository.deleteById(id);
    }

    @Transactional
    @Override
    public Optional<CardResponseDto> changeCardStatus(Long id, CardStatus newStatus, User currentUser) {
        Card card = getCardOrThrow(id);

        if (card.getExpiryDate().isBefore(LocalDate.now())) {
            card.setStatus(CardStatus.EXPIRED);
            cardRepository.save(card);
            return Optional.of(CardMapper.toDto(card));
        }

        checkCardAccess(card, currentUser);

        if (!currentUser.getRole().equals(Role.ROLE_ADMIN) && newStatus != CardStatus.BLOCKED) {
            throw new InvalidCardStatusChangeException("You are only allowed to block your own cards.");
        }

        card.setStatus(newStatus);
        cardRepository.save(card);
        return Optional.of(CardMapper.toDto(card));
    }

    @Override
    public Card findCardByNumber(String cardNumber) {
        return cardRepository.findByNumber(cardNumber)
                .orElseThrow(() -> new NotFoundException("Card not found with number: " + cardNumber));
    }

    @Transactional
    @Override
    public void updateCardBalance(User owner, Card card, BigDecimal newBalance) {
        if (!card.getOwner().getId().equals(owner.getId())) {
            throw new CardAccessDeniedException("Card does not belong to the user");
        }

        card.setBalance(newBalance);
        cardRepository.save(card);
    }

    private void checkCardAccess(Card card, User currentUser) {
        if (!currentUser.getRole().equals(Role.ROLE_ADMIN) && !card.getOwner().getId().equals(currentUser.getId())) {
            throw new CardAccessDeniedException("You are not allowed to access this card.");
        }
    }

    private Card getCardOrThrow(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Card not found with id " + id));
    }
}
