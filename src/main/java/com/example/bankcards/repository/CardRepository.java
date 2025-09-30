package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {
    Page<Card> findAllByUserId(long userId, Pageable pageable);
    Page<Card> findAllByStatus(CardStatus status, Pageable pageable);
    Boolean existsByNumberEncrypted(byte[] numberEncrypted);
}
