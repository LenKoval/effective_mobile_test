package com.example.bankcards.util;

public class MaskCardUtil {

    public static String maskCardNumber(String number) {
        if (number == null) {
            return "****";
        }

        String digitsOnly = number.replaceAll("[^0-9]", "");

        if (digitsOnly.length() < 4) {
            return "****";
        }

        String last4 = digitsOnly.substring(digitsOnly.length() - 4);

        return "**** **** **** " + last4;
    }
}
