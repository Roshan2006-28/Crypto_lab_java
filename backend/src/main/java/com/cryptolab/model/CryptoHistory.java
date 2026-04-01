package com.cryptolab.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "crypto_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CryptoHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "input_text", columnDefinition = "TEXT")
    private String inputText;

    @Column(name = "cipher_type", nullable = false)
    private String cipherType;

    @Column(name = "key_value")
    private String keyValue;

    @Column(name = "encrypted_text", columnDefinition = "TEXT")
    private String encryptedText;

    @Column(name = "decrypted_text", columnDefinition = "TEXT")
    private String decryptedText;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
