package com.hospital.rbac.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * User Entity — represents an authenticated system user.
 * Stores credentials and role assignment for RBAC enforcement.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;  // BCrypt hashed

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(length = 100)
    private String email;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private boolean active;

    /** Required by JPA */
    public User() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.active = true;
    }

    // ── Static Builder ──────────────────────────────────────────
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String username;
        private String password;
        private Role role;
        private String fullName;
        private String email;

        public Builder id(Long id)               { this.id = id; return this; }
        public Builder username(String v)        { this.username = v; return this; }
        public Builder password(String v)        { this.password = v; return this; }
        public Builder role(Role v)              { this.role = v; return this; }
        public Builder fullName(String v)        { this.fullName = v; return this; }
        public Builder email(String v)           { this.email = v; return this; }

        public User build() {
            User u = new User();
            u.id = this.id;
            u.username = this.username;
            u.password = this.password;
            u.role = this.role;
            u.fullName = this.fullName;
            u.email = this.email;
            return u;
        }
    }

    // ── Getters ──────────────────────────────────────────────────
    public Long getId()                  { return id; }
    public String getUsername()          { return username; }
    public String getPassword()          { return password; }
    public Role getRole()                { return role; }
    public String getFullName()          { return fullName; }
    public String getEmail()             { return email; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public boolean isActive()            { return active; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(Long id)                       { this.id = id; }
    public void setUsername(String username)         { this.username = username; }
    public void setPassword(String password)         { this.password = password; }
    public void setRole(Role role)                   { this.role = role; }
    public void setFullName(String fullName)         { this.fullName = fullName; }
    public void setEmail(String email)               { this.email = email; }
    public void setCreatedAt(LocalDateTime v)        { this.createdAt = v; }
    public void setActive(boolean active)            { this.active = active; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role=" + role + "}";
    }
}
