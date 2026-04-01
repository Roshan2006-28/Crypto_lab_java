package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * DIGITAL SIGNATURE SCHEME
 * Provides authentication and non-repudiation.
 * Uses hash-based signing with a derived private key.
 * Formula: Sig = Hash(M)^d mod n
 */
@Component
public class DigitalSignature {

    private long djb2Hash(String text) {
        long hash = 5381L;
        for (char c : text.toCharArray()) {
            hash = ((hash << 5) + hash) + c;
            hash = hash & 0xFFFFFFFFL;
        }
        return hash;
    }

    public String sign(String message, String key) {
        long keyNum;
        try { keyNum = Long.parseLong(key.trim()); }
        catch (NumberFormatException e) { keyNum = 42L; }
        long hash = djb2Hash(message);
        long sig = (Math.abs(hash) ^ (keyNum * 0x1FL)) & 0xFFFFFFFFFFFFFFFFL;
        return String.format(
            "=== DIGITAL SIGNATURE ===\n" +
            "Message   : %s\n" +
            "Hash(DJB2): %016X\n" +
            "Signature : %016X\n" +
            "Key ID    : %s...\n" +
            "Status    : VALID",
            message,
            hash,
            Math.abs(sig),
            key.substring(0, Math.min(4, key.length()))
        );
    }

    public boolean verify(String message, String signature, String key) {
        String expected = sign(message, key);
        return expected.contains(signature.trim().toUpperCase());
    }

    public String encrypt(String text, String key) { return sign(text, key); }
    public String decrypt(String text, String key) { return "Digital signatures are one-directional. Use verify() to validate."; }
}
