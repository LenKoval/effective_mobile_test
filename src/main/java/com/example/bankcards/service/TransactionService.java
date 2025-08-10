package com.example.bankcards.service;

import com.example.bankcards.dto.responses.TransactionResponseDto;

import java.math.BigDecimal;

public interface TransactionService {

    TransactionResponseDto transfer(Long fromCardId, Long toCardId, BigDecimal amount, String description);
}
