package com.smartportfolio.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardResponse {
    private BigDecimal totalPortfolioValue, totalCostBasis;
    private BigDecimal totalUnrealizedPnL, totalUnrealizedPnLPercent;
    private BigDecimal totalDividends, overallReturn;
    private int totalPortfolios, totalAssets;
    private Map<String, BigDecimal> allocationByAssetType;
    private Map<String, BigDecimal> allocationByPortfolio;
    private List<AssetResponse> topGainers, topLosers;
    private List<TransactionResponse> recentTransactions;
    private List<PortfolioResponse> portfolios;

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final DashboardResponse r = new DashboardResponse();
        public Builder totalPortfolioValue(BigDecimal v)       { r.totalPortfolioValue=v; return this; }
        public Builder totalCostBasis(BigDecimal v)            { r.totalCostBasis=v; return this; }
        public Builder totalUnrealizedPnL(BigDecimal v)        { r.totalUnrealizedPnL=v; return this; }
        public Builder totalUnrealizedPnLPercent(BigDecimal v) { r.totalUnrealizedPnLPercent=v; return this; }
        public Builder totalDividends(BigDecimal v)            { r.totalDividends=v; return this; }
        public Builder overallReturn(BigDecimal v)             { r.overallReturn=v; return this; }
        public Builder totalPortfolios(int v)                  { r.totalPortfolios=v; return this; }
        public Builder totalAssets(int v)                      { r.totalAssets=v; return this; }
        public Builder allocationByAssetType(Map<String, BigDecimal> v) { r.allocationByAssetType=v; return this; }
        public Builder allocationByPortfolio(Map<String, BigDecimal> v) { r.allocationByPortfolio=v; return this; }
        public Builder topGainers(List<AssetResponse> v)      { r.topGainers=v; return this; }
        public Builder topLosers(List<AssetResponse> v)       { r.topLosers=v; return this; }
        public Builder recentTransactions(List<TransactionResponse> v) { r.recentTransactions=v; return this; }
        public Builder portfolios(List<PortfolioResponse> v)  { r.portfolios=v; return this; }
        public DashboardResponse build()                       { return r; }
    }

    public BigDecimal getTotalPortfolioValue()          { return totalPortfolioValue; }
    public BigDecimal getTotalCostBasis()               { return totalCostBasis; }
    public BigDecimal getTotalUnrealizedPnL()           { return totalUnrealizedPnL; }
    public BigDecimal getTotalUnrealizedPnLPercent()    { return totalUnrealizedPnLPercent; }
    public BigDecimal getTotalDividends()               { return totalDividends; }
    public BigDecimal getOverallReturn()                { return overallReturn; }
    public int getTotalPortfolios()                     { return totalPortfolios; }
    public int getTotalAssets()                         { return totalAssets; }
    public Map<String, BigDecimal> getAllocationByAssetType() { return allocationByAssetType; }
    public Map<String, BigDecimal> getAllocationByPortfolio() { return allocationByPortfolio; }
    public List<AssetResponse> getTopGainers()          { return topGainers; }
    public List<AssetResponse> getTopLosers()           { return topLosers; }
    public List<TransactionResponse> getRecentTransactions() { return recentTransactions; }
    public List<PortfolioResponse> getPortfolios()      { return portfolios; }
}
