package com.expensemanager.service;

import com.expensemanager.dto.SummaryResponse;

import java.time.LocalDate;

public interface SummaryService {

    SummaryResponse getSummary(LocalDate from, LocalDate to);

}
