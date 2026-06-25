package com.expensemanager.service.impl;

import com.expensemanager.dto.AccountResponse;
import com.expensemanager.dto.SummaryResponse;
import com.expensemanager.entity.TransactionType;
import com.expensemanager.exception.BusinessException;
import com.expensemanager.repository.AccountRepository;
import com.expensemanager.repository.TransactionRepository;
import com.expensemanager.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SummaryServiceImpl implements SummaryService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public SummaryResponse getSummary(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BusinessException("Ngay bat dau khong the sau ngay ket thuc");
        }

        // Tong so du tat ca nguon tien (tinh tai thoi diem hien tai, khong phu thuoc khoang thoi gian loc)
        List<AccountResponse> accounts = accountRepository.findAll().stream()
                .map(AccountResponse::fromEntity)
                .collect(Collectors.toList());

        BigDecimal totalBalance = accounts.stream()
                .map(AccountResponse::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Tong thu/chi trong khoang thoi gian duoc chon
        BigDecimal totalIncome = transactionRepository.sumAmountByTypeAndDateRange(
                TransactionType.INCOME, from, to);
        BigDecimal totalExpense = transactionRepository.sumAmountByTypeAndDateRange(
                TransactionType.EXPENSE, from, to);

        // Chi tieu nhom theo danh muc trong khoang thoi gian
        List<Object[]> rawBreakdown = transactionRepository.sumAmountGroupByCategory(
                TransactionType.EXPENSE, from, to);

        List<SummaryResponse.CategoryBreakdown> expenseByCategory = rawBreakdown.stream()
                .map(row -> new SummaryResponse.CategoryBreakdown(
                        (Long) row[0],
                        (String) row[1],
                        (BigDecimal) row[2]))
                .collect(Collectors.toList());

        return new SummaryResponse(
                from,
                to,
                totalBalance,
                accounts,
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense),
                expenseByCategory
        );
    }
}
