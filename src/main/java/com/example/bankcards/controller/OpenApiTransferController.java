package com.example.bankcards.controller;

import com.example.bankcards.dto.requests.TransferRequestDto;
import com.example.bankcards.dto.responses.TransactionResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Операции с переводами", description = "Контроллер для манипулирования переводами денежных средств")
public interface OpenApiTransferController {

    @Operation(summary = "Перевод средств между своими картами",
            description = "Метод предназанчен для перевода денежных средств между своими картами пользователем")
    ResponseEntity<TransactionResponseDto> transfer(TransferRequestDto request);
}
