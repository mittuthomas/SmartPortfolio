package com.smartportfolio.dto.request;

import com.smartportfolio.model.Portfolio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PortfolioRequest {
    @NotBlank(message = "Portfolio name is required")
    private String name;
    private String description;
    @NotNull(message = "Portfolio type is required")
    private Portfolio.PortfolioType type;
    private BigDecimal initialInvestment;

    public String getName()                        { return name; }
    public void setName(String name)               { this.name = name; }
    public String getDescription()                 { return description; }
    public void setDescription(String d)           { this.description = d; }
    public Portfolio.PortfolioType getType()       { return type; }
    public void setType(Portfolio.PortfolioType t) { this.type = t; }
    public BigDecimal getInitialInvestment()       { return initialInvestment; }
    public void setInitialInvestment(BigDecimal v) { this.initialInvestment = v; }
}
