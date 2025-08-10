package com.example.bankcards.dto.responses;

import java.util.List;
import java.util.Map;

public class ValidationErrorResponseDto {

    private int code;

    private Map<String, List<String>> message;

    public ValidationErrorResponseDto(int code, Map<String, List<String>> message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public Map<String, List<String>> getMessage() {
        return message;
    }

    public void setMessage(Map<String, List<String>> message) {
        this.message = message;
    }
}
