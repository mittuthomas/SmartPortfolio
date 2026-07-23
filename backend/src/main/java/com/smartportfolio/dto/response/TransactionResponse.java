package com.smartportfolio.dto.response;

import com.smartportfolio.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionResponse {
    private Long id;
    private Transaction.TransactionType type;
    private String assetSymbol, notes;
    private BigDecimal quantity, price, fees, totalAmount;
    private LocalDate transactionDate;
    private Long portfolioId;
    private LocalDateTime createdAt;

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final TransactionResponse r = new TransactionResponse();
        public Builder id(Long v)                           { r.id=v; return this; }
        public Builder type(Transaction.TransactionType v)  { r.type=v; return this; }
        public Builder assetSymbol(String v)                { r.assetSymbol=v; return this; }
        public Builder quantity(BigDecimal v)               { r.quantity=v; return this; }
        public Builder price(BigDecimal v)                  { r.price=v; return this; }
        public Builder fees(BigDecimal v)                   { r.fees=v; return this; }
        public Builder totalAmount(BigDecimal v)            { r.totalAmount=v; return this; }
        public Builder transactionDate(LocalDate v)         { r.transactionDate=v; return this; }
        public Builder notes(String v)                      { r.notes=v; return this; }
        public Builder portfolioId(Long v)                  { r.portfolioId=v; return this; }
        public Builder createdAt(LocalDateTime v)           { r.createdAt=v; return this; }
        public TransactionResponse build()                  { return r; }
    }

    public Long getId()                              { return id; }
    public Transaction.TransactionType getType()     { return type; }
    public String getAssetSymbol()                   { return assetSymbol; }
    public BigDecimal getQuantity()                  { return quantity; }
    public BigDecimal getPrice()                     { return price; }
    public BigDecimal getFees()                      { return fees; }
    public BigDecimal getTotalAmount()               { return totalAmount; }
    public LocalDate getTransactionDate()            { return transactionDate; }
    public String getNotes()                         { return notes; }
    public Long getPortfolioId()                     { return portfolioId; }
    public LocalDateTime getCreatedAt()              { return createdAt; }
}
