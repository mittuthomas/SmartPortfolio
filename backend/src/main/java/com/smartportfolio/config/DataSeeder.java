package com.smartportfolio.config;

import com.smartportfolio.model.*;
import com.smartportfolio.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Seeds demo data on startup so the app is ready to explore immediately.
 * Only runs if no users exist yet.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final AssetRepository assetRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PortfolioRepository portfolioRepository,
                      AssetRepository assetRepository, TransactionRepository transactionRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.portfolioRepository = portfolioRepository;
        this.assetRepository = assetRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        // ── Demo user ─────────────────────────────────────────────────────────
        User user = userRepository.save(User.builder()
                .name("Alex Morgan")
                .email("demo@smartportfolio.com")
                .password(passwordEncoder.encode("demo1234"))
                .role(User.Role.USER)
                .build());

        // ── Growth Portfolio ──────────────────────────────────────────────────
        Portfolio growth = portfolioRepository.save(Portfolio.builder()
                .name("Growth Portfolio")
                .description("High-growth tech and crypto assets")
                .type(Portfolio.PortfolioType.GROWTH)
                .initialInvestment(new BigDecimal("50000"))
                .user(user)
                .build());

        assetRepository.save(Asset.builder()
                .symbol("AAPL").name("Apple Inc.").type(Asset.AssetType.STOCK)
                .quantity(new BigDecimal("50")).averageBuyPrice(new BigDecimal("150.00"))
                .currentPrice(new BigDecimal("189.50")).currency("USD")
                .targetAllocation(new BigDecimal("25")).portfolio(growth).build());

        assetRepository.save(Asset.builder()
                .symbol("MSFT").name("Microsoft Corp.").type(Asset.AssetType.STOCK)
                .quantity(new BigDecimal("30")).averageBuyPrice(new BigDecimal("280.00"))
                .currentPrice(new BigDecimal("415.20")).currency("USD")
                .targetAllocation(new BigDecimal("20")).portfolio(growth).build());

        assetRepository.save(Asset.builder()
                .symbol("BTC").name("Bitcoin").type(Asset.AssetType.CRYPTO)
                .quantity(new BigDecimal("0.5")).averageBuyPrice(new BigDecimal("35000.00"))
                .currentPrice(new BigDecimal("67500.00")).currency("USD")
                .targetAllocation(new BigDecimal("20")).portfolio(growth).build());

        assetRepository.save(Asset.builder()
                .symbol("ETH").name("Ethereum").type(Asset.AssetType.CRYPTO)
                .quantity(new BigDecimal("4")).averageBuyPrice(new BigDecimal("1800.00"))
                .currentPrice(new BigDecimal("3200.00")).currency("USD")
                .targetAllocation(new BigDecimal("15")).portfolio(growth).build());

        assetRepository.save(Asset.builder()
                .symbol("QQQ").name("Invesco QQQ ETF").type(Asset.AssetType.ETF)
                .quantity(new BigDecimal("20")).averageBuyPrice(new BigDecimal("340.00"))
                .currentPrice(new BigDecimal("445.80")).currency("USD")
                .targetAllocation(new BigDecimal("20")).portfolio(growth).build());

        // ── Retirement Portfolio ──────────────────────────────────────────────
        Portfolio retirement = portfolioRepository.save(Portfolio.builder()
                .name("Retirement Fund")
                .description("Conservative long-term retirement savings")
                .type(Portfolio.PortfolioType.RETIREMENT)
                .initialInvestment(new BigDecimal("100000"))
                .user(user)
                .build());

        assetRepository.save(Asset.builder()
                .symbol("VTI").name("Vanguard Total Stock Market ETF").type(Asset.AssetType.ETF)
                .quantity(new BigDecimal("100")).averageBuyPrice(new BigDecimal("200.00"))
                .currentPrice(new BigDecimal("240.50")).currency("USD")
                .targetAllocation(new BigDecimal("40")).portfolio(retirement).build());

        assetRepository.save(Asset.builder()
                .symbol("BND").name("Vanguard Total Bond Market ETF").type(Asset.AssetType.BOND)
                .quantity(new BigDecimal("150")).averageBuyPrice(new BigDecimal("75.00"))
                .currentPrice(new BigDecimal("72.30")).currency("USD")
                .targetAllocation(new BigDecimal("30")).portfolio(retirement).build());

        assetRepository.save(Asset.builder()
                .symbol("VXUS").name("Vanguard Total Intl Stock ETF").type(Asset.AssetType.ETF)
                .quantity(new BigDecimal("80")).averageBuyPrice(new BigDecimal("55.00"))
                .currentPrice(new BigDecimal("61.20")).currency("USD")
                .targetAllocation(new BigDecimal("20")).portfolio(retirement).build());

        assetRepository.save(Asset.builder()
                .symbol("CASH").name("Cash & Money Market").type(Asset.AssetType.CASH)
                .quantity(new BigDecimal("5000")).averageBuyPrice(new BigDecimal("1.00"))
                .currentPrice(new BigDecimal("1.00")).currency("USD")
                .targetAllocation(new BigDecimal("10")).portfolio(retirement).build());

        // ── Transactions ──────────────────────────────────────────────────────
        transactionRepository.save(Transaction.builder()
                .type(Transaction.TransactionType.BUY).assetSymbol("AAPL")
                .quantity(new BigDecimal("50")).price(new BigDecimal("150.00"))
                .fees(new BigDecimal("4.99")).transactionDate(LocalDate.of(2023, 3, 15))
                .notes("Initial AAPL position").portfolio(growth).build());

        transactionRepository.save(Transaction.builder()
                .type(Transaction.TransactionType.BUY).assetSymbol("MSFT")
                .quantity(new BigDecimal("30")).price(new BigDecimal("280.00"))
                .fees(new BigDecimal("4.99")).transactionDate(LocalDate.of(2023, 4, 10))
                .notes("Added MSFT").portfolio(growth).build());

        transactionRepository.save(Transaction.builder()
                .type(Transaction.TransactionType.BUY).assetSymbol("BTC")
                .quantity(new BigDecimal("0.5")).price(new BigDecimal("35000.00"))
                .fees(new BigDecimal("25.00")).transactionDate(LocalDate.of(2023, 6, 20))
                .notes("BTC accumulation").portfolio(growth).build());

        transactionRepository.save(Transaction.builder()
                .type(Transaction.TransactionType.DIVIDEND).assetSymbol("AAPL")
                .quantity(BigDecimal.ZERO).price(new BigDecimal("0.24"))
                .fees(BigDecimal.ZERO).transactionDate(LocalDate.of(2024, 2, 15))
                .notes("Q1 dividend").portfolio(growth).build());

        transactionRepository.save(Transaction.builder()
                .type(Transaction.TransactionType.BUY).assetSymbol("VTI")
                .quantity(new BigDecimal("100")).price(new BigDecimal("200.00"))
                .fees(new BigDecimal("0")).transactionDate(LocalDate.of(2023, 1, 5))
                .notes("VTI index fund").portfolio(retirement).build());

        transactionRepository.save(Transaction.builder()
                .type(Transaction.TransactionType.BUY).assetSymbol("BND")
                .quantity(new BigDecimal("150")).price(new BigDecimal("75.00"))
                .fees(new BigDecimal("0")).transactionDate(LocalDate.of(2023, 1, 5))
                .notes("Bond allocation").portfolio(retirement).build());
    }
}
