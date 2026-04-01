package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

/**
 * RAIL FENCE CIPHER
 * Writes text in a zigzag pattern across N rails, then reads row by row.
 */
@Component
public class RailFenceCipher {

    public String encrypt(String plaintext, int rails) {
        if (rails < 2) rails = 2;
        StringBuilder[] fence = new StringBuilder[rails];
        for (int i = 0; i < rails; i++) fence[i] = new StringBuilder();
        int rail = 0, direction = 1;
        for (char c : plaintext.toCharArray()) {
            fence[rail].append(c);
            if (rail == 0) direction = 1;
            else if (rail == rails - 1) direction = -1;
            rail += direction;
        }
        StringBuilder result = new StringBuilder();
        for (StringBuilder row : fence) result.append(row);
        return result.toString();
    }

    public String decrypt(String ciphertext, int rails) {
        if (rails < 2) rails = 2;
        int n = ciphertext.length();
        int[] indices = new int[n];
        int rail = 0, direction = 1;
        for (int i = 0; i < n; i++) {
            indices[i] = rail;
            if (rail == 0) direction = 1;
            else if (rail == rails - 1) direction = -1;
            rail += direction;
        }
        int[] lengths = new int[rails];
        for (int idx : indices) lengths[idx]++;
        char[][] fence = new char[rails][];
        int pos = 0;
        for (int r = 0; r < rails; r++) {
            fence[r] = new char[lengths[r]];
            for (int j = 0; j < lengths[r]; j++) fence[r][j] = ciphertext.charAt(pos++);
        }
        int[] railPos = new int[rails];
        StringBuilder result = new StringBuilder();
        for (int idx : indices) result.append(fence[idx][railPos[idx]++]);
        return result.toString();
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
