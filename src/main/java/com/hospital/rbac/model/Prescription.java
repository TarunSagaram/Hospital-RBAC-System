package com.hospital.rbac.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Prescription Entity — medication prescribed by a Doctor to a Patient.
 * Only Doctors can create prescriptions.
 */
@Entity
@Table(name = "prescriptions")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private User doctor;

    @Column(nullable = false, length = 200)
    private String medication;

    @Column(nullable = false, length = 200)
    private String dosage;

    @Column(length = 500)
    private String instructions;

    @Column(nullable = false)
    private LocalDateTime prescribedAt;

    /** Required by JPA */
    public Prescription() {}

    @PrePersist
    protected void onCreate() { this.prescribedAt = LocalDateTime.now(); }

    // ── Builder ──────────────────────────────────────────────────
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private User patient;
        private User doctor;
        private String medication;
        private String dosage;
        private String instructions;

        public Builder patient(User v)      { this.patient = v; return this; }
        public Builder doctor(User v)       { this.doctor = v; return this; }
        public Builder medication(String v) { this.medication = v; return this; }
        public Builder dosage(String v)     { this.dosage = v; return this; }
        public Builder instructions(String v){ this.instructions = v; return this; }

        public Prescription build() {
            Prescription p = new Prescription();
            p.patient = this.patient;
            p.doctor = this.doctor;
            p.medication = this.medication;
            p.dosage = this.dosage;
            p.instructions = this.instructions;
            return p;
        }
    }

    // ── Getters ──────────────────────────────────────────────────
    public Long getId()                    { return id; }
    public User getPatient()               { return patient; }
    public User getDoctor()                { return doctor; }
    public String getMedication()          { return medication; }
    public String getDosage()              { return dosage; }
    public String getInstructions()        { return instructions; }
    public LocalDateTime getPrescribedAt() { return prescribedAt; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(Long id)               { this.id = id; }
    public void setPatient(User patient)     { this.patient = patient; }
    public void setDoctor(User doctor)       { this.doctor = doctor; }
    public void setMedication(String v)      { this.medication = v; }
    public void setDosage(String v)          { this.dosage = v; }
    public void setInstructions(String v)    { this.instructions = v; }
}
