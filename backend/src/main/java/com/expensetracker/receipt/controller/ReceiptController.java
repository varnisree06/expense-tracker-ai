package com.expensetracker.receipt.controller;

import com.expensetracker.common.response.ApiResponse;
import com.expensetracker.receipt.dto.ReceiptUploadResponse;
import com.expensetracker.receipt.service.ReceiptService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.expensetracker.receipt.dto.ReceiptExpenseResponse;

@RestController
@RequestMapping("/api/receipts")
@RequiredArgsConstructor
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping("/extract")
    public ApiResponse<ReceiptUploadResponse> extract(

            @RequestParam MultipartFile file)

            throws Exception {

        String text =
                receiptService.extractText(
                        file);

        return new ApiResponse<>(
                true,
                "Text extracted",
                new ReceiptUploadResponse(
                        text
                )
        );
    }

    @PostMapping("/save")
    public ApiResponse<ReceiptExpenseResponse> saveReceipt(

            @RequestParam MultipartFile file)

            throws Exception {

        return new ApiResponse<>(

                true,

                "Expense created from receipt",

                receiptService.createExpenseFromReceipt(
                        file
                )
        );
    }
}