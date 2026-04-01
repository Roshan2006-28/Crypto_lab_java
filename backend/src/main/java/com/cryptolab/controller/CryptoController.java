package com.cryptolab.controller;

import com.cryptolab.config.JwtUtil;
import com.cryptolab.dto.CryptoDTOs;
import com.cryptolab.service.CryptoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * CRYPTO CONTROLLER
 * POST /api/crypto/encrypt  — encrypt plaintext
 * POST /api/crypto/decrypt  — decrypt ciphertext
 * GET  /api/crypto/algorithms — list all supported algorithms
 */
@RestController
@RequestMapping("/api/crypto")
@RequiredArgsConstructor
public class CryptoController {

    private final CryptoService cryptoService;
    private final JwtUtil jwtUtil;

    @PostMapping("/encrypt")
    public ResponseEntity<?> encrypt(@RequestBody CryptoDTOs.CryptoRequest request,
                                     @RequestHeader("Authorization") String authHeader) {
        try {
            UUID userId = extractUserId(authHeader);
            if (request.getText() == null || request.getText().isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Text is required"));
            if (request.getAlgorithm() == null || request.getAlgorithm().isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Algorithm is required"));

            CryptoDTOs.CryptoResponse response = cryptoService.encrypt(request, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/decrypt")
    public ResponseEntity<?> decrypt(@RequestBody CryptoDTOs.CryptoRequest request,
                                     @RequestHeader("Authorization") String authHeader) {
        try {
            UUID userId = extractUserId(authHeader);
            if (request.getText() == null || request.getText().isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Text is required"));
            if (request.getAlgorithm() == null || request.getAlgorithm().isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Algorithm is required"));

            CryptoDTOs.CryptoResponse response = cryptoService.decrypt(request, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/algorithms")
    public ResponseEntity<?> listAlgorithms() {
        return ResponseEntity.ok(Map.of("algorithms", new String[]{
            "caesar", "additive", "multiplicative", "affine", "autokey",
            "railfence", "columnar", "otp", "stream", "block",
            "rsa", "elgamal", "digital_sig", "entropy"
        }));
    }

    private UUID extractUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "").trim();
        return UUID.fromString(jwtUtil.extractUserId(token));
    }
}
