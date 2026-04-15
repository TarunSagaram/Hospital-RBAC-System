package com.hospital.rbac.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * PatientRecord Entity — stores a patient's medical diagnosis, treatment, and notes.
 * Created by Doctors; viewable by Doctors and Nurses (read-only for Nurses).
 * Patients can only view their own records.
 */
@Entity
@Table(name = "patient_records")
public class PatientRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 500)
    private String diagnosis;

    @Column(length = 1000)
    private String treatment;

    @Column(length = 2000)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    /** Required by JPA */
    public PatientRecord() {}

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    @PreUpdate
    protected void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    // ── Builder ──────────────────────────────────────────────────
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private User patient;
        private User createdBy;
        private String diagnosis;
        private String treatment;
        private String notes;

        public Builder patient(User v)    { this.patient = v; return this; }
        public Builder createdBy(User v)  { this.createdBy = v; return this; }
        public Builder diagnosis(String v){ this.diagnosis = v; return this; }
        public Builder treatment(String v){ this.treatment = v; return this; }
        public Builder notes(String v)    { this.notes = v; return this; }

        public PatientRecord build() {
            PatientRecord r = new PatientRecord();
            r.patient = this.patient;
            r.createdBy = this.createdBy;
            r.diagnosis = this.diagnosis;
            r.treatment = this.treatment;
            r.notes = this.notes;
            return r;
        }
    }

    // ── Getters ──────────────────────────────────────────────────
    public Long getId()                  { return id; }
    public User getPatient()             { return patient; }
    public User getCreatedBy()           { return createdBy; }
    public String getDiagnosis()         { return diagnosis; }
    public String getTreatment()         { return treatment; }
    public String getNotes()             { return notes; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public LocalDateTime getUpdatedAt()  { return updatedAt; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(Long id)               { this.id = id; }
    public void setPatient(User patient)     { this.patient = patient; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public void setDiagnosis(String v)       { this.diagnosis = v; }
    public void setTreatment(String v)       { this.treatment = v; }
    public void setNotes(String v)           { this.notes = v; }
}
