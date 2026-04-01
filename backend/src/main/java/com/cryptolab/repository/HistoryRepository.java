package com.cryptolab.repository;

import com.cryptolab.model.CryptoHistory;
import com.cryptolab.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HistoryRepository extends JpaRepository<CryptoHistory, UUID> {

    List<CryptoHistory> findByUserOrderByCreatedAtDesc(User user);

    List<CryptoHistory> findByUserIdOrderByCreatedAtDesc(UUID userId);

    @Query("SELECT COUNT(h) FROM CryptoHistory h WHERE h.user.id = :userId AND h.encryptedText IS NOT NULL")
    long countEncryptByUserId(UUID userId);

    @Query("SELECT COUNT(h) FROM CryptoHistory h WHERE h.user.id = :userId AND h.decryptedText IS NOT NULL")
    long countDecryptByUserId(UUID userId);

    long countByUserId(UUID userId);

    @Query("SELECT h FROM CryptoHistory h WHERE h.user.id = :userId ORDER BY h.createdAt DESC")
    List<CryptoHistory> findRecentByUserId(UUID userId);
}
