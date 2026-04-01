package com.cryptolab.crypto;

import org.springframework.stereotype.Component;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * RSA CRYPTOSYSTEM
 * Asymmetric encryption based on difficulty of factoring large numbers.
 * Demo uses p=61, q=53 for educational purposes.
 * Formula: C = M^e mod n | M = C^d mod n
 * n = p*q, phi = (p-1)*(q-1), e coprime to phi, d = e^-1 mod phi
 */
@Component
public class RSAAlgorithm {

    // Demo primes (small for educational use)
    private static final long P = 61L;
    private static final long Q = 53L;
    private static final long N = P * Q;          // 3233
    private static final long PHI = (P - 1) * (Q - 1); // 3120
    private static final long E = 17L;             // public exponent
    private static final long D;                   // private exponent

    static {
        // Extended Euclidean to find d such that e*d ≡ 1 (mod phi)
        D = modularInverseStatic(E, PHI);
    }

    private static long modularInverseStatic(long a, long m) {
        long[] result = extendedGcd(a, m);
        return ((result[1] % m) + m) % m;
    }

    private static long[] extendedGcd(long a, long b) {
        if (b == 0) return new long[]{a, 1, 0};
        long[] r = extendedGcd(b, a % b);
        return new long[]{r[0], r[2], r[1] - (a / b) * r[2]};
    }

    private long modPow(long base, long exp, long mod) {
        BigInteger b = BigInteger.valueOf(base);
        BigInteger e = BigInteger.valueOf(exp);
        BigInteger m = BigInteger.valueOf(mod);
        return b.modPow(e, m).longValue();
    }

    public String encrypt(String plaintext) {
        return Arrays.stream(plaintext.chars().toArray())
                .mapToObj(c -> String.valueOf(modPow(c, E, N)))
                .collect(Collectors.joining(" "));
    }

    public String decrypt(String ciphertext) {
        try {
            return Arrays.stream(ciphertext.trim().split("\\s+"))
                    .map(token -> String.valueOf((char) modPow(Long.parseLong(token), D, N)))
                    .collect(Collectors.joining());
        } catch (Exception e) {
            return "Decryption error: ensure input is valid RSA ciphertext (space-separated numbers)";
        }
    }

    public String encrypt(String text, String key) { return encrypt(text); }
    public String decrypt(String text, String key) { return decrypt(text); }

    public String getPublicKey() { return "e=" + E + ", n=" + N; }
    public String getPrivateKey() { return "d=" + D + ", n=" + N; }
}
