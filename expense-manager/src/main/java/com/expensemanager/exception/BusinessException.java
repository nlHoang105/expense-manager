package com.expensemanager.exception;

/**
 * Nem ra khi mot hanh dong vi pham logic nghiep vu,
 * vi du: ten nguon tien da ton tai, so du khong du de chi tieu.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
