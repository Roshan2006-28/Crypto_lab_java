package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * AUTOKEY CIPHER
 * Polyalphabetic cipher. Key = keyword + plaintext (extends itself).
 * Avoids repeating key problem of Vigenère.
 */
@Component
public class AutokeyCipher {

    public String encrypt(String plaintext, String keyword) {
        String kw = keyword.toUpperCase().replaceAll("[^A-Z]", "");
        if (kw.isEmpty()) kw = "KEY";
        StringBuilder keyStream = new StringBuilder(kw);
        StringBuilder result = new StringBuilder();
        int keyIndex = 0;
        for (char c : plaintext.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int k = keyStream.charAt(keyIndex) - 'A';
                char enc = (char) ((c - base + k) % 26 + base);
                result.append(enc);
                keyStream.append(Character.toUpperCase(c));
                keyIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    public String decrypt(String ciphertext, String keyword) {
        String kw = keyword.toUpperCase().replaceAll("[^A-Z]", "");
        if (kw.isEmpty()) kw = "KEY";
        StringBuilder keyStream = new StringBuilder(kw);
        StringBuilder result = new StringBuilder();
        int keyIndex = 0;
        for (char c : ciphertext.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int k = keyStream.charAt(keyIndex) - 'A';
                char dec = (char) ((c - base - k + 26) % 26 + base);
                result.append(dec);
                keyStream.append(Character.toUpperCase(dec));
                keyIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
