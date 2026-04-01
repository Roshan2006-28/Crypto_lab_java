package com.cryptolab.dto;

import lombok.*;

public class CryptoDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CryptoRequest {
        private String text;
        private String algorithm;
        private String key;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CryptoResponse {
        private String inputText;
        private String outputText;
        private String algorithm;
        private String keyUsed;
        private String operationType;
        private double entropy;
        private String message;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HistoryResponse {
        private String id;
        private String inputText;
        private String cipherType;
        private String keyValue;
        private String encryptedText;
        private String decryptedText;
        private String createdAt;
    }
}
