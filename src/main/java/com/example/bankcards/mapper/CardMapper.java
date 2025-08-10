package com.example.bankcards.mapper;

import com.example.bankcards.dto.responses.CardResponseDto;
import com.example.bankcards.entity.Card;

import static com.example.bankcards.util.MaskCardUtil.maskCardNumber;

public class CardMapper {

    public static CardResponseDto toDto(Card card) {
        if (card == null) {
            return null;
        }

        CardResponseDto dto = new CardResponseDto();
        dto.setId(card.getId());
        dto.setMaskedCardNumber(maskCardNumber(card.getNumber()));
        dto.setExpirationDate(card.getExpiryDate());
        dto.setStatus(card.getStatus().name());
        dto.setBalance(card.getBalance());
        dto.setOwnerId(card.getOwner() != null ? card.getOwner().getId() : null);

        return dto;
    }
}
