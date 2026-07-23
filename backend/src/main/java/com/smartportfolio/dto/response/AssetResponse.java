package com.smartportfolio.dto.response;

import com.smartportfolio.model.Asset;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AssetResponse {
    private Long id;
    private String symbol, name, currency, notes;
    private Asset.AssetType type;
    private BigDecimal quantity, averageBuyPrice, currentPrice, currentValue;
    private BigDecimal costBasis, unrealizedPnL, unrealizedPnLPercent;
    private BigDecimal targetAllocation, currentAllocation;
    private Long portfolioId;
    private LocalDateTime createdAt, updatedAt;

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final AssetResponse r = new AssetResponse();
        public Builder id(Long v)                       { r.id=v; return this; }
        public Builder symbol(String v)                 { r.symbol=v; return this; }
        public Builder name(String v)                   { r.name=v; return this; }
        public Builder type(Asset.AssetType v)          { r.type=v; return this; }
        public Builder quantity(BigDecimal v)           { r.quantity=v; return this; }
        public Builder averageBuyPrice(BigDecimal v)    { r.averageBuyPrice=v; return this; }
        public Builder currentPrice(BigDecimal v)       { r.currentPrice=v; return this; }
        public Builder currentValue(BigDecimal v)       { r.currentValue=v; return this; }
        public Builder costBasis(BigDecimal v)          { r.costBasis=v; return this; }
        public Builder unrealizedPnL(BigDecimal v)      { r.unrealizedPnL=v; return this; }
        public Builder unrealizedPnLPercent(BigDecimal v){ r.unrealizedPnLPercent=v; return this; }
        public Builder targetAllocation(BigDecimal v)   { r.targetAllocation=v; return this; }
        public Builder currentAllocation(BigDecimal v)  { r.currentAllocation=v; return this; }
        public Builder currency(String v)               { r.currency=v; return this; }
        public Builder notes(String v)                  { r.notes=v; return this; }
        public Builder portfolioId(Long v)              { r.portfolioId=v; return this; }
        public Builder createdAt(LocalDateTime v)       { r.createdAt=v; return this; }
        public Builder updatedAt(LocalDateTime v)       { r.updatedAt=v; return this; }
        public AssetResponse build()                    { return r; }
    }

    public Long getId()                         { return id; }
    public String getSymbol()                   { return symbol; }
    public String getName()                     { return name; }
    public Asset.AssetType getType()            { return type; }
    public BigDecimal getQuantity()             { return quantity; }
    public BigDecimal getAverageBuyPrice()      { return averageBuyPrice; }
    public BigDecimal getCurrentPrice()         { return currentPrice; }
    public BigDecimal getCurrentValue()         { return currentValue; }
    public BigDecimal getCostBasis()            { return costBasis; }
    public BigDecimal getUnrealizedPnL()        { return unrealizedPnL; }
    public BigDecimal getUnrealizedPnLPercent() { return unrealizedPnLPercent; }
    public BigDecimal getTargetAllocation()     { return targetAllocation; }
    public BigDecimal getCurrentAllocation()    { return currentAllocation; }
    public String getCurrency()                 { return currency; }
    public String getNotes()                    { return notes; }
    public Long getPortfolioId()                { return portfolioId; }
    public LocalDateTime getCreatedAt()         { return createdAt; }
    public LocalDateTime getUpdatedAt()         { return updatedAt; }
}
