package com.smartportfolio.controller;

import com.smartportfolio.dto.request.TransactionRequest;
import com.smartportfolio.dto.response.TransactionResponse;
import com.smartportfolio.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portfolios/{portfolioId}/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) { this.transactionService = transactionService; }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAll(
            @PathVariable Long portfolioId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                transactionService.getTransactionsByPortfolio(portfolioId, userDetails.getUsername()));
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> getById(
            @PathVariable Long portfolioId,
            @PathVariable Long transactionId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                transactionService.getTransaction(portfolioId, transactionId, userDetails.getUsername()));
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            @PathVariable Long portfolioId,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.addTransaction(portfolioId, request, userDetails.getUsername()));
    }

    @PutMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> update(
            @PathVariable Long portfolioId,
            @PathVariable Long transactionId,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                transactionService.updateTransaction(portfolioId, transactionId, request, userDetails.getUsername()));
    }

    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long portfolioId,
            @PathVariable Long transactionId,
            @AuthenticationPrincipal UserDetails userDetails) {
        transactionService.deleteTransaction(portfolioId, transactionId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
