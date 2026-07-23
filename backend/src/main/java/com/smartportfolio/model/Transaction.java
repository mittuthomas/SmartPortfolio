package com.smartportfolio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private TransactionType type;

    @NotBlank
    @Column(nullable = false)
    private String assetSymbol;

    // Nullable — DIVIDEND/DEPOSIT/WITHDRAWAL may not carry a unit quantity
    @Column(precision = 19, scale = 8)
    private BigDecimal quantity;

    @Column(precision = 19, scale = 4, nullable = false)
    @NotNull
    private BigDecimal price;

    @Column(precision = 19, scale = 4)
    private BigDecimal fees;

    @Column(precision = 19, scale = 4)
    private BigDecimal totalAmount;

    @NotNull
    @Column(nullable = false)
    private LocalDate transactionDate;

    @Column(length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    private Portfolio portfolio;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public Transaction() {}

    // Builder
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private TransactionType type; private String assetSymbol, notes;
        private BigDecimal quantity, price, fees;
        private LocalDate transactionDate; private Portfolio portfolio;
        public Builder type(TransactionType v)       { this.type = v; return this; }
        public Builder assetSymbol(String v)         { this.assetSymbol = v; return this; }
        public Builder quantity(BigDecimal v)        { this.quantity = v; return this; }
        public Builder price(BigDecimal v)           { this.price = v; return this; }
        public Builder fees(BigDecimal v)            { this.fees = v; return this; }
        public Builder transactionDate(LocalDate v)  { this.transactionDate = v; return this; }
        public Builder notes(String v)               { this.notes = v; return this; }
        public Builder portfolio(Portfolio v)        { this.portfolio = v; return this; }
        public Transaction build() {
            Transaction t = new Transaction();
            t.type=type; t.assetSymbol=assetSymbol; t.quantity=quantity;
            t.price=price; t.fees=fees; t.transactionDate=transactionDate;
            t.notes=notes; t.portfolio=portfolio;
            t.calculateTotal();
            return t;
        }
    }

    @PrePersist
    @PreUpdate
    private void calculateTotal() {
        if (price != null) {
            BigDecimal qty = (quantity != null) ? quantity : BigDecimal.ZERO;
            BigDecimal base = qty.multiply(price);
            if (fees != null && fees.compareTo(BigDecimal.ZERO) > 0) {
                totalAmount = (type == TransactionType.BUY) ? base.add(fees) : base.subtract(fees);
            } else {
                totalAmount = base;
            }
        }
    }

    // Getters & Setters
    public Long getId()                              { return id; }
    public void setId(Long id)                       { this.id = id; }
    public TransactionType getType()                 { return type; }
    public void setType(TransactionType type)        { this.type = type; }
    public String getAssetSymbol()                   { return assetSymbol; }
    public void setAssetSymbol(String s)             { this.assetSymbol = s; }
    public BigDecimal getQuantity()                  { return quantity; }
    public void setQuantity(BigDecimal quantity)     { this.quantity = quantity; }
    public BigDecimal getPrice()                     { return price; }
    public void setPrice(BigDecimal price)           { this.price = price; }
    public BigDecimal getFees()                      { return fees; }
    public void setFees(BigDecimal fees)             { this.fees = fees; }
    public BigDecimal getTotalAmount()               { return totalAmount; }
    public void setTotalAmount(BigDecimal v)         { this.totalAmount = v; }
    public LocalDate getTransactionDate()            { return transactionDate; }
    public void setTransactionDate(LocalDate d)      { this.transactionDate = d; }
    public String getNotes()                         { return notes; }
    public void setNotes(String notes)               { this.notes = notes; }
    public Portfolio getPortfolio()                  { return portfolio; }
    public void setPortfolio(Portfolio portfolio)    { this.portfolio = portfolio; }
    public LocalDateTime getCreatedAt()              { return createdAt; }

    public enum TransactionType { BUY, SELL, DIVIDEND, DEPOSIT, WITHDRAWAL, TRANSFER }
}
