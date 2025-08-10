package com.example.bankcards.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class EncryptionUtil {

    private static final String ENCRYPTION_ALGO = "AES/GCM/NoPadding";
    private static final String AES = "AES";
    private static final int TAG_LENGTH_BIT = 128;
    private static final int IV_LENGTH_BYTE = 12;

    private static final byte[] SECRET_KEY = "0123456789abcdef".getBytes();

    private static final SecureRandom secureRandom = new SecureRandom();

    public static String encrypt(String data) {
        try {
            byte[] iv = new byte[IV_LENGTH_BYTE];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGO);
            SecretKey key = new SecretKeySpec(SECRET_KEY, AES);
            GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);

            cipher.init(Cipher.ENCRYPT_MODE, key, spec);
            byte[] encrypted = cipher.doFinal(data.getBytes());

            byte[] encryptedWithIv = new byte[IV_LENGTH_BYTE + encrypted.length];
            System.arraycopy(iv, 0, encryptedWithIv, 0, IV_LENGTH_BYTE);
            System.arraycopy(encrypted, 0, encryptedWithIv, IV_LENGTH_BYTE, encrypted.length);

            return Base64.getEncoder().encodeToString(encryptedWithIv);
        } catch (Exception e) {
            throw new RuntimeException("Error while encrypting", e);
        }
    }

    public static String decrypt(String encryptedData) {
        try {
            byte[] encryptedWithIv = Base64.getDecoder().decode(encryptedData);

            byte[] iv = new byte[IV_LENGTH_BYTE];
            System.arraycopy(encryptedWithIv, 0, iv, 0, IV_LENGTH_BYTE);

            int encryptedSize = encryptedWithIv.length - IV_LENGTH_BYTE;
            byte[] encryptedBytes = new byte[encryptedSize];
            System.arraycopy(encryptedWithIv, IV_LENGTH_BYTE, encryptedBytes, 0, encryptedSize);

            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGO);
            SecretKey key = new SecretKeySpec(SECRET_KEY, AES);
            GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);

            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            byte[] decrypted = cipher.doFinal(encryptedBytes);

            return new String(decrypted);
        } catch (Exception e) {
            throw new RuntimeException("Error while decrypting", e);
        }
    }
}
