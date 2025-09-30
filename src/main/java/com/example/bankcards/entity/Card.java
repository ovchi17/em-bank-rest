package com.example.bankcards.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "cards",
        indexes = {
        @Index(name = "ix_cards_owner", columnList = "owner_id"),
        @Index(name = "ix_cards_last4", columnList = "last4")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id")
    private User user;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "number_encrypted", nullable = false)
    private byte[] numberEncrypted;

    @Column(name = "last4", nullable = false, length = 4)
    private String cardNumberLast4Digit;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "balance", nullable = false)
    private long balance;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CardStatus status;

}
