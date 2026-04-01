package com.cryptolab.crypto;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EntropyCalculator {

    public double calculate(String text) {
        if (text == null || text.isEmpty()) {
            return 0.0;
        }
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : text.toCharArray()) {
            freq.merge(c, 1, Integer::sum);
        }
        double n = text.length();
        double entropy = 0.0;
        for (int count : freq.values()) {
            double p = count / n;
            entropy -= p * (Math.log(p) / Math.log(2));
        }
        return entropy;
    }

    public String analyze(String text) {
        double h = calculate(text);
        double maxH = Math.log(26) / Math.log(2);
        double randomness = Math.min(100.0, (h / maxH) * 100);
        String strength;
        if (h < 2.0) {
            strength = "VERY LOW";
        } else if (h < 3.0) {
            strength = "LOW";
        } else if (h < 4.0) {
            strength = "MEDIUM";
        } else if (h < 4.5) {
            strength = "HIGH";
        } else {
            strength = "VERY HIGH";
        }

        return String.format(
                "Entropy: %.4f bits/symbol | Randomness: %.1f%% | Strength: %s",
                h,
                randomness,
                strength
        );
    }

    public String encrypt(String text, String key) {
        return analyze(text);
    }
}
