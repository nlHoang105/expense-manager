package com.expensemanager.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Cau truc JSON tra ve khi co loi xay ra, dong nhat cho toan bo API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private List<String> details; // Danh sach loi chi tiet (dung cho loi validate nhieu truong)
}
