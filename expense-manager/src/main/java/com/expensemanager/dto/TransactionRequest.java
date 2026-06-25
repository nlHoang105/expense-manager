package com.expensemanager.dto;

import com.expensemanager.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Du lieu nguoi dung gui len khi tao/sua mot giao dich.
 */
@Data
public class TransactionRequest {

    @NotNull(message = "Loai giao dich khong duoc de trong (INCOME hoac EXPENSE)")
    private TransactionType type;

    @NotNull(message = "So tien khong duoc de trong")
    @DecimalMin(value = "0.01", message = "So tien phai lon hon 0")
    private BigDecimal amount;

    private String note;

    // Neu khong truyen, he thong tu lay ngay hien tai
    private LocalDate transactionDate;

    @NotNull(message = "Phai chon nguon tien (accountId)")
    private Long accountId;

    @NotNull(message = "Phai chon danh muc (categoryId)")
    private Long categoryId;

}
