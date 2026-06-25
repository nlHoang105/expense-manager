package com.expensemanager.service.impl;

import com.expensemanager.dto.CategoryRequest;
import com.expensemanager.dto.CategoryResponse;
import com.expensemanager.entity.Category;
import com.expensemanager.entity.TransactionType;
import com.expensemanager.exception.BusinessException;
import com.expensemanager.exception.ResourceNotFoundException;
import com.expensemanager.repository.CategoryRepository;
import com.expensemanager.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BusinessException("Danh muc '" + request.getName() + "' da ton tai");
        }

        Category category = new Category();
        category.setName(request.getName());
        category.setType(request.getType());

        Category saved = categoryRepository.save(category);
        return CategoryResponse.fromEntity(saved);
    }

    @Override
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryResponse> getByType(TransactionType type) {
        return categoryRepository.findByType(type).stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryResponse getById(Long id) {
        return CategoryResponse.fromEntity(findEntityById(id));
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findEntityById(id);

        if (!category.getName().equalsIgnoreCase(request.getName())
                && categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BusinessException("Danh muc '" + request.getName() + "' da ton tai");
        }

        category.setName(request.getName());
        category.setType(request.getType());

        return CategoryResponse.fromEntity(categoryRepository.save(category));
    }

    @Override
    public void delete(Long id) {
        Category category = findEntityById(id);
        if (!category.getTransactions().isEmpty()) {
            throw new BusinessException(
                    "Khong the xoa danh muc da co giao dich. Hay xoa cac giao dich lien quan truoc.");
        }
        categoryRepository.delete(category);
    }

    private Category findEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay danh muc voi id = " + id));
    }
}
