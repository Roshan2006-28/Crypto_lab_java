package com.cryptolab.crypto;

import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * ELGAMAL CRYPTOSYSTEM
 * Asymmetric encryption based on discrete logarithm problem.
 * Uses small prime p=257 for educational demo.
 * Public key: (p, g, h=g^x mod p)
 * Private key: x
 * Encrypt: C1=g^k mod p, C2=m*h^k mod p
 * Decrypt: m = C2 * (C1^x)^-1 mod p
 */
@Component
public class ElGamalAlgorithm {

    private static final long P = 257L;   // prime modulus
    private static final long G = 3L;     // generator
    private static final long DEFAULT_X = 7L;  // default private key
    private static final long K = 5L;     // ephemeral key (fixed for deterministic demo)

    private long modPow(long base, long exp, long mod) {
        long result = 1L;
        base %= mod;
        while (exp > 0) {
            if ((exp & 1) == 1) result = result * base % mod;
            exp >>= 1;
            base = base * base % mod;
        }
        return result;
    }

    private long modularInverse(long a, long m) {
        for (long i = 1; i < m; i++) if ((a * i) % m == 1) return i;
        return 1;
    }

    public String encrypt(String plaintext, long privateKey) {
        long h = modPow(G, privateKey, P);
        long c1 = modPow(G, K, P);
        return Arrays.stream(plaintext.chars().toArray())
                .mapToObj(m -> c1 + ":" + (m * modPow(h, K, P) % P))
                .collect(Collectors.joining(" "));
    }

    public String decrypt(String ciphertext, long privateKey) {
        try {
            return Arrays.stream(ciphertext.trim().split("\\s+"))
                    .map(pair -> {
                        String[] parts = pair.split(":");
                        long c1 = Long.parseLong(parts[0]);
                        long c2 = Long.parseLong(parts[1]);
                        long s = modPow(c1, privateKey, P);
                        long sInv = modularInverse(s, P);
                        return String.valueOf((char) (c2 * sInv % P));
                    })
                    .collect(Collectors.joining());
        } catch (Exception e) {
            return "Decryption error: ensure input is valid ElGamal ciphertext";
        }
    }

    public String encrypt(String text, String key) {
        try { return encrypt(text, Long.parseLong(key.trim())); }
        catch (NumberFormatException e) { return encrypt(text, DEFAULT_X); }
    }

    public String decrypt(String text, String key) {
        try { return decrypt(text, Long.parseLong(key.trim())); }
        catch (NumberFormatException e) { return decrypt(text, DEFAULT_X); }
    }
}
