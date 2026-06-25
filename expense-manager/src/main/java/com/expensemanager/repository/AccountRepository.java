package com.expensemanager.repository;

import com.expensemanager.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByNameIgnoreCase(String name);

}
