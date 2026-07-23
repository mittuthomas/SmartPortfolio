package com.smartportfolio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "portfolios")
public class Portfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PortfolioType type = PortfolioType.GENERAL;

    @Column(precision = 19, scale = 4)
    private BigDecimal initialInvestment = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Asset> assets = new ArrayList<>();

    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Transaction> transactions = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Portfolio() {}

    // Builder
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String name; private String description;
        private PortfolioType type = PortfolioType.GENERAL;
        private BigDecimal initialInvestment = BigDecimal.ZERO;
        private User user;
        public Builder name(String n)            { this.name = n; return this; }
        public Builder description(String d)     { this.description = d; return this; }
        public Builder type(PortfolioType t)     { this.type = t; return this; }
        public Builder initialInvestment(BigDecimal v) { this.initialInvestment = v; return this; }
        public Builder user(User u)              { this.user = u; return this; }
        public Portfolio build() {
            Portfolio p = new Portfolio();
            p.name = name; p.description = description; p.type = type;
            p.initialInvestment = initialInvestment; p.user = user;
            return p;
        }
    }

    // Getters & Setters
    public Long getId()                            { return id; }
    public void setId(Long id)                     { this.id = id; }
    public String getName()                        { return name; }
    public void setName(String name)               { this.name = name; }
    public String getDescription()                 { return description; }
    public void setDescription(String d)           { this.description = d; }
    public PortfolioType getType()                 { return type; }
    public void setType(PortfolioType type)        { this.type = type; }
    public BigDecimal getInitialInvestment()       { return initialInvestment; }
    public void setInitialInvestment(BigDecimal v) { this.initialInvestment = v; }
    public User getUser()                          { return user; }
    public void setUser(User user)                 { this.user = user; }
    public List<Asset> getAssets()                 { return assets; }
    public void setAssets(List<Asset> assets)      { this.assets = assets; }
    public List<Transaction> getTransactions()     { return transactions; }
    public void setTransactions(List<Transaction> t) { this.transactions = t; }
    public LocalDateTime getCreatedAt()            { return createdAt; }
    public LocalDateTime getUpdatedAt()            { return updatedAt; }

    public enum PortfolioType { GENERAL, RETIREMENT, EDUCATION, EMERGENCY, GROWTH, INCOME }
}
