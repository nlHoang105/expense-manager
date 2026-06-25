package com.expensemanager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mot giao dich thu hoac chi.
 * Khi tao/sua/xoa giao dich, so du cua Account lien quan se duoc cap nhat tuong ung
 * (xu ly trong TransactionServiceImpl).
 */
@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type; // INCOME hoac EXPENSE

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal amount; // So tien, luon la gia tri duong

    @Column(length = 255)
    private String note; // Ghi chu, vi du: "An trua voi ban"

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate; // Ngay giao dich (nguoi dung tu chon)

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Nguon tien thuc hien giao dich (vi du: Tien mat, Vietcombank...)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    // Danh muc cua giao dich (vi du: An uong, Luong...)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.transactionDate == null) {
            this.transactionDate = LocalDate.now();
        }
    }
}
