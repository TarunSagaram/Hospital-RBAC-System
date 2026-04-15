package com.hospital.rbac.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Appointment Entity — represents a scheduled meeting between a patient and doctor.
 *
 * State Transitions:
 *   PENDING  →  CONFIRMED  →  CANCELLED
 *   PENDING  →  CANCELLED
 */
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private User doctor;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    /** Required by JPA */
    public Appointment() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) this.status = AppointmentStatus.PENDING;
    }

    public enum AppointmentStatus {
        PENDING, CONFIRMED, CANCELLED
    }

    // ── Builder ──────────────────────────────────────────────────
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private User patient;
        private User doctor;
        private LocalDateTime scheduledAt;
        private AppointmentStatus status;
        private String notes;

        public Builder patient(User v)            { this.patient = v; return this; }
        public Builder doctor(User v)             { this.doctor = v; return this; }
        public Builder scheduledAt(LocalDateTime v){ this.scheduledAt = v; return this; }
        public Builder status(AppointmentStatus v){ this.status = v; return this; }
        public Builder notes(String v)            { this.notes = v; return this; }

        public Appointment build() {
            Appointment a = new Appointment();
            a.patient = this.patient;
            a.doctor = this.doctor;
            a.scheduledAt = this.scheduledAt;
            a.status = this.status != null ? this.status : AppointmentStatus.PENDING;
            a.notes = this.notes;
            return a;
        }
    }

    // ── Getters ──────────────────────────────────────────────────
    public Long getId()                      { return id; }
    public User getPatient()                 { return patient; }
    public User getDoctor()                  { return doctor; }
    public LocalDateTime getScheduledAt()    { return scheduledAt; }
    public AppointmentStatus getStatus()     { return status; }
    public String getNotes()                 { return notes; }
    public LocalDateTime getCreatedAt()      { return createdAt; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(Long id)                       { this.id = id; }
    public void setPatient(User patient)             { this.patient = patient; }
    public void setDoctor(User doctor)               { this.doctor = doctor; }
    public void setScheduledAt(LocalDateTime v)      { this.scheduledAt = v; }
    public void setStatus(AppointmentStatus status)  { this.status = status; }
    public void setNotes(String notes)               { this.notes = notes; }
}
