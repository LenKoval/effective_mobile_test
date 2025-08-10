package com.example.bankcards.util;

import java.util.Random;

public class GenerateCardNumberUtil {

    private static final Random random = new Random(System.currentTimeMillis());
    private static final String BIN = "400000";

    public static String generate() {
        int length = 16;
        int randomNumberLength = length - (BIN.length() + 1);

        StringBuilder builder = new StringBuilder(BIN);
        for (int i = 0; i < randomNumberLength; i++) {
            builder.append(random.nextInt(10));
        }

        int checkDigit = getCheckDigit(builder.toString());
        builder.append(checkDigit);

        return builder.toString();
    }

    private static int getCheckDigit(String number) {
        int sum = 0;
        for (int i = 0; i < number.length(); i++) {
            int digit = Integer.parseInt(number.substring(i, i + 1));

            if ((i % 2) == 0) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit / 10) + (digit % 10);
                }
            }
            sum += digit;
        }
        int mod = sum % 10;
        return (mod == 0) ? 0 : 10 - mod;
    }
}
