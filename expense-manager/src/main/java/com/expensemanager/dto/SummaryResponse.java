package com.expensemanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Du lieu tong quan tai chinh: tong so du tat ca nguon tien,
 * tong thu/chi trong khoang thoi gian, va chi tieu nhom theo danh muc.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SummaryResponse {

    private LocalDate fromDate;
    private LocalDate toDate;

    private BigDecimal totalBalanceAllAccounts; // Tong so du cong tat ca nguon tien
    private List<AccountResponse> accounts;     // Chi tiet so du tung nguon tien

    private BigDecimal totalIncome;   // Tong thu trong khoang thoi gian
    private BigDecimal totalExpense;  // Tong chi trong khoang thoi gian
    private BigDecimal netAmount;     // Chenh lech thu - chi

    private List<CategoryBreakdown> expenseByCategory; // Chi tieu nhom theo danh muc

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryBreakdown {
        private Long categoryId;
        private String categoryName;
        private BigDecimal amount;
    }
}
