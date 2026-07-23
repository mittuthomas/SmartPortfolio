package com.smartportfolio.service;

import com.smartportfolio.dto.request.PortfolioRequest;
import com.smartportfolio.dto.response.AssetResponse;
import com.smartportfolio.dto.response.PortfolioResponse;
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
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public PortfolioService(PortfolioRepository portfolioRepository, UserRepository userRepository,
                            TransactionRepository transactionRepository) {
        this.portfolioRepository = portfolioRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<PortfolioResponse> getUserPortfolios(String email) {
        User user = getUser(email);
        return portfolioRepository.findByUserId(user.getId())
                .stream()
                .map(p -> toResponse(p, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PortfolioResponse getPortfolioById(Long id, String email) {
        User user = getUser(email);
        Portfolio portfolio = portfolioRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found with id: " + id));
        return toResponse(portfolio, true);
    }

    @Transactional
    public PortfolioResponse createPortfolio(PortfolioRequest request, String email) {
        User user = getUser(email);

        Portfolio portfolio = Portfolio.builder()
                .name(request.getName())
                .description(request.getDescription())
                .type(request.getType())
                .initialInvestment(request.getInitialInvestment() != null
                        ? request.getInitialInvestment() : BigDecimal.ZERO)
                .user(user)
                .build();

        return toResponse(portfolioRepository.save(portfolio), true);
    }

    @Transactional
    public PortfolioResponse updatePortfolio(Long id, PortfolioRequest request, String email) {
        User user = getUser(email);
        Portfolio portfolio = portfolioRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found with id: " + id));

        portfolio.setName(request.getName());
        portfolio.setDescription(request.getDescription());
        portfolio.setType(request.getType());
        if (request.getInitialInvestment() != null) {
            portfolio.setInitialInvestment(request.getInitialInvestment());
        }

        return toResponse(portfolioRepository.save(portfolio), true);
    }

    @Transactional
    public void deletePortfolio(Long id, String email) {
        User user = getUser(email);
        Portfolio portfolio = portfolioRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found with id: " + id));
        portfolioRepository.delete(portfolio);
    }

    // ── Mapping ────────────────────────────────────────────────────────────────

    public PortfolioResponse toResponse(Portfolio portfolio, boolean includeAssets) {
        List<Asset> assets = portfolio.getAssets();

        BigDecimal totalValue = assets.stream()
                .map(Asset::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCost = assets.stream()
                .map(Asset::getCostBasis)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalUnrealizedPnL = totalValue.subtract(totalCost);

        BigDecimal totalUnrealizedPnLPercent = totalCost.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : totalUnrealizedPnL.divide(totalCost, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

        BigDecimal dividends = transactionRepository.sumDividendsByPortfolioId(portfolio.getId());
        if (dividends == null) dividends = BigDecimal.ZERO;

        BigDecimal totalReturn = totalCost.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : totalUnrealizedPnL.add(dividends)
                        .divide(totalCost, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

        final BigDecimal finalTotalValue = totalValue;
        List<AssetResponse> assetResponses = null;
        if (includeAssets) {
            assetResponses = assets.stream()
                    .map(a -> toAssetResponse(a, finalTotalValue))
                    .collect(Collectors.toList());
        }

        return PortfolioResponse.builder()
                .id(portfolio.getId())
                .name(portfolio.getName())
                .description(portfolio.getDescription())
                .type(portfolio.getType())
                .initialInvestment(portfolio.getInitialInvestment())
                .totalValue(totalValue)
                .totalCostBasis(totalCost)
                .totalUnrealizedPnL(totalUnrealizedPnL)
                .totalUnrealizedPnLPercent(totalUnrealizedPnLPercent)
                .totalDividends(dividends)
                .overallReturn(totalReturn)
                .assetCount(assets.size())
                .assets(assetResponses)
                .createdAt(portfolio.getCreatedAt())
                .updatedAt(portfolio.getUpdatedAt())
                .build();
    }

    public AssetResponse toAssetResponse(Asset asset, BigDecimal portfolioTotalValue) {
        BigDecimal currentAlloc = BigDecimal.ZERO;
        if (portfolioTotalValue != null && portfolioTotalValue.compareTo(BigDecimal.ZERO) > 0) {
            currentAlloc = asset.getCurrentValue()
                    .divide(portfolioTotalValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
        return AssetResponse.builder()
                .id(asset.getId())
                .symbol(asset.getSymbol())
                .name(asset.getName())
                .type(asset.getType())
                .quantity(asset.getQuantity())
                .averageBuyPrice(asset.getAverageBuyPrice())
                .currentPrice(asset.getCurrentPrice())
                .currentValue(asset.getCurrentValue())
                .costBasis(asset.getCostBasis())
                .unrealizedPnL(asset.getUnrealizedPnL())
                .unrealizedPnLPercent(asset.getUnrealizedPnLPercent())
                .targetAllocation(asset.getTargetAllocation())
                .currentAllocation(currentAlloc)
                .currency(asset.getCurrency())
                .notes(asset.getNotes())
                .portfolioId(asset.getPortfolio().getId())
                .createdAt(asset.getCreatedAt())
                .updatedAt(asset.getUpdatedAt())
                .build();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
