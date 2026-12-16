
package com.expenseanalyzer.backend;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(
    origins = "http://127.0.0.1:5500",
    allowCredentials = "true"
)
public class AIController {

    private final GeminiService geminiService;
    private final ExpenseRepository expenseRepository;

    public AIController(
            GeminiService geminiService,
            ExpenseRepository expenseRepository) {
        this.geminiService = geminiService;
        this.expenseRepository = expenseRepository;
    }

    @GetMapping("/analyze")
    public ResponseEntity<String> analyzeSpending(HttpSession session) {

        Object userIdObject = session.getAttribute("userId");

        if (!(userIdObject instanceof Long userId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in to analyze your spending.");
        }

        var expenses = expenseRepository.findByUserId(userId);

        if (expenses == null || expenses.isEmpty()) {
            return ResponseEntity.ok(
                    "Add some expenses first so AI can analyze your spending."
            );
        }

        StringBuilder expenseData = new StringBuilder();

        for (Expense expense : expenses) {
            expenseData.append("Amount: ₹")
                    .append(expense.getAmount())
                    .append(", Category: ")
                    .append(expense.getCategory())
                    .append(", Date: ")
                    .append(expense.getDate())
                    .append(", Description: ")
                    .append(expense.getDescription())
                    .append("\n");
        }

        try {
            String insights = geminiService.analyzeSpending(
                    expenseData.toString()
            );

            return ResponseEntity.ok(insights);

        } catch (Exception e) {
            // Keep detailed exception information in the backend terminal.
            System.err.println("AI spending analysis failed: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("AI analysis failed. Please try again later.");
        }
    }
}
