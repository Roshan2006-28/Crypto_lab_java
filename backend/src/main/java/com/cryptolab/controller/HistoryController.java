package com.cryptolab.controller;

import com.cryptolab.config.JwtUtil;
import com.cryptolab.dto.CryptoDTOs;
import com.cryptolab.service.CryptoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * HISTORY CONTROLLER
 * GET /api/history          — get all history for authenticated user
 * GET /api/history/stats    — get encrypt/decrypt counts
 * DELETE /api/history/{id}  — delete a specific history record
 */
@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {

    private final CryptoService cryptoService;
    private final JwtUtil jwtUtil;

    @GetMapping
    public ResponseEntity<?> getHistory(@RequestHeader("Authorization") String authHeader) {
        try {
            UUID userId = extractUserId(authHeader);
            List<CryptoDTOs.HistoryResponse> history = cryptoService.getHistory(userId);
            return ResponseEntity.ok(Map.of("history", history, "count", history.size()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats(@RequestHeader("Authorization") String authHeader) {
        try {
            UUID userId = extractUserId(authHeader);
            return ResponseEntity.ok(Map.of(
                "total",    cryptoService.getTotalCount(userId),
                "encrypted", cryptoService.getEncryptCount(userId),
                "decrypted", cryptoService.getDecryptCount(userId)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private UUID extractUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "").trim();
        return UUID.fromString(jwtUtil.extractUserId(token));
    }
}
