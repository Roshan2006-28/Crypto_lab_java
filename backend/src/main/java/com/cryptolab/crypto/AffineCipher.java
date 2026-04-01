package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * AFFINE CIPHER
 * Combines multiplicative and additive ciphers.
 * Formula: C = (a*P + b) mod 26 | P = a_inv * (C - b) mod 26
 * Key format: "a,b" — a must be coprime to 26
 */
@Component
public class AffineCipher {

    private int modularInverse(int a, int m) {
        a = ((a % m) + m) % m;
        for (int x = 1; x < m; x++) {
            if ((a * x) % m == 1) return x;
        }
        return 1;
    }

    public String encrypt(String plaintext, int a, int b) {
        StringBuilder result = new StringBuilder();
        for (char c : plaintext.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int p = c - base;
                result.append((char) (((a * p + b) % 26 + 26) % 26 + base));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    public String decrypt(String ciphertext, int a, int b) {
        int aInv = modularInverse(a, 26);
        StringBuilder result = new StringBuilder();
        for (char c : ciphertext.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int ci = c - base;
                result.append((char) (((aInv * (ci - b)) % 26 + 26) % 26 + base));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    public String encrypt(String text, String key) {
        int[] params = parseKey(key);
        return encrypt(text, params[0], params[1]);
    }

    public String decrypt(String text, String key) {
        int[] params = parseKey(key);
        return decrypt(text, params[0], params[1]);
    }

    private int[] parseKey(String key) {
        try {
            String[] parts = key.split(",");
            return new int[]{ Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()) };
        } catch (Exception e) {
            return new int[]{ 3, 5 }; // default
        }
    }
}
