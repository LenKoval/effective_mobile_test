package com.example.bankcards.util;

import jakarta.persistence.AttributeConverter;

public class CardNumberEncryptor implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String cardNumber) {
        if (cardNumber == null) return null;
        return EncryptionUtil.encrypt(cardNumber);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return EncryptionUtil.decrypt(dbData);
    }
}
