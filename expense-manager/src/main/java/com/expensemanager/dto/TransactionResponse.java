package com.expensemanager.dto;

import com.expensemanager.entity.Transaction;
import com.expensemanager.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private Long id;
    private TransactionType type;
    private BigDecimal amount;
    private String note;
    private LocalDate transactionDate;
    private LocalDateTime createdAt;

    private Long accountId;
    private String accountName;

    private Long categoryId;
    private String categoryName;

    public static TransactionResponse fromEntity(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getType(),
                t.getAmount(),
                t.getNote(),
                t.getTransactionDate(),
                t.getCreatedAt(),
                t.getAccount().getId(),
                t.getAccount().getName(),
                t.getCategory().getId(),
                t.getCategory().getName()
        );
    }
}
