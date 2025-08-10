package com.example.bankcards.dto.requests;

import com.example.bankcards.entity.enums.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class UpdateCardStatusRequestDto {

    @Schema(description = "Новый статус карты", example = "BLOCKED")
    @NotNull(message = "New card status is required")
    private CardStatus newStatus;

    public UpdateCardStatusRequestDto() {
    }

    public CardStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(CardStatus newStatus) {
        this.newStatus = newStatus;
    }
}
