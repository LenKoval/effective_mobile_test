package com.example.bankcards.controller;

import com.example.bankcards.dto.requests.CreateCardRequestDto;
import com.example.bankcards.dto.requests.UpdateCardStatusRequestDto;
import com.example.bankcards.dto.responses.CardResponseDto;
import com.example.bankcards.entity.enums.CardStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

@Tag(name = "Операции с банковскими картами", description = "Контроллер для манипулирования банковскими картами")
public interface OpenApiCardController {

    @Operation(summary = "Создание новой карты",
            description = "Метод предназначен для создания новой банковской карты администратором по ID пользователя")
    ResponseEntity<CardResponseDto> create(CreateCardRequestDto request);

    @Operation(summary = "Получение списка банковских карт",
            description = "Метод предназанчен для получения списка всех карт администратором " +
            "и личных карт пользователем")
    ResponseEntity<Page<CardResponseDto>> getAll(CardStatus status, int page, int size);

    @Operation(summary = "Получение банковской карты по ID")
    ResponseEntity<?> getById(Long id);

    @Operation(summary = "Удаление банковской карты",
            description = "Метод предназачен для удаления банковской карты администратором")
    ResponseEntity<Void> delete(Long id);

    @Operation(summary = "Изменение статуса банковской карты",
            description = "Метод предназначен для изменения статуса банковской карты администратором и запроса" +
                    "на блокировку личной банковской карты пользователем")
    public ResponseEntity<?> updateCardStatus(Long id, UpdateCardStatusRequestDto request);
}
