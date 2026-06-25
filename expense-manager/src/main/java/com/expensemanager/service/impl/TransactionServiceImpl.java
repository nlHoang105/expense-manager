package com.expensemanager.service.impl;

import com.expensemanager.dto.TransactionRequest;
import com.expensemanager.dto.TransactionResponse;
import com.expensemanager.entity.Account;
import com.expensemanager.entity.Category;
import com.expensemanager.entity.Transaction;
import com.expensemanager.entity.TransactionType;
import com.expensemanager.exception.BusinessException;
import com.expensemanager.exception.ResourceNotFoundException;
import com.expensemanager.repository.AccountRepository;
import com.expensemanager.repository.CategoryRepository;
import com.expensemanager.repository.TransactionRepository;
import com.expensemanager.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Xu ly nghiep vu giao dich. Diem quan trong nhat: moi lan tao/sua/xoa
 * giao dich deu phai dieu chinh so du (balance) cua Account lien quan,
 * de so du luon phan anh dung lich su giao dich.
 *
 * Tat ca phuong thuc thay doi du lieu deu duoc danh dau @Transactional:
 * neu co loi xay ra giua duong (vi du khi luu Transaction sau khi da cap
 * nhat balance), toan bo thay doi se duoc rollback, tranh lech so du.
 */
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Account account = findAccount(request.getAccountId());
        Category category = findCategory(request.getCategoryId());

        validateCategoryMatchesType(category, request.getType());

        // Neu la giao dich CHI, kiem tra so du co du khong
        if (request.getType() == TransactionType.EXPENSE
                && account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException(
                    "So du cua '" + account.getName() + "' khong du de thuc hien giao dich nay");
        }

        Transaction transaction = new Transaction();
        transaction.setType(request.getType());
        transaction.setAmount(request.getAmount());
        transaction.setNote(request.getNote());
        transaction.setTransactionDate(
                request.getTransactionDate() != null ? request.getTransactionDate() : LocalDate.now());
        transaction.setAccount(account);
        transaction.setCategory(category);

        // Cap nhat so du nguon tien theo loai giao dich
        applyBalanceChange(account, request.getType(), request.getAmount());
        accountRepository.save(account);

        Transaction saved = transactionRepository.save(transaction);
        return TransactionResponse.fromEntity(saved);
    }

    @Override
    public List<TransactionResponse> getAll() {
        return transactionRepository.findAll().stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionResponse getById(Long id) {
        return TransactionResponse.fromEntity(findEntityById(id));
    }

    @Override
    public List<TransactionResponse> getByAccount(Long accountId) {
        findAccount(accountId); // dam bao account ton tai, neu khong se nem 404
        return transactionRepository.findByAccountId(accountId).stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionResponse> getByCategory(Long categoryId) {
        findCategory(categoryId);
        return transactionRepository.findByCategoryId(categoryId).stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionResponse> getByDateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BusinessException("Ngay bat dau khong the sau ngay ket thuc");
        }
        return transactionRepository.findByTransactionDateBetween(from, to).stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction transaction = findEntityById(id);

        Account newAccount = findAccount(request.getAccountId());
        Category newCategory = findCategory(request.getCategoryId());
        validateCategoryMatchesType(newCategory, request.getType());

        // Buoc 1: Hoan tac tac dong cua giao dich CU len so du cua Account CU
        Account oldAccount = transaction.getAccount();
        reverseBalanceChange(oldAccount, transaction.getType(), transaction.getAmount());

        // Neu giao dich cu/moi dung chung 1 account, dung lai object da hoan tac (oldAccount == newAccount ve id)
        // de tranh ghi de sai thu tu khi luu xuong DB.
        Account effectiveNewAccount = oldAccount.getId().equals(newAccount.getId()) ? oldAccount : newAccount;

        // Buoc 2: Kiem tra so du sau khi ap giao dich MOI (neu la CHI)
        if (request.getType() == TransactionType.EXPENSE
                && effectiveNewAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException(
                    "So du cua '" + effectiveNewAccount.getName() + "' khong du de cap nhat giao dich nay");
        }

        // Buoc 3: Ap tac dong cua giao dich MOI len so du cua Account MOI
        applyBalanceChange(effectiveNewAccount, request.getType(), request.getAmount());

        accountRepository.save(oldAccount);
        if (!effectiveNewAccount.getId().equals(oldAccount.getId())) {
            accountRepository.save(effectiveNewAccount);
        }

        // Buoc 4: Cap nhat lai thong tin giao dich
        transaction.setType(request.getType());
        transaction.setAmount(request.getAmount());
        transaction.setNote(request.getNote());
        transaction.setTransactionDate(
                request.getTransactionDate() != null ? request.getTransactionDate() : transaction.getTransactionDate());
        transaction.setAccount(effectiveNewAccount);
        transaction.setCategory(newCategory);

        Transaction saved = transactionRepository.save(transaction);
        return TransactionResponse.fromEntity(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Transaction transaction = findEntityById(id);

        // Hoan tac tac dong cua giao dich len so du truoc khi xoa
        Account account = transaction.getAccount();
        reverseBalanceChange(account, transaction.getType(), transaction.getAmount());
        accountRepository.save(account);

        transactionRepository.delete(transaction);
    }

    // ===== Cac phuong thuc ho tro =====

    /** Ap dung tac dong cua mot giao dich len so du: THU thi cong, CHI thi tru. */
    private void applyBalanceChange(Account account, TransactionType type, BigDecimal amount) {
        if (type == TransactionType.INCOME) {
            account.setBalance(account.getBalance().add(amount));
        } else {
            account.setBalance(account.getBalance().subtract(amount));
        }
    }

    /** Hoan tac tac dong cua mot giao dich len so du: nguoc lai voi applyBalanceChange. */
    private void reverseBalanceChange(Account account, TransactionType type, BigDecimal amount) {
        if (type == TransactionType.INCOME) {
            account.setBalance(account.getBalance().subtract(amount));
        } else {
            account.setBalance(account.getBalance().add(amount));
        }
    }

    /** Dam bao danh muc duoc chon dung loai (THU/CHI) voi giao dich. */
    private void validateCategoryMatchesType(Category category, TransactionType type) {
        if (category.getType() != type) {
            throw new BusinessException(
                    "Danh muc '" + category.getName() + "' khong phu hop voi loai giao dich " + type);
        }
    }

    private Transaction findEntityById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay giao dich voi id = " + id));
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay nguon tien voi id = " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay danh muc voi id = " + id));
    }
}
