package com.smartportfolio.dto.response;

public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private Long userId;
    private String name;
    private String email;
    private String role;

    public AuthResponse() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String token, name, email, role; private Long userId;
        public Builder token(String v)    { this.token = v; return this; }
        public Builder tokenType(String v){ return this; } // always Bearer
        public Builder userId(Long v)     { this.userId = v; return this; }
        public Builder name(String v)     { this.name = v; return this; }
        public Builder email(String v)    { this.email = v; return this; }
        public Builder role(String v)     { this.role = v; return this; }
        public AuthResponse build() {
            AuthResponse r = new AuthResponse();
            r.token=token; r.userId=userId; r.name=name; r.email=email; r.role=role;
            return r;
        }
    }

    public String getToken()           { return token; }
    public String getTokenType()       { return tokenType; }
    public Long getUserId()            { return userId; }
    public String getName()            { return name; }
    public String getEmail()           { return email; }
    public String getRole()            { return role; }
}
