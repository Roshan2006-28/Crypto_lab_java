package com.cryptolab.crypto;

import org.springframework.stereotype.Component;
import java.util.*;

/**
 * COLUMNAR TRANSPOSITION CIPHER
 * Write plaintext in rows under a keyword.
 * Reorder columns alphabetically by keyword, then read each column.
 */
@Component
public class ColumnarTranspositionCipher {

    public String encrypt(String plaintext, String keyword) {
        keyword = keyword.toUpperCase().replaceAll("[^A-Z]", "");
        if (keyword.isEmpty()) keyword = "KEY";
        int cols = keyword.length();
        // Pad plaintext
        int pad = (cols - plaintext.length() % cols) % cols;
        String padded = plaintext + "X".repeat(pad);
        int rows = padded.length() / cols;
        // Fill grid
        char[][] grid = new char[rows][cols];
        for (int i = 0; i < padded.length(); i++) {
            grid[i / cols][i % cols] = padded.charAt(i);
        }
        // Get column order by sorting keyword
        Integer[] order = new Integer[cols];
        for (int i = 0; i < cols; i++) order[i] = i;
        String finalKeyword = keyword;
        Arrays.sort(order, Comparator.comparingInt(i -> finalKeyword.charAt(i)));
        // Read columns in sorted order
        StringBuilder result = new StringBuilder();
        for (int col : order) {
            for (int row = 0; row < rows; row++) {
                result.append(grid[row][col]);
            }
        }
        return result.toString();
    }

    public String decrypt(String ciphertext, String keyword) {
        keyword = keyword.toUpperCase().replaceAll("[^A-Z]", "");
        if (keyword.isEmpty()) keyword = "KEY";
        int cols = keyword.length();
        int rows = (int) Math.ceil((double) ciphertext.length() / cols);
        // Get column order
        Integer[] order = new Integer[cols];
        for (int i = 0; i < cols; i++) order[i] = i;
        String finalKeyword = keyword;
        Arrays.sort(order, Comparator.comparingInt(i -> finalKeyword.charAt(i)));
        // Fill columns in sorted order
        char[][] grid = new char[rows][cols];
        int pos = 0;
        for (int col : order) {
            for (int row = 0; row < rows; row++) {
                if (pos < ciphertext.length()) grid[row][col] = ciphertext.charAt(pos++);
            }
        }
        // Read row by row
        StringBuilder result = new StringBuilder();
        for (char[] row : grid) result.append(new String(row));
        return result.toString().replaceAll("X+$", "");
    }
}
