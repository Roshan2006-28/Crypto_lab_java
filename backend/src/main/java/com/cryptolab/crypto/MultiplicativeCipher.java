package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * MULTIPLICATIVE CIPHER
 * Each letter position multiplied by key mod 26.
 * Key must be coprime to 26: valid keys = {1,3,5,7,9,11,15,17,19,21,23,25}
 * Formula: C = (P * K) mod 26 | P = (C * K_inv) mod 26
 */
@Component
public class MultiplicativeCipher {

    private int modularInverse(int a, int m) {
        a = ((a % m) + m) % m;
        for (int x = 1; x < m; x++) {
            if ((a * x) % m == 1) return x;
        }
        return 1; // fallback
    }

    public String encrypt(String plaintext, int key) {
        key = ((key % 26) + 26) % 26;
        StringBuilder result = new StringBuilder();
        for (char c : plaintext.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int p = c - base;
                result.append((char) ((p * key % 26 + 26) % 26 + base));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    public String decrypt(String ciphertext, int key) {
        int keyInv = modularInverse(key, 26);
        return encrypt(ciphertext, keyInv);
    }

    public String encrypt(String text, String key) {
        try { return encrypt(text, Integer.parseInt(key.trim())); }
        catch (NumberFormatException e) { return encrypt(text, 3); }
    }

    public String decrypt(String text, String key) {
        try { return decrypt(text, Integer.parseInt(key.trim())); }
        catch (NumberFormatException e) { return decrypt(text, 3); }
    }
}
