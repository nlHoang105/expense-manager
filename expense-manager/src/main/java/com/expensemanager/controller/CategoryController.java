package com.expensemanager.controller;

import com.expensemanager.dto.CategoryRequest;
import com.expensemanager.dto.CategoryResponse;
import com.expensemanager.entity.TransactionType;
import com.expensemanager.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Quan ly danh muc giao dich (vi du: "An uong", "Luong", "Di chuyen").
 *
 * Cac endpoint:
 *   POST   /api/categories                  -> tao danh muc moi
 *   GET    /api/categories                   -> lay tat ca danh muc
 *   GET    /api/categories?type=EXPENSE      -> loc danh muc theo loai (INCOME/EXPENSE)
 *   GET    /api/categories/{id}              -> lay chi tiet 1 danh muc
 *   PUT    /api/categories/{id}              -> sua danh muc
 *   DELETE /api/categories/{id}              -> xoa danh muc (chi xoa duoc khi chua co giao dich)
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAll(
            @RequestParam(required = false) TransactionType type) {
        if (type != null) {
            return ResponseEntity.ok(categoryService.getByType(type));
        }
        return ResponseEntity.ok(categoryService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
