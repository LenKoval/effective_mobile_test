package com.example.bankcards.controller;

import com.example.bankcards.controller.config.ControllersConfig;
import com.example.bankcards.dto.responses.TransactionResponseDto;
import com.example.bankcards.exception.SameCardTransferException;
import com.example.bankcards.security.UserDetailsServiceImpl;
import com.example.bankcards.service.TransactionService;
import com.example.bankcards.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransferController.class)
@ContextConfiguration(classes = {ControllersConfig.class})
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsServiceImpl;

    @MockBean
    private TransactionService transactionService;

    @Test
    @DisplayName("должен выполнить перевод и вернуть результат")
    void shouldTransferMoney() throws Exception {
        TransactionResponseDto responseDto = new TransactionResponseDto();
        responseDto.setMessage("Transfer completed successfully");
        responseDto.setFromCardNumber("**** **** **** 1111");
        responseDto.setToCardNumber("**** **** **** 2222");
        responseDto.setAmount(BigDecimal.valueOf(5000));
        responseDto.setDescription("Transfer to savings card");

        when(transactionService.transfer(
                eq(1L), eq(2L), eq(BigDecimal.valueOf(5000)), eq("Transfer to savings card")))
                .thenReturn(responseDto);

        String jsonRequest = """
            {
              "fromCardId": 1,
              "toCardId": 2,
              "amount": 5000,
              "description": "Transfer to savings card"
            }
            """;

        mockMvc.perform(post("/api/v1/transfer")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transfer completed successfully"))
                .andExpect(jsonPath("$.fromCardNumber").value("**** **** **** 1111"))
                .andExpect(jsonPath("$.toCardNumber").value("**** **** **** 2222"))
                .andExpect(jsonPath("$.amount").value(5000))
                .andExpect(jsonPath("$.description").value("Transfer to savings card"));
    }

    @Test
    @DisplayName("должен вернуть 400 при пустом теле запроса")
    void shouldReturn400WhenRequestBodyIsEmpty() throws Exception {
        mockMvc.perform(post("/api/v1/transfer")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("должен вернуть 400 при отрицательной сумме перевода")
    void shouldReturn400WhenAmountIsNegative() throws Exception {
        String jsonRequest = """
            {
              "fromCardId": 1,
              "toCardId": 2,
              "amount": -100,
              "description": "Invalid transfer"
            }
            """;

        mockMvc.perform(post("/api/v1/transfer")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message.amount").isArray())
                .andExpect(jsonPath("$.message.amount[0]").value("Transfer amount must be greater than 0"));
    }

    @Test
    @DisplayName("должен вернуть 400 при попытке перевода на ту же карту")
    void shouldReturn400WhenSameCardTransferExceptionThrown() throws Exception {
        String jsonRequest = """
            {
              "fromCardId": 1,
              "toCardId": 1,
              "amount": 1000,
              "description": "Test same card"
            }
            """;

        when(transactionService.transfer(anyLong(), anyLong(), any(), anyString()))
                .thenThrow(new SameCardTransferException("Cannot transfer to the same card"));

        mockMvc.perform(post("/api/v1/transfer")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Cannot transfer to the same card")));
    }
}
