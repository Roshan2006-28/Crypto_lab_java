package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * STREAM CIPHER (XOR-based)
 * Uses a linear congruential PRNG seeded by the key to generate a keystream.
 * Each plaintext byte is XORed with a keystream byte.
 * Formula: KS = PRNG(seed), C_i = P_i XOR KS_i
 */
@Component
public class StreamCipher {

    private long generateSeed(String key) {
        long seed = 0;
        for (char c : key.toCharArray()) seed = seed * 31 + c;
        return seed & 0xFFFFFFL;
    }

    private int[] generateKeyStream(String key, int length) {
        long seed = generateSeed(key);
        int[] stream = new int[length];
        for (int i = 0; i < length; i++) {
            seed = (seed * 1664525L + 1013904223L) & 0xFFFFFFL;
            stream[i] = (int)(seed & 0xFF);
        }
        return stream;
    }

    public String encrypt(String plaintext, String key) {
        byte[] bytes = plaintext.getBytes();
        int[] ks = generateKeyStream(key, bytes.length);
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            hex.append(String.format("%02x", (bytes[i] ^ ks[i]) & 0xFF));
        }
        return hex.toString();
    }

    public String decrypt(String hexCiphertext, String key) {
        int len = hexCiphertext.length() / 2;
        int[] ks = generateKeyStream(key, len);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < len; i++) {
            int b = Integer.parseInt(hexCiphertext.substring(i * 2, i * 2 + 2), 16);
            result.append((char)(b ^ ks[i]));
        }
        return result.toString();
    }
}
