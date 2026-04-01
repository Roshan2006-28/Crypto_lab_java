package com.cryptolab.service;

import com.cryptolab.crypto.*;
import com.cryptolab.dto.CryptoDTOs;
import com.cryptolab.model.CryptoHistory;
import com.cryptolab.model.User;
import com.cryptolab.repository.HistoryRepository;
import com.cryptolab.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CryptoService {

    private final CaesarCipher caesarCipher;
    private final AdditiveCipher additiveCipher;
    private final MultiplicativeCipher multiplicativeCipher;
    private final AffineCipher affineCipher;
    private final AutokeyCipher autokeyCipher;
    private final RailFenceCipher railFenceCipher;
    private final ColumnarTranspositionCipher columnarCipher;
    private final OneTimePadCipher oneTimePadCipher;
    private final StreamCipher streamCipher;
    private final BlockCipher blockCipher;
    private final RSAAlgorithm rsaAlgorithm;
    private final ElGamalAlgorithm elGamalAlgorithm;
    private final DigitalSignature digitalSignature;
    private final EntropyCalculator entropyCalculator;
    private final HistoryRepository historyRepository;
    private final UserRepository userRepository;

    // ==================== ENCRYPT ====================
    public CryptoDTOs.CryptoResponse encrypt(CryptoDTOs.CryptoRequest request, UUID userId) {
        String text = request.getText();
        String algo = request.getAlgorithm().toLowerCase();
        String key  = request.getKey() != null ? request.getKey() : "";

        String output = switch (algo) {
            case "caesar"         -> caesarCipher.encrypt(text, key);
            case "additive"       -> additiveCipher.encrypt(text, key);
            case "multiplicative" -> multiplicativeCipher.encrypt(text, key);
            case "affine"         -> affineCipher.encrypt(text, key);
            case "autokey"        -> autokeyCipher.encrypt(text, key);
            case "railfence"      -> railFenceCipher.encrypt(text, key);
            case "columnar"       -> columnarCipher.encrypt(text, key);
            case "otp"            -> oneTimePadCipher.encrypt(text, key);
            case "stream"         -> streamCipher.encrypt(text, key);
            case "block"          -> blockCipher.encrypt(text, key);
            case "rsa"            -> rsaAlgorithm.encrypt(text, key);
            case "elgamal"        -> elGamalAlgorithm.encrypt(text, key);
            case "digital_sig"    -> digitalSignature.encrypt(text, key);
            case "entropy"        -> entropyCalculator.encrypt(text, key);
            default               -> "Unknown algorithm: " + algo;
        };

        saveHistory(userId, text, algo, key, output, null);

        return CryptoDTOs.CryptoResponse.builder()
                .inputText(text)
                .outputText(output)
                .algorithm(algo)
                .keyUsed(key)
                .operationType("ENCRYPT")
                .entropy(calculateEntropy(output))
                .message("Encryption successful")
                .build();
    }

    // ==================== DECRYPT ====================
    public CryptoDTOs.CryptoResponse decrypt(CryptoDTOs.CryptoRequest request, UUID userId) {
        String text = request.getText();
        String algo = request.getAlgorithm().toLowerCase();
        String key  = request.getKey() != null ? request.getKey() : "";

        String output = switch (algo) {
            case "caesar"         -> caesarCipher.decrypt(text, key);
            case "additive"       -> additiveCipher.decrypt(text, key);
            case "multiplicative" -> multiplicativeCipher.decrypt(text, key);
            case "affine"         -> affineCipher.decrypt(text, key);
            case "autokey"        -> autokeyCipher.decrypt(text, key);
            case "railfence"      -> railFenceCipher.decrypt(text, key);
            case "columnar"       -> columnarCipher.decrypt(text, key);
            case "otp"            -> oneTimePadCipher.decrypt(text, key);
            case "stream"         -> streamCipher.decrypt(text, key);
            case "block"          -> blockCipher.decrypt(text, key);
            case "rsa"            -> rsaAlgorithm.decrypt(text, key);
            case "elgamal"        -> elGamalAlgorithm.decrypt(text, key);
            default               -> "Unknown or non-decryptable algorithm: " + algo;
        };

        saveHistory(userId, text, algo, key, null, output);

        return CryptoDTOs.CryptoResponse.builder()
                .inputText(text)
                .outputText(output)
                .algorithm(algo)
                .keyUsed(key)
                .operationType("DECRYPT")
                .entropy(calculateEntropy(text))
                .message("Decryption successful")
                .build();
    }

    // ==================== HISTORY ====================
    public List<CryptoDTOs.HistoryResponse> getHistory(UUID userId) {
        return historyRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(h -> CryptoDTOs.HistoryResponse.builder()
                        .id(h.getId().toString())
                        .inputText(h.getInputText())
                        .cipherType(h.getCipherType())
                        .keyValue(h.getKeyValue())
                        .encryptedText(h.getEncryptedText())
                        .decryptedText(h.getDecryptedText())
                        .createdAt(h.getCreatedAt() != null ? h.getCreatedAt().toString() : "")
                        .build())
                .collect(Collectors.toList());
    }

    public long getEncryptCount(UUID userId) {
        return historyRepository.countEncryptByUserId(userId);
    }

    public long getDecryptCount(UUID userId) {
        return historyRepository.countDecryptByUserId(userId);
    }

    public long getTotalCount(UUID userId) {
        return historyRepository.countByUserId(userId);
    }

    // ==================== HELPERS ====================
    private void saveHistory(UUID userId, String input, String algo, String key, String encrypted, String decrypted) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return;
            CryptoHistory record = CryptoHistory.builder()
                    .user(user)
                    .inputText(input)
                    .cipherType(algo)
                    .keyValue(key.isEmpty() ? "-" : key)
                    .encryptedText(encrypted)
                    .decryptedText(decrypted)
                    .build();
            historyRepository.save(record);
        } catch (Exception e) {
            // Log but don't fail the crypto operation
            System.err.println("Failed to save history: " + e.getMessage());
        }
    }

    private double calculateEntropy(String text) {
        return entropyCalculator.calculate(text);
    }
}
