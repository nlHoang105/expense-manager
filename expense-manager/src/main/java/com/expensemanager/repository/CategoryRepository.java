package com.expensemanager.repository;

import com.expensemanager.entity.Category;
import com.expensemanager.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<Category> findByType(TransactionType type);

}
