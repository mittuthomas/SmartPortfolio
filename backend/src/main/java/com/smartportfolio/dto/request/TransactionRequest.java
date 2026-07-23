package com.smartportfolio.dto.request;

import com.smartportfolio.model.Transaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRequest {
    @NotNull(message = "Transaction type is required")
    private Transaction.TransactionType type;
    @NotBlank(message = "Asset symbol is required")
    private String assetSymbol;
    // Optional — DIVIDEND/DEPOSIT/WITHDRAWAL may not carry a unit quantity
    private BigDecimal quantity;
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;
    private BigDecimal fees;
    @NotNull(message = "Transaction date is required")
    private LocalDate transactionDate;
    private String notes;

    public Transaction.TransactionType getType()       { return type; }
    public void setType(Transaction.TransactionType t) { this.type = t; }
    public String getAssetSymbol()                     { return assetSymbol; }
    public void setAssetSymbol(String s)               { this.assetSymbol = s; }
    public BigDecimal getQuantity()                    { return quantity; }
    public void setQuantity(BigDecimal q)              { this.quantity = q; }
    public BigDecimal getPrice()                       { return price; }
    public void setPrice(BigDecimal p)                 { this.price = p; }
    public BigDecimal getFees()                        { return fees; }
    public void setFees(BigDecimal f)                  { this.fees = f; }
    public LocalDate getTransactionDate()              { return transactionDate; }
    public void setTransactionDate(LocalDate d)        { this.transactionDate = d; }
    public String getNotes()                           { return notes; }
    public void setNotes(String notes)                 { this.notes = notes; }
}
