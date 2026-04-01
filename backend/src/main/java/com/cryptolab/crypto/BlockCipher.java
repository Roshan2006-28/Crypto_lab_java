package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

@Component
public class BlockCipher {

    private int deriveKeyConstant(String key) {
        int sum = 0;
        for (char c : key.toCharArray()) {
            sum += c;
        }
        return sum & 0xFF;
    }

    public String encrypt(String plaintext, String key) {
        int kc = deriveKeyConstant(key);
        byte[] bytes = plaintext.getBytes();
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            int enc = ((b & 0xFF) + kc) & 0xFF;
            enc = enc ^ 0x5A;
            hex.append(String.format("%02x", enc));
        }
        return hex.toString();
    }

    public String decrypt(String hexCiphertext, String key) {
        int kc = deriveKeyConstant(key);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < hexCiphertext.length(); i += 2) {
            int b = Integer.parseInt(hexCiphertext.substring(i, i + 2), 16);
            int dec = (b ^ 0x5A);
            dec = (dec - kc + 256) & 0xFF;
            result.append((char) dec);
        }
        return result.toString();
    }
}
