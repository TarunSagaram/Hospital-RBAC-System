package com.hospital.rbac.service;

import com.hospital.rbac.model.*;
import com.hospital.rbac.repository.*;
import com.hospital.rbac.util.SessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * DoctorService — business logic for Doctor-role operations.
 * All methods enforce DOCTOR role via assertDoctor().
 */
@Service
public class DoctorService {

    private final PatientRecordRepository patientRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final SessionManager sessionManager;

    @Autowired
    public DoctorService(PatientRecordRepository patientRecordRepository,
                         PrescriptionRepository prescriptionRepository,
                         AppointmentRepository appointmentRepository,
                         UserRepository userRepository,
                         ActivityLogService activityLogService,
                         SessionManager sessionManager) {
        this.patientRecordRepository = patientRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
        this.sessionManager = sessionManager;
    }

    private void assertDoctor() {
        User current = sessionManager.getCurrentUser();
        if (current == null || current.getRole() != Role.DOCTOR) {
            throw new SecurityException("Access Denied: Doctor role required.");
        }
    }

    @Transactional(readOnly = true)
    public List<PatientRecord> getAllPatientRecords() {
        assertDoctor();
        activityLogService.log(sessionManager.getCurrentUser(), "VIEW_ALL_RECORDS",
                "Doctor viewed all patient records");
        return patientRecordRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<PatientRecord> getRecordsForPatient(User patient) {
        assertDoctor();
        return patientRecordRepository.findByPatientOrderByCreatedAtDesc(patient);
    }

    @Transactional
    public PatientRecord addPatientRecord(User patient, String diagnosis, String treatment, String notes) {
        assertDoctor();
        User doctor = sessionManager.getCurrentUser();
        PatientRecord record = PatientRecord.builder()
                .patient(patient)
                .createdBy(doctor)
                .diagnosis(diagnosis)
                .treatment(treatment)
                .notes(notes)
                .build();
        PatientRecord saved = patientRecordRepository.save(record);
        activityLogService.log(doctor, "ADD_RECORD", "Added medical record for: " + patient.getFullName());
        return saved;
    }

    @Transactional
    public PatientRecord updatePatientRecord(Long recordId, String diagnosis, String treatment, String notes) {
        assertDoctor();
        PatientRecord record = patientRecordRepository.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Record not found: " + recordId));
        record.setDiagnosis(diagnosis);
        record.setTreatment(treatment);
        record.setNotes(notes);
        PatientRecord updated = patientRecordRepository.save(record);
        activityLogService.log(sessionManager.getCurrentUser(), "UPDATE_RECORD", "Updated record ID " + recordId);
        return updated;
    }

    @Transactional
    public Prescription prescribeMedication(User patient, String medication, String dosage, String instructions) {
        assertDoctor();
        User doctor = sessionManager.getCurrentUser();
        Prescription prescription = Prescription.builder()
                .patient(patient)
                .doctor(doctor)
                .medication(medication)
                .dosage(dosage)
                .instructions(instructions)
                .build();
        Prescription saved = prescriptionRepository.save(prescription);
        activityLogService.log(doctor, "PRESCRIBE", "Prescribed " + medication + " to " + patient.getFullName());
        return saved;
    }

    @Transactional
    public Appointment cancelAppointment(Long appointmentId) {
        assertDoctor();
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));
        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        Appointment saved = appointmentRepository.save(appointment);
        activityLogService.log(sessionManager.getCurrentUser(), "CANCEL_APPOINTMENT",
                "Doctor cancelled appointment ID " + appointmentId);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Appointment> getMyAppointments() {
        assertDoctor();
        return appointmentRepository.findByDoctor(sessionManager.getCurrentUser());
    }

    @Transactional(readOnly = true)
    public List<Prescription> getMyPrescriptions() {
        assertDoctor();
        return prescriptionRepository.findByDoctor(sessionManager.getCurrentUser());
    }

    @Transactional(readOnly = true)
    public List<User> getAllPatients() {
        assertDoctor();
        return userRepository.findByRole(Role.PATIENT);
    }
}
