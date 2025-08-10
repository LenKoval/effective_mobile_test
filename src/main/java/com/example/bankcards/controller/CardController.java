package com.example.bankcards.controller;

import com.example.bankcards.dto.requests.CreateCardRequestDto;
import com.example.bankcards.dto.requests.UpdateCardStatusRequestDto;
import com.example.bankcards.dto.responses.CardResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.CardService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cards")
public class CardController implements OpenApiCardController {

    private final CardService cardService;
    private final AuthService authService;

    @Autowired
    public CardController(CardService cardService, AuthService authService) {
        this.cardService = cardService;
        this.authService = authService;
    }

    @Override
    @PostMapping
    public ResponseEntity<CardResponseDto> create(@RequestBody @Valid CreateCardRequestDto request) {
        return ResponseEntity.ok(cardService.createCard(request.getUserId(), request.getBalance()));
    }

    @Override
    @GetMapping
    public ResponseEntity<Page<CardResponseDto>> getAll(
            @RequestParam(required = false) CardStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        User currentUser = authService.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(cardService.getAllCards(currentUser, status, pageable));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {

        User currentUser = authService.getCurrentUser();

        try {
            return cardService.getById(id, currentUser)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpServletResponse.SC_FORBIDDEN).body(ex.getMessage());
        }
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateCardStatus(@PathVariable Long id,
                                              @RequestBody @Valid UpdateCardStatusRequestDto request) {
        User user = authService.getCurrentUser();

        try {
            return cardService.changeCardStatus(id, request.getNewStatus(), user)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
