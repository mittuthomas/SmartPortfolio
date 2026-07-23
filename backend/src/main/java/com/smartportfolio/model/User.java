package com.smartportfolio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Portfolio> portfolios = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public User() {}

    public User(Long id, String name, String email, String password, Role role) {
        this.id = id; this.name = name; this.email = email;
        this.password = password; this.role = role;
    }

    // Builder
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private String name; private String email;
        private String password; private Role role = Role.USER;
        public Builder id(Long id)           { this.id = id; return this; }
        public Builder name(String name)     { this.name = name; return this; }
        public Builder email(String email)   { this.email = email; return this; }
        public Builder password(String pw)   { this.password = pw; return this; }
        public Builder role(Role role)       { this.role = role; return this; }
        public User build() {
            User u = new User(); u.id=id; u.name=name; u.email=email;
            u.password=password; u.role=role; return u;
        }
    }

    // Getters & Setters
    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public String getName()                    { return name; }
    public void setName(String name)           { this.name = name; }
    public String getEmail()                   { return email; }
    public void setEmail(String email)         { this.email = email; }
    public String getPassword()                { return password; }
    public void setPassword(String password)   { this.password = password; }
    public Role getRole()                      { return role; }
    public void setRole(Role role)             { this.role = role; }
    public List<Portfolio> getPortfolios()     { return portfolios; }
    public void setPortfolios(List<Portfolio> p) { this.portfolios = p; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public LocalDateTime getUpdatedAt()        { return updatedAt; }

    public enum Role { USER, ADMIN }
}
