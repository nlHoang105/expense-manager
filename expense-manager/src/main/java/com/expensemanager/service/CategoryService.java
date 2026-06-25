package com.expensemanager.service;

import com.expensemanager.dto.CategoryRequest;
import com.expensemanager.dto.CategoryResponse;
import com.expensemanager.entity.TransactionType;

import java.util.List;

public interface CategoryService {

    CategoryResponse create(CategoryRequest request);

    List<CategoryResponse> getAll();

    List<CategoryResponse> getByType(TransactionType type);

    CategoryResponse getById(Long id);

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);

}
