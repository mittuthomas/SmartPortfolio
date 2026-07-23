package com.smartportfolio.dto.request;

import com.smartportfolio.model.Asset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class AssetRequest {
    @NotBlank(message = "Symbol is required")
    private String symbol;
    @NotBlank(message = "Asset name is required")
    private String name;
    @NotNull(message = "Asset type is required")
    private Asset.AssetType type;
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private BigDecimal quantity;
    @NotNull(message = "Average buy price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal averageBuyPrice;
    private BigDecimal currentPrice;
    private BigDecimal targetAllocation;
    private String currency;
    private String notes;

    public String getSymbol()                     { return symbol; }
    public void setSymbol(String symbol)          { this.symbol = symbol; }
    public String getName()                       { return name; }
    public void setName(String name)              { this.name = name; }
    public Asset.AssetType getType()              { return type; }
    public void setType(Asset.AssetType type)     { this.type = type; }
    public BigDecimal getQuantity()               { return quantity; }
    public void setQuantity(BigDecimal q)         { this.quantity = q; }
    public BigDecimal getAverageBuyPrice()        { return averageBuyPrice; }
    public void setAverageBuyPrice(BigDecimal v)  { this.averageBuyPrice = v; }
    public BigDecimal getCurrentPrice()           { return currentPrice; }
    public void setCurrentPrice(BigDecimal v)     { this.currentPrice = v; }
    public BigDecimal getTargetAllocation()       { return targetAllocation; }
    public void setTargetAllocation(BigDecimal v) { this.targetAllocation = v; }
    public String getCurrency()                   { return currency; }
    public void setCurrency(String currency)      { this.currency = currency; }
    public String getNotes()                      { return notes; }
    public void setNotes(String notes)            { this.notes = notes; }
}
