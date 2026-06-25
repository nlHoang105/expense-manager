package com.expensemanager.service;

import com.expensemanager.dto.AccountRequest;
import com.expensemanager.dto.AccountResponse;

import java.util.List;

public interface AccountService {

    AccountResponse create(AccountRequest request);

    List<AccountResponse> getAll();

    AccountResponse getById(Long id);

    AccountResponse update(Long id, AccountRequest request);

    void delete(Long id);

}
