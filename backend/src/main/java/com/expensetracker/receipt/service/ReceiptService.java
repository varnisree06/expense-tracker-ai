package com.expensetracker.receipt.service;

import com.expensetracker.ai.dto.ParsedExpenseResponse;
import com.expensetracker.ai.service.GeminiService;
import com.expensetracker.category.entity.Category;
import com.expensetracker.category.repository.CategoryRepository;
import com.expensetracker.expense.dto.CreateExpenseRequest;
import com.expensetracker.expense.dto.ExpenseResponse;
import com.expensetracker.expense.entity.PaymentMethod;
import com.expensetracker.expense.service.ExpenseService;
import com.expensetracker.receipt.dto.ReceiptExpenseResponse;
import lombok.RequiredArgsConstructor;
import net.sourceforge.tess4j.Tesseract;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Service
@RequiredArgsConstructor
public class ReceiptService {

    private final GeminiService geminiService;
    private final ExpenseService expenseService;
    private final CategoryRepository categoryRepository;

    public String extractText(
            MultipartFile file)
            throws Exception {

        String originalName =
                file.getOriginalFilename();

        String extension =
                originalName.substring(
                        originalName.lastIndexOf(".")
                );

        File tempFile =
                File.createTempFile(
                        "receipt",
                        extension
                );

        file.transferTo(tempFile);

        Tesseract tesseract =
                new Tesseract();

        tesseract.setDatapath(
                "tessdata"
        );

        tesseract.setLanguage("eng");

        String text =
                tesseract.doOCR(tempFile);

        tempFile.delete();

        return text;
    }

    public ReceiptExpenseResponse createExpenseFromReceipt(
            MultipartFile file)
            throws Exception {

        String extractedText =
                extractText(file);

        ParsedExpenseResponse parsed =
                geminiService.parseExpenseObject(
                        extractedText
                );

        Category category =
                categoryRepository
                        .findByNameIgnoreCase(
                                parsed.category()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Category not found: "
                                                + parsed.category()
                                )
                        );

        CreateExpenseRequest request =
                new CreateExpenseRequest(

                        parsed.amount(),

                        parsed.description(),

                        parsed.merchant(),

                        parsed.expenseDate(),

                        PaymentMethod.valueOf(
                                parsed.paymentMethod()
                        ),

                        category.getId()
                );

        ExpenseResponse expense =
                expenseService.create(
                        request
                );

        return new ReceiptExpenseResponse(
                extractedText,
                expense
        );
    }
}