package com.hospital.rbac.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * ActivityLog Entity — audit trail of all user actions in the system.
 * Used by Admin to monitor system activity and detect unauthorized attempts.
 */
@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 100)
    private String action;

    @Column(length = 500)
    private String details;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    /** Required by JPA */
    public ActivityLog() {}

    @PrePersist
    protected void onCreate() { this.timestamp = LocalDateTime.now(); }

    // ── Builder ──────────────────────────────────────────────────
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private User user;
        private String action;
        private String details;

        public Builder user(User v)     { this.user = v; return this; }
        public Builder action(String v) { this.action = v; return this; }
        public Builder details(String v){ this.details = v; return this; }

        public ActivityLog build() {
            ActivityLog log = new ActivityLog();
            log.user = this.user;
            log.action = this.action;
            log.details = this.details;
            return log;
        }
    }

    // ── Getters ──────────────────────────────────────────────────
    public Long getId()                  { return id; }
    public User getUser()                { return user; }
    public String getAction()            { return action; }
    public String getDetails()           { return details; }
    public LocalDateTime getTimestamp()  { return timestamp; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(Long id)           { this.id = id; }
    public void setUser(User user)       { this.user = user; }
    public void setAction(String action) { this.action = action; }
    public void setDetails(String v)     { this.details = v; }
    public void setTimestamp(LocalDateTime v) { this.timestamp = v; }
}
