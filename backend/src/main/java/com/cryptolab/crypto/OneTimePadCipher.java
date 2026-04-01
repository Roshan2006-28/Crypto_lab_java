package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * ONE TIME PAD CIPHER
 * XOR each byte with key byte. Output as hex string.
 * Theoretically unbreakable when key is truly random and used once.
 * Formula: C = P XOR K | P = C XOR K
 */
@Component
public class OneTimePadCipher {

    public String encrypt(String plaintext, String key) {
        byte[] textBytes = plaintext.getBytes();
        byte[] keyBytes = key.getBytes();
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < textBytes.length; i++) {
            int xored = textBytes[i] ^ keyBytes[i % keyBytes.length];
            hex.append(String.format("%02x", xored & 0xFF));
        }
        return hex.toString();
    }

    public String decrypt(String hexCiphertext, String key) {
        byte[] keyBytes = key.getBytes();
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < hexCiphertext.length(); i += 2) {
            int b = Integer.parseInt(hexCiphertext.substring(i, i + 2), 16);
            int xored = b ^ (keyBytes[(i / 2) % keyBytes.length] & 0xFF);
            result.append((char) xored);
        }
        return result.toString();
    }
}
