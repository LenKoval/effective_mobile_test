package com.example.bankcards.exception;

import com.example.bankcards.dto.responses.ErrorResponseDto;
import com.example.bankcards.dto.responses.ValidationErrorResponseDto;
import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.*;

@RestControllerAdvice
public class BankCardsExceptionHandlerAdvice {

    private static final Logger log = LoggerFactory.getLogger(BankCardsExceptionHandlerAdvice.class);

    @ExceptionHandler({NotFoundException.class, UsernameNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponseDto handleNotFound(RuntimeException e) {
        log.warn("NotFound: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.NOT_FOUND.value(), e.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleBadRequest(BadRequestException e) {
        log.warn("BadRequestException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponseDto handleBadCredentials(BadCredentialsException e) {
        log.warn("BadCredentialsException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.UNAUTHORIZED.value(), e.getMessage());
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponseDto handleUserAlreadyExists(UserAlreadyExistsException e) {
        log.warn("UserAlreadyExistsException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.CONFLICT.value(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponseDto handleGenericException(Exception e) {
        log.error("Unexpected error occurred", e);
        return new ErrorResponseDto(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal server error."
        );
    }

    @ExceptionHandler(CardAccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponseDto handleCardAccessDenied(CardAccessDeniedException e) {
        log.warn("CardAccessDeniedException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.FORBIDDEN.value(), e.getMessage());
    }

    @ExceptionHandler(InvalidCardStatusChangeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleInvalidCardStatusChange(InvalidCardStatusChangeException e) {
        log.warn("InvalidCardStatusChangeException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ExceptionHandler(SameCardTransferException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleSameCardTransfer(SameCardTransferException e) {
        log.warn("SameCardTransferException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ExceptionHandler(InvalidTransferAmountException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleInvalidTransferAmount(InvalidTransferAmountException e) {
        log.warn("InvalidTransferAmountException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ExceptionHandler(InsufficientFundsException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleInsufficientFunds(InsufficientFundsException e) {
        log.warn("InsufficientFundsException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ExceptionHandler(CardInactiveException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleCardInactive(CardInactiveException e) {
        log.warn("CardInactiveException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ExceptionHandler(SelfRoleChangeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleSelfRoleChange(SelfRoleChangeException e) {
        log.warn("SelfRoleChangeException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ExceptionHandler(RoleAlreadyAssignedException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleRoleAlreadyAssigned(RoleAlreadyAssignedException e) {
        log.warn("RoleAlreadyAssignedException: {}", e.getMessage());
        return new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponseDto handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.warn("Caught MethodArgumentNotValidException with message: {}", e.getMessage());
        return new ValidationErrorResponseDto(HttpStatus.BAD_REQUEST.value(), getMessage(e));
    }

    @Nonnull
    private Map<String, List<String>> getMessage(@Nonnull MethodArgumentNotValidException e) {
        return e.getBindingResult().getFieldErrors().stream()
                .collect(groupingBy(FieldError::getField,
                        mapping(FieldError::getDefaultMessage, toList())));
    }
}
