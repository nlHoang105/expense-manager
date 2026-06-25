package com.expensemanager.service;

import com.expensemanager.dto.TransactionRequest;
import com.expensemanager.dto.TransactionResponse;

import java.time.LocalDate;
import java.util.List;

public interface TransactionService {

    TransactionResponse create(TransactionRequest request);

    List<TransactionResponse> getAll();

    TransactionResponse getById(Long id);

    List<TransactionResponse> getByAccount(Long accountId);

    List<TransactionResponse> getByCategory(Long categoryId);

    List<TransactionResponse> getByDateRange(LocalDate from, LocalDate to);

    TransactionResponse update(Long id, TransactionRequest request);

    void delete(Long id);

}
