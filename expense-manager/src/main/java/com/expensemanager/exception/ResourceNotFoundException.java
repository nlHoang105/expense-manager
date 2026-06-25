package com.expensemanager.exception;

/**
 * Nem ra khi khong tim thay Account, Category, hoac Transaction theo id.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
