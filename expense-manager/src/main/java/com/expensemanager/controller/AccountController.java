package com.expensemanager.controller;

import com.expensemanager.dto.AccountRequest;
import com.expensemanager.dto.AccountResponse;
import com.expensemanager.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Quan ly nguon tien: tien mat, ngan hang, vi dien tu.
 *
 * Cac endpoint:
 *   POST   /api/accounts        -> tao nguon tien moi
 *   GET    /api/accounts        -> lay danh sach tat ca nguon tien
 *   GET    /api/accounts/{id}   -> lay chi tiet 1 nguon tien
 *   PUT    /api/accounts/{id}   -> sua ten/loai nguon tien
 *   DELETE /api/accounts/{id}   -> xoa nguon tien (chi xoa duoc khi chua co giao dich)
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody AccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAll() {
        return ResponseEntity.ok(accountService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody AccountRequest request) {
        return ResponseEntity.ok(accountService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        accountService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
