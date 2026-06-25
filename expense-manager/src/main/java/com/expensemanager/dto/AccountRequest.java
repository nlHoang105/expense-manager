package com.expensemanager.dto;

import com.expensemanager.entity.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Du lieu nguoi dung gui len khi tao/sua mot nguon tien.
 */
@Data
public class AccountRequest {

    @NotBlank(message = "Ten nguon tien khong duoc de trong")
    private String name;

    @NotNull(message = "Loai nguon tien khong duoc de trong (CASH, BANK, hoac E_WALLET)")
    private AccountType type;

    // So du ban dau, mac dinh la 0 neu khong truyen
    private BigDecimal initialBalance;

}
