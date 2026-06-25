package com.expensemanager.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Dai dien cho mot nguon tien: tien mat, tai khoan ngan hang, hoac vi dien tu.
 * Moi nguon tien co so du rieng, duoc cap nhat tu dong khi co giao dich.
 */
@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name; // Ten nguon tien, vi du: "Tien mat", "Vietcombank", "Momo"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountType type; // CASH, BANK, E_WALLET

    @Column(name = "balance", nullable = false, precision = 18, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO; // So du hien tai

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Quan he 1-N: 1 nguon tien co nhieu giao dich.
    // JsonIgnore de tranh vong lap vo han khi tra ve JSON (Account -> Transaction -> Account -> ...)
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Transaction> transactions = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.balance == null) {
            this.balance = BigDecimal.ZERO;
        }
    }
}
