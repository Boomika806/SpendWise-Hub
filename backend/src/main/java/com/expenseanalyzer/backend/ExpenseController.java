package com.expenseanalyzer.backend;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@CrossOrigin(
    origins = "http://127.0.0.1:5500", 
    allowCredentials = "true" 
) 
@RequestMapping("/api/expenses") 
public class ExpenseController { 
 
    private final ExpenseRepository expenseRepository; 
    private final UserRepository userRepository; 
 
    public ExpenseController( 
            ExpenseRepository expenseRepository, 
            UserRepository userRepository) { 
 
        this.expenseRepository = expenseRepository; 
        this.userRepository = userRepository; 
    } 
 
 
    // =============================== 
    // ADD EXPENSE 
    // =============================== 
 
    @PostMapping 
    public ResponseEntity<?> addExpense( 
            @RequestBody Expense expense, 
            HttpSession session) { 
 
        Object userIdObject = 
                session.getAttribute("userId"); 
 
        if (userIdObject == null) { 
            return ResponseEntity.status(401) 
                    .body("Please login first."); 
        } 
 
        Long userId = (Long) userIdObject; 
 
        User user = 
                userRepository.findById(userId) 
                        .orElse(null); 
 
        if (user == null) { 
            return ResponseEntity.status(401) 
                    .body("User not found."); 
        } 
 
        expense.setUser(user); 
 
        Expense savedExpense = 
                expenseRepository.save(expense); 
 
        return ResponseEntity.ok(savedExpense); 
    } 
 
 
    // =============================== 
    // GET USER EXPENSES 
    // =============================== 
 
    @GetMapping 
    public ResponseEntity<?> getExpenses( 
            HttpSession session) { 
 
        Object userIdObject = 
                session.getAttribute("userId"); 
 
        if (userIdObject == null) { 
            return ResponseEntity.status(401) 
                    .body("Please login first."); 
        } 
 
        Long userId = (Long) userIdObject; 
 
        List<Expense> expenses = 
                expenseRepository.findByUserId(userId); 
 
        return ResponseEntity.ok(expenses); 
    } 
 
 
    // =============================== 
    // DELETE USER EXPENSE 
    // =============================== 
 
    @DeleteMapping("/{id}") 
    public ResponseEntity<?> deleteExpense( 
            @PathVariable Long id, 
            HttpSession session) { 
 
        Object userIdObject = 
                session.getAttribute("userId"); 
 
        if (userIdObject == null) { 
            return ResponseEntity.status(401) 
                    .body("Please login first."); 
        } 
 
        Long userId = (Long) userIdObject; 
 
        var expense = 
                expenseRepository 
                        .findByIdAndUserId(id, userId) 
                        .orElse(null); 
 
        if (expense == null) { 
            return ResponseEntity.status(404) 
                    .body("Expense not found."); 
        } 
 
        expenseRepository.delete(expense); 
 
        return ResponseEntity.ok( 
                "Expense deleted successfully." 
        ); 
    } 
} 
  