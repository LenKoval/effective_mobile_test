package com.example.bankcards.controller;

import com.example.bankcards.dto.requests.TransferRequestDto;
import com.example.bankcards.dto.responses.TransactionResponseDto;
import com.example.bankcards.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/transfer")
public class TransferController implements OpenApiTransferController {

    private final TransactionService transactionService;

    @Autowired
    public TransferController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @Override
    public ResponseEntity<TransactionResponseDto> transfer(@RequestBody @Valid TransferRequestDto request) {
        TransactionResponseDto response = transactionService.transfer(
                request.getFromCardId(),
                request.getToCardId(),
                request.getAmount(),
                request.getDescription()
        );
        return ResponseEntity.ok(response);
    }
}
