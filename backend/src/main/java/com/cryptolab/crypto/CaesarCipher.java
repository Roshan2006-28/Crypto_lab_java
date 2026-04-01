package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * CAESAR CIPHER
 * Substitution cipher that shifts each letter by a fixed number.
 * Formula: C = (P + K) mod 26 | P = (C - K + 26) mod 26
 */
@Component
public class CaesarCipher {

    public String encrypt(String plaintext, int shift) {
        shift = ((shift % 26) + 26) % 26;
        StringBuilder result = new StringBuilder();
        for (char c : plaintext.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                result.append((char) ((c - base + shift) % 26 + base));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    public String decrypt(String ciphertext, int shift) {
        return encrypt(ciphertext, 26 - ((shift % 26 + 26) % 26));
    }

    public String encrypt(String plaintext, String key) {
        try { return encrypt(plaintext, Integer.parseInt(key.trim())); }
        catch (NumberFormatException e) { return encrypt(plaintext, 3); }
    }

    public String decrypt(String ciphertext, String key) {
        try { return decrypt(ciphertext, Integer.parseInt(key.trim())); }
        catch (NumberFormatException e) { return decrypt(ciphertext, 3); }
    }
}
