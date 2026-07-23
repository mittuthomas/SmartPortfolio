package com.smartportfolio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "assets")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String symbol;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetType type;

    @Column(precision = 19, scale = 8, nullable = false)
    @Positive
    private BigDecimal quantity;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal averageBuyPrice;

    @Column(precision = 19, scale = 4)
    private BigDecimal currentPrice;

    @Column(precision = 19, scale = 4)
    private BigDecimal targetAllocation;

    @Column(length = 10)
    private String currency;

    @Column(length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    private Portfolio portfolio;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Asset() {}

    // Builder
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String symbol, name, currency, notes;
        private AssetType type;
        private BigDecimal quantity, averageBuyPrice, currentPrice, targetAllocation;
        private Portfolio portfolio;
        public Builder symbol(String v)             { this.symbol = v; return this; }
        public Builder name(String v)               { this.name = v; return this; }
        public Builder type(AssetType v)            { this.type = v; return this; }
        public Builder quantity(BigDecimal v)       { this.quantity = v; return this; }
        public Builder averageBuyPrice(BigDecimal v){ this.averageBuyPrice = v; return this; }
        public Builder currentPrice(BigDecimal v)   { this.currentPrice = v; return this; }
        public Builder targetAllocation(BigDecimal v){ this.targetAllocation = v; return this; }
        public Builder currency(String v)           { this.currency = v; return this; }
        public Builder notes(String v)              { this.notes = v; return this; }
        public Builder portfolio(Portfolio v)       { this.portfolio = v; return this; }
        public Asset build() {
            Asset a = new Asset();
            a.symbol=symbol; a.name=name; a.type=type; a.quantity=quantity;
            a.averageBuyPrice=averageBuyPrice; a.currentPrice=currentPrice;
            a.targetAllocation=targetAllocation; a.currency=currency;
            a.notes=notes; a.portfolio=portfolio;
            return a;
        }
    }

    // Derived helpers
    public BigDecimal getCurrentValue() {
        if (currentPrice == null || quantity == null) return BigDecimal.ZERO;
        return currentPrice.multiply(quantity);
    }
    public BigDecimal getCostBasis() {
        if (averageBuyPrice == null || quantity == null) return BigDecimal.ZERO;
        return averageBuyPrice.multiply(quantity);
    }
    public BigDecimal getUnrealizedPnL() {
        return getCurrentValue().subtract(getCostBasis());
    }
    public BigDecimal getUnrealizedPnLPercent() {
        BigDecimal cost = getCostBasis();
        if (cost.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return getUnrealizedPnL().divide(cost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
    }

    // Getters & Setters
    public Long getId()                              { return id; }
    public void setId(Long id)                       { this.id = id; }
    public String getSymbol()                        { return symbol; }
    public void setSymbol(String symbol)             { this.symbol = symbol; }
    public String getName()                          { return name; }
    public void setName(String name)                 { this.name = name; }
    public AssetType getType()                       { return type; }
    public void setType(AssetType type)              { this.type = type; }
    public BigDecimal getQuantity()                  { return quantity; }
    public void setQuantity(BigDecimal quantity)     { this.quantity = quantity; }
    public BigDecimal getAverageBuyPrice()           { return averageBuyPrice; }
    public void setAverageBuyPrice(BigDecimal v)     { this.averageBuyPrice = v; }
    public BigDecimal getCurrentPrice()              { return currentPrice; }
    public void setCurrentPrice(BigDecimal v)        { this.currentPrice = v; }
    public BigDecimal getTargetAllocation()          { return targetAllocation; }
    public void setTargetAllocation(BigDecimal v)    { this.targetAllocation = v; }
    public String getCurrency()                      { return currency; }
    public void setCurrency(String currency)         { this.currency = currency; }
    public String getNotes()                         { return notes; }
    public void setNotes(String notes)               { this.notes = notes; }
    public Portfolio getPortfolio()                  { return portfolio; }
    public void setPortfolio(Portfolio portfolio)    { this.portfolio = portfolio; }
    public LocalDateTime getCreatedAt()              { return createdAt; }
    public LocalDateTime getUpdatedAt()              { return updatedAt; }

    public enum AssetType { STOCK, CRYPTO, ETF, BOND, MUTUAL_FUND, REAL_ESTATE, CASH, COMMODITY, OTHER }
}
