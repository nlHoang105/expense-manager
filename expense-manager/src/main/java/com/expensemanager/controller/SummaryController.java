package com.expensemanager.controller;

import com.expensemanager.dto.SummaryResponse;
import com.expensemanager.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Cung cap goc nhin tong quan tai chinh: tong so du tat ca nguon tien,
 * tong thu/chi, va chi tieu nhom theo danh muc trong mot khoang thoi gian.
 *
 *   GET /api/summary                          -> tu dau den cuoi thang hien tai
 *   GET /api/summary?from=2026-01-01&to=2026-01-31  -> tuy chinh khoang thoi gian
 */
@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;

    @GetMapping
    public ResponseEntity<SummaryResponse> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        // Mac dinh: thang hien tai, neu nguoi dung khong truyen khoang thoi gian
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().with(TemporalAdjusters.firstDayOfMonth());
        LocalDate effectiveTo = to != null ? to : LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());

        return ResponseEntity.ok(summaryService.getSummary(effectiveFrom, effectiveTo));
    }
}
