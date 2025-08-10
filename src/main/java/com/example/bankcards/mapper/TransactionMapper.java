package com.example.bankcards.mapper;

import com.example.bankcards.dto.responses.TransactionResponseDto;
import com.example.bankcards.entity.Card;

import java.math.BigDecimal;

import static com.example.bankcards.util.MaskCardUtil.maskCardNumber;

public class TransactionMapper {

    public static TransactionResponseDto toDto(Card fromCard, Card toCard, BigDecimal amount, String description) {
        return new TransactionResponseDto(
                "Transfer completed successfully",
                maskCardNumber(fromCard.getNumber()),
                maskCardNumber(toCard.getNumber()),
                amount,
                description
        );
    }
}
