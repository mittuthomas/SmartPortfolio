package com.smartportfolio.service;

import com.smartportfolio.dto.request.TransactionRequest;
import com.smartportfolio.dto.response.TransactionResponse;
import com.smartportfolio.exception.ResourceNotFoundException;
import com.smartportfolio.model.Portfolio;
import com.smartportfolio.model.Transaction;
import com.smartportfolio.model.User;
import com.smartportfolio.repository.PortfolioRepository;
import com.smartportfolio.repository.TransactionRepository;
import com.smartportfolio.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              PortfolioRepository portfolioRepository,
                              UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.portfolioRepository = portfolioRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByPortfolio(Long portfolioId, String email) {
        User user = getUser(email);
        getPortfolio(portfolioId, user.getId());
        return transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllUserTransactions(String email) {
        User user = getUser(email);
        return transactionRepository.findAllByUserIdOrderByDateDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(Long portfolioId, Long transactionId, String email) {
        User user = getUser(email);
        getPortfolio(portfolioId, user.getId());
        Transaction tx = transactionRepository.findByIdAndPortfolioId(transactionId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionId));
        return toResponse(tx);
    }

    @Transactional
    public TransactionResponse addTransaction(Long portfolioId, TransactionRequest request, String email) {
        User user = getUser(email);
        Portfolio portfolio = getPortfolio(portfolioId, user.getId());

        Transaction tx = Transaction.builder()
                .type(request.getType())
                .assetSymbol(request.getAssetSymbol().toUpperCase())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .fees(request.getFees())
                .transactionDate(request.getTransactionDate())
                .notes(request.getNotes())
                .portfolio(portfolio)
                .build();

        return toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public TransactionResponse updateTransaction(Long portfolioId, Long transactionId,
                                                  TransactionRequest request, String email) {
        User user = getUser(email);
        getPortfolio(portfolioId, user.getId());
        Transaction tx = transactionRepository.findByIdAndPortfolioId(transactionId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionId));

        tx.setType(request.getType());
        tx.setAssetSymbol(request.getAssetSymbol().toUpperCase());
        tx.setQuantity(request.getQuantity());
        tx.setPrice(request.getPrice());
        tx.setFees(request.getFees());
        tx.setTransactionDate(request.getTransactionDate());
        tx.setNotes(request.getNotes());

        return toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public void deleteTransaction(Long portfolioId, Long transactionId, String email) {
        User user = getUser(email);
        getPortfolio(portfolioId, user.getId());
        Transaction tx = transactionRepository.findByIdAndPortfolioId(transactionId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionId));
        transactionRepository.delete(tx);
    }

    // ── Mapping ────────────────────────────────────────────────────────────────

    public TransactionResponse toResponse(Transaction tx) {
        return TransactionResponse.builder()
                .id(tx.getId())
                .type(tx.getType())
                .assetSymbol(tx.getAssetSymbol())
                .quantity(tx.getQuantity())
                .price(tx.getPrice())
                .fees(tx.getFees())
                .totalAmount(tx.getTotalAmount())
                .transactionDate(tx.getTransactionDate())
                .notes(tx.getNotes())
                .portfolioId(tx.getPortfolio().getId())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private Portfolio getPortfolio(Long portfolioId, Long userId) {
        return portfolioRepository.findByIdAndUserId(portfolioId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found: " + portfolioId));
    }
}
