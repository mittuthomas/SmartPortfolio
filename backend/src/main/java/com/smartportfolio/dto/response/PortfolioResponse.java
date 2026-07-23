package com.smartportfolio.dto.response;

import com.smartportfolio.model.Portfolio;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PortfolioResponse {
    private Long id;
    private String name, description;
    private Portfolio.PortfolioType type;
    private BigDecimal initialInvestment, totalValue, totalCostBasis;
    private BigDecimal totalUnrealizedPnL, totalUnrealizedPnLPercent;
    private BigDecimal totalRealizedPnL, totalDividends, overallReturn;
    private int assetCount;
    private List<AssetResponse> assets;
    private LocalDateTime createdAt, updatedAt;

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final PortfolioResponse r = new PortfolioResponse();
        public Builder id(Long v)                          { r.id=v; return this; }
        public Builder name(String v)                      { r.name=v; return this; }
        public Builder description(String v)               { r.description=v; return this; }
        public Builder type(Portfolio.PortfolioType v)     { r.type=v; return this; }
        public Builder initialInvestment(BigDecimal v)     { r.initialInvestment=v; return this; }
        public Builder totalValue(BigDecimal v)            { r.totalValue=v; return this; }
        public Builder totalCostBasis(BigDecimal v)        { r.totalCostBasis=v; return this; }
        public Builder totalUnrealizedPnL(BigDecimal v)    { r.totalUnrealizedPnL=v; return this; }
        public Builder totalUnrealizedPnLPercent(BigDecimal v){ r.totalUnrealizedPnLPercent=v; return this; }
        public Builder totalRealizedPnL(BigDecimal v)      { r.totalRealizedPnL=v; return this; }
        public Builder totalDividends(BigDecimal v)        { r.totalDividends=v; return this; }
        public Builder overallReturn(BigDecimal v)         { r.overallReturn=v; return this; }
        public Builder assetCount(int v)                   { r.assetCount=v; return this; }
        public Builder assets(List<AssetResponse> v)       { r.assets=v; return this; }
        public Builder createdAt(LocalDateTime v)          { r.createdAt=v; return this; }
        public Builder updatedAt(LocalDateTime v)          { r.updatedAt=v; return this; }
        public PortfolioResponse build()                   { return r; }
    }

    public Long getId()                              { return id; }
    public String getName()                          { return name; }
    public String getDescription()                   { return description; }
    public Portfolio.PortfolioType getType()         { return type; }
    public BigDecimal getInitialInvestment()         { return initialInvestment; }
    public BigDecimal getTotalValue()                { return totalValue; }
    public BigDecimal getTotalCostBasis()            { return totalCostBasis; }
    public BigDecimal getTotalUnrealizedPnL()        { return totalUnrealizedPnL; }
    public BigDecimal getTotalUnrealizedPnLPercent() { return totalUnrealizedPnLPercent; }
    public BigDecimal getTotalRealizedPnL()          { return totalRealizedPnL; }
    public BigDecimal getTotalDividends()            { return totalDividends; }
    public BigDecimal getOverallReturn()             { return overallReturn; }
    public int getAssetCount()                       { return assetCount; }
    public List<AssetResponse> getAssets()           { return assets; }
    public LocalDateTime getCreatedAt()              { return createdAt; }
    public LocalDateTime getUpdatedAt()              { return updatedAt; }
}
