package com.expensemanager.repository;

import com.expensemanager.entity.Transaction;
import com.expensemanager.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountId(Long accountId);

    List<Transaction> findByCategoryId(Long categoryId);

    List<Transaction> findByTransactionDateBetween(LocalDate from, LocalDate to);

    List<Transaction> findByTypeAndTransactionDateBetween(TransactionType type, LocalDate from, LocalDate to);

    // Tinh tong tien theo loai (THU/CHI) trong khoang thoi gian -> dung cho thong ke tong quan
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.type = :type AND t.transactionDate BETWEEN :from AND :to")
    BigDecimal sumAmountByTypeAndDateRange(@Param("type") TransactionType type,
                                            @Param("from") LocalDate from,
                                            @Param("to") LocalDate to);

    // Tong chi tieu nhom theo danh muc trong khoang thoi gian -> dung cho bieu do/thong ke chi tieu theo danh muc
    @Query("SELECT t.category.id, t.category.name, COALESCE(SUM(t.amount), 0) " +
           "FROM Transaction t " +
           "WHERE t.type = :type AND t.transactionDate BETWEEN :from AND :to " +
           "GROUP BY t.category.id, t.category.name " +
           "ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumAmountGroupByCategory(@Param("type") TransactionType type,
                                             @Param("from") LocalDate from,
                                             @Param("to") LocalDate to);

}
