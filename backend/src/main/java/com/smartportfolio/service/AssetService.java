package com.smartportfolio.service;

import com.smartportfolio.dto.request.AssetRequest;
import com.smartportfolio.dto.response.AssetResponse;
import com.smartportfolio.exception.ResourceNotFoundException;
import com.smartportfolio.model.Asset;
import com.smartportfolio.model.Portfolio;
import com.smartportfolio.model.User;
import com.smartportfolio.repository.AssetRepository;
import com.smartportfolio.repository.PortfolioRepository;
import com.smartportfolio.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssetService {

    private final AssetRepository assetRepository;
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;
    private final PortfolioService portfolioService;

    public AssetService(AssetRepository assetRepository, PortfolioRepository portfolioRepository,
                        UserRepository userRepository, PortfolioService portfolioService) {
        this.assetRepository = assetRepository;
        this.portfolioRepository = portfolioRepository;
        this.userRepository = userRepository;
        this.portfolioService = portfolioService;
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> getAssetsByPortfolio(Long portfolioId, String email) {
        User user = getUser(email);
        Portfolio portfolio = getPortfolio(portfolioId, user.getId());

        BigDecimal totalValue = portfolio.getAssets().stream()
                .map(Asset::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return assetRepository.findByPortfolioId(portfolioId)
                .stream()
                .map(a -> portfolioService.toAssetResponse(a, totalValue))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AssetResponse getAsset(Long portfolioId, Long assetId, String email) {
        User user = getUser(email);
        getPortfolio(portfolioId, user.getId());
        Asset asset = assetRepository.findByIdAndPortfolioId(assetId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + assetId));

        BigDecimal totalValue = asset.getPortfolio().getAssets().stream()
                .map(Asset::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return portfolioService.toAssetResponse(asset, totalValue);
    }

    @Transactional
    public AssetResponse addAsset(Long portfolioId, AssetRequest request, String email) {
        User user = getUser(email);
        Portfolio portfolio = getPortfolio(portfolioId, user.getId());

        Asset asset = Asset.builder()
                .symbol(request.getSymbol().toUpperCase())
                .name(request.getName())
                .type(request.getType())
                .quantity(request.getQuantity())
                .averageBuyPrice(request.getAverageBuyPrice())
                .currentPrice(request.getCurrentPrice() != null
                        ? request.getCurrentPrice() : request.getAverageBuyPrice())
                .targetAllocation(request.getTargetAllocation())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .notes(request.getNotes())
                .portfolio(portfolio)
                .build();

        asset = assetRepository.save(asset);

        BigDecimal totalValue = portfolio.getAssets().stream()
                .map(Asset::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(asset.getCurrentValue());

        return portfolioService.toAssetResponse(asset, totalValue);
    }

    @Transactional
    public AssetResponse updateAsset(Long portfolioId, Long assetId, AssetRequest request, String email) {
        User user = getUser(email);
        getPortfolio(portfolioId, user.getId());
        Asset asset = assetRepository.findByIdAndPortfolioId(assetId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + assetId));

        asset.setSymbol(request.getSymbol().toUpperCase());
        asset.setName(request.getName());
        asset.setType(request.getType());
        asset.setQuantity(request.getQuantity());
        asset.setAverageBuyPrice(request.getAverageBuyPrice());
        if (request.getCurrentPrice() != null) asset.setCurrentPrice(request.getCurrentPrice());
        if (request.getTargetAllocation() != null) asset.setTargetAllocation(request.getTargetAllocation());
        if (request.getCurrency() != null) asset.setCurrency(request.getCurrency());
        if (request.getNotes() != null) asset.setNotes(request.getNotes());

        asset = assetRepository.save(asset);

        BigDecimal totalValue = asset.getPortfolio().getAssets().stream()
                .map(Asset::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return portfolioService.toAssetResponse(asset, totalValue);
    }

    @Transactional
    public AssetResponse updatePrice(Long portfolioId, Long assetId, BigDecimal newPrice, String email) {
        User user = getUser(email);
        getPortfolio(portfolioId, user.getId());
        Asset asset = assetRepository.findByIdAndPortfolioId(assetId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + assetId));

        asset.setCurrentPrice(newPrice);
        asset = assetRepository.save(asset);

        BigDecimal totalValue = asset.getPortfolio().getAssets().stream()
                .map(Asset::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return portfolioService.toAssetResponse(asset, totalValue);
    }

    @Transactional
    public void deleteAsset(Long portfolioId, Long assetId, String email) {
        User user = getUser(email);
        getPortfolio(portfolioId, user.getId());
        Asset asset = assetRepository.findByIdAndPortfolioId(assetId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + assetId));
        assetRepository.delete(asset);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private Portfolio getPortfolio(Long portfolioId, Long userId) {
        return portfolioRepository.findByIdAndUserId(portfolioId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found with id: " + portfolioId));
    }
}
