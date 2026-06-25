package com.expensemanager.service.impl;

import com.expensemanager.dto.AccountRequest;
import com.expensemanager.dto.AccountResponse;
import com.expensemanager.entity.Account;
import com.expensemanager.exception.BusinessException;
import com.expensemanager.exception.ResourceNotFoundException;
import com.expensemanager.repository.AccountRepository;
import com.expensemanager.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    public AccountResponse create(AccountRequest request) {
        if (accountRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BusinessException("Nguon tien '" + request.getName() + "' da ton tai");
        }

        Account account = new Account();
        account.setName(request.getName());
        account.setType(request.getType());
        account.setBalance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO);

        Account saved = accountRepository.save(account);
        return AccountResponse.fromEntity(saved);
    }

    @Override
    public List<AccountResponse> getAll() {
        return accountRepository.findAll().stream()
                .map(AccountResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public AccountResponse getById(Long id) {
        Account account = findEntityById(id);
        return AccountResponse.fromEntity(account);
    }

    @Override
    public AccountResponse update(Long id, AccountRequest request) {
        Account account = findEntityById(id);

        // Neu doi ten, kiem tra ten moi co bi trung voi nguon tien khac khong
        if (!account.getName().equalsIgnoreCase(request.getName())
                && accountRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BusinessException("Nguon tien '" + request.getName() + "' da ton tai");
        }

        account.setName(request.getName());
        account.setType(request.getType());
        // Luu y: khong cho sua truc tiep so du tai day de tranh sai lech voi lich su giao dich.
        // So du chi nen thay doi thong qua tao/sua/xoa Transaction.

        Account saved = accountRepository.save(account);
        return AccountResponse.fromEntity(saved);
    }

    @Override
    public void delete(Long id) {
        Account account = findEntityById(id);
        if (!account.getTransactions().isEmpty()) {
            throw new BusinessException(
                    "Khong the xoa nguon tien da co giao dich. Hay xoa cac giao dich lien quan truoc.");
        }
        accountRepository.delete(account);
    }

    private Account findEntityById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay nguon tien voi id = " + id));
    }
}
