package com.expensemanager.controller;

import com.expensemanager.dto.TransactionRequest;
import com.expensemanager.dto.TransactionResponse;
import com.expensemanager.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Quan ly giao dich thu/chi. Day la nghiep vu trung tam: moi giao dich
 * deu tu dong cap nhat so du cua nguon tien lien quan.
 *
 * Cac endpoint:
 *   POST   /api/transactions                          -> tao giao dich moi
 *   GET    /api/transactions                           -> lay tat ca giao dich
 *   GET    /api/transactions/{id}                      -> lay chi tiet 1 giao dich
 *   GET    /api/transactions/account/{accountId}        -> loc theo nguon tien
 *   GET    /api/transactions/category/{categoryId}      -> loc theo danh muc
 *   GET    /api/transactions/range?from=...&to=...      -> loc theo khoang ngay
 *   PUT    /api/transactions/{id}                       -> sua giao dich
 *   DELETE /api/transactions/{id}                       -> xoa giao dich
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAll() {
        return ResponseEntity.ok(transactionService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getById(id));
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionResponse>> getByAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.getByAccount(accountId));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<TransactionResponse>> getByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(transactionService.getByCategory(categoryId));
    }

    @GetMapping("/range")
    public ResponseEntity<List<TransactionResponse>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(transactionService.getByDateRange(from, to));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> update(@PathVariable Long id,
                                                         @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(transactionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
