package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * ADDITIVE CIPHER — same as Caesar, key added to position mod 26
 */
@Component
public class AdditiveCipher {
    private final CaesarCipher caesar = new CaesarCipher();
    public String encrypt(String text, String key) { return caesar.encrypt(text, key); }
    public String decrypt(String text, String key) { return caesar.decrypt(text, key); }
}
