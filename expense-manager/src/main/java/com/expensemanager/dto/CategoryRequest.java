package com.expensemanager.dto;

import com.expensemanager.entity.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "Ten danh muc khong duoc de trong")
    private String name;

    @NotNull(message = "Loai danh muc khong duoc de trong (INCOME hoac EXPENSE)")
    private TransactionType type;

}
