package com.smartportfolio.repository;

import com.smartportfolio.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByPortfolioIdOrderByTransactionDateDesc(Long portfolioId);

    Optional<Transaction> findByIdAndPortfolioId(Long id, Long portfolioId);

    @Query("SELECT t FROM Transaction t WHERE t.portfolio.user.id = :userId ORDER BY t.transactionDate DESC")
    List<Transaction> findAllByUserIdOrderByDateDesc(@Param("userId") Long userId);

    @Query("SELECT t FROM Transaction t WHERE t.portfolio.id = :portfolioId " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.transactionDate DESC")
    List<Transaction> findByPortfolioIdAndDateRange(
            @Param("portfolioId") Long portfolioId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT t FROM Transaction t WHERE t.portfolio.id = :portfolioId " +
           "AND t.assetSymbol = :symbol ORDER BY t.transactionDate ASC")
    List<Transaction> findByPortfolioIdAndSymbol(
            @Param("portfolioId") Long portfolioId,
            @Param("symbol") String symbol);

    @Query("SELECT SUM(t.totalAmount) FROM Transaction t WHERE t.portfolio.id = :portfolioId " +
           "AND t.type = 'DIVIDEND'")
    java.math.BigDecimal sumDividendsByPortfolioId(@Param("portfolioId") Long portfolioId);
}
