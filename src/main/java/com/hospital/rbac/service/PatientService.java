package com.hospital.rbac.service;

import com.hospital.rbac.model.*;
import com.hospital.rbac.repository.*;
import com.hospital.rbac.util.SessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * PatientService — business logic for Patient-role operations.
 * Enforces data isolation: patients can only access their own data.
 */
@Service
public class PatientService {

    private final PatientRecordRepository patientRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final SessionManager sessionManager;

    @Autowired
    public PatientService(PatientRecordRepository patientRecordRepository,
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

    private void assertPatient() {
        User current = sessionManager.getCurrentUser();
        if (current == null || current.getRole() != Role.PATIENT) {
            throw new SecurityException("Access Denied: Patient role required.");
        }
    }

    @Transactional(readOnly = true)
    public List<PatientRecord> getMyRecords() {
        assertPatient();
        User patient = sessionManager.getCurrentUser();
        activityLogService.log(patient, "VIEW_OWN_RECORDS", "Patient viewed their medical records");
        return patientRecordRepository.findByPatientOrderByCreatedAtDesc(patient);
    }

    @Transactional(readOnly = true)
    public List<Prescription> getMyPrescriptions() {
        assertPatient();
        return prescriptionRepository.findByPatientOrderByPrescribedAtDesc(sessionManager.getCurrentUser());
    }

    @Transactional
    public Appointment bookAppointment(Long doctorId, LocalDateTime scheduledAt, String notes) {
        assertPatient();
        User patient = sessionManager.getCurrentUser();
        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found."));
        if (doctor.getRole() != Role.DOCTOR) {
            throw new IllegalArgumentException("Selected user is not a doctor.");
        }
        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .scheduledAt(scheduledAt)
                .notes(notes)
                .status(Appointment.AppointmentStatus.PENDING)
                .build();
        Appointment saved = appointmentRepository.save(appointment);
        activityLogService.log(patient, "BOOK_APPOINTMENT",
                "Patient booked appointment with Dr. " + doctor.getFullName());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Appointment> getMyAppointments() {
        assertPatient();
        return appointmentRepository.findByPatient(sessionManager.getCurrentUser());
    }

    @Transactional(readOnly = true)
    public List<User> getAvailableDoctors() {
        assertPatient();
        return userRepository.findByRole(Role.DOCTOR);
    }
}
