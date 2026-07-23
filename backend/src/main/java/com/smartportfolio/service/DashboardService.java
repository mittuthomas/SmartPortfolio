package com.smartportfolio.service;

import com.smartportfolio.dto.response.AssetResponse;
import com.smartportfolio.dto.response.DashboardResponse;
import com.smartportfolio.dto.response.PortfolioResponse;
import com.smartportfolio.dto.response.TransactionResponse;
import com.smartportfolio.exception.ResourceNotFoundException;
import com.smartportfolio.model.Asset;
import com.smartportfolio.model.Portfolio;
import com.smartportfolio.model.User;
import com.smartportfolio.repository.PortfolioRepository;
import com.smartportfolio.repository.TransactionRepository;
import com.smartportfolio.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final TransactionRepository transactionRepository;
    private final PortfolioService portfolioService;
    private final TransactionService transactionService;

    public DashboardService(UserRepository userRepository, PortfolioRepository portfolioRepository,
                            TransactionRepository transactionRepository,
                            PortfolioService portfolioService, TransactionService transactionService) {
        this.userRepository = userRepository;
        this.portfolioRepository = portfolioRepository;
        this.transactionRepository = transactionRepository;
        this.portfolioService = portfolioService;
        this.transactionService = transactionService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        List<Portfolio> portfolios = portfolioRepository.findByUserId(user.getId());
        List<PortfolioResponse> portfolioResponses = portfolios.stream()
                .map(p -> portfolioService.toResponse(p, true))
                .collect(Collectors.toList());

        // Aggregate totals
        BigDecimal totalValue = portfolioResponses.stream()
                .map(PortfolioResponse::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCost = portfolioResponses.stream()
                .map(PortfolioResponse::getTotalCostBasis)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalUnrealizedPnL = totalValue.subtract(totalCost);

        BigDecimal totalUnrealizedPnLPercent = totalCost.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : totalUnrealizedPnL.divide(totalCost, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

        BigDecimal totalDividends = portfolioResponses.stream()
                .map(PortfolioResponse::getTotalDividends)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal overallReturn = totalCost.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : totalUnrealizedPnL.add(totalDividends)
                        .divide(totalCost, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

        // Flat list of all assets
        List<AssetResponse> allAssets = portfolioResponses.stream()
                .filter(p -> p.getAssets() != null)
                .flatMap(p -> p.getAssets().stream())
                .collect(Collectors.toList());

        // Allocation by asset type
        Map<String, BigDecimal> allocationByAssetType = new LinkedHashMap<>();
        if (totalValue.compareTo(BigDecimal.ZERO) > 0) {
            allAssets.stream()
                    .collect(Collectors.groupingBy(
                            a -> a.getType().name(),
                            Collectors.reducing(BigDecimal.ZERO, AssetResponse::getCurrentValue, BigDecimal::add)
                    ))
                    .forEach((type, val) -> allocationByAssetType.put(type,
                            val.divide(totalValue, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))));
        }

        // Allocation by portfolio
        Map<String, BigDecimal> allocationByPortfolio = new LinkedHashMap<>();
        if (totalValue.compareTo(BigDecimal.ZERO) > 0) {
            portfolioResponses.forEach(p -> allocationByPortfolio.put(p.getName(),
                    p.getTotalValue().divide(totalValue, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100))));
        }

        // Top gainers / losers by P&L %
        List<AssetResponse> sortedByPnL = allAssets.stream()
                .sorted(Comparator.comparing(AssetResponse::getUnrealizedPnLPercent).reversed())
                .collect(Collectors.toList());

        List<AssetResponse> topGainers = sortedByPnL.stream().limit(5).collect(Collectors.toList());
        List<AssetResponse> topLosers = sortedByPnL.stream()
                .sorted(Comparator.comparing(AssetResponse::getUnrealizedPnLPercent))
                .limit(5)
                .collect(Collectors.toList());

        // Recent transactions (last 10 across all portfolios)
        List<TransactionResponse> recentTransactions = transactionRepository
                .findAllByUserIdOrderByDateDesc(user.getId())
                .stream()
                .limit(10)
                .map(transactionService::toResponse)
                .collect(Collectors.toList());

        int totalAssets = allAssets.size();

        return DashboardResponse.builder()
                .totalPortfolioValue(totalValue)
                .totalCostBasis(totalCost)
                .totalUnrealizedPnL(totalUnrealizedPnL)
                .totalUnrealizedPnLPercent(totalUnrealizedPnLPercent)
                .totalDividends(totalDividends)
                .overallReturn(overallReturn)
                .totalPortfolios(portfolios.size())
                .totalAssets(totalAssets)
                .allocationByAssetType(allocationByAssetType)
                .allocationByPortfolio(allocationByPortfolio)
                .topGainers(topGainers)
                .topLosers(topLosers)
                .recentTransactions(recentTransactions)
                .portfolios(portfolioResponses)
                .build();
    }
}
