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
 * NurseService — business logic for Nurse-role operations.
 * All methods enforce NURSE role via assertNurse().
 */
@Service
public class NurseService {

    private final PatientRecordRepository patientRecordRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final SessionManager sessionManager;

    @Autowired
    public NurseService(PatientRecordRepository patientRecordRepository,
                        AppointmentRepository appointmentRepository,
                        UserRepository userRepository,
                        ActivityLogService activityLogService,
                        SessionManager sessionManager) {
        this.patientRecordRepository = patientRecordRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
        this.sessionManager = sessionManager;
    }

    private void assertNurse() {
        User current = sessionManager.getCurrentUser();
        if (current == null || current.getRole() != Role.NURSE) {
            throw new SecurityException("Access Denied: Nurse role required.");
        }
    }

    @Transactional(readOnly = true)
    public List<PatientRecord> getAllPatientRecords() {
        assertNurse();
        activityLogService.log(sessionManager.getCurrentUser(), "VIEW_ALL_RECORDS",
                "Nurse viewed all patient records");
        return patientRecordRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        assertNurse();
        return appointmentRepository.findAllByOrderByScheduledAtDesc();
    }

    @Transactional
    public Appointment confirmAppointment(Long appointmentId) {
        assertNurse();
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found."));
        appointment.setStatus(Appointment.AppointmentStatus.CONFIRMED);
        Appointment saved = appointmentRepository.save(appointment);
        activityLogService.log(sessionManager.getCurrentUser(), "CONFIRM_APPOINTMENT",
                "Nurse confirmed appointment ID " + appointmentId);
        return saved;
    }

    @Transactional
    public Appointment cancelAppointment(Long appointmentId) {
        assertNurse();
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found."));
        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        Appointment saved = appointmentRepository.save(appointment);
        activityLogService.log(sessionManager.getCurrentUser(), "CANCEL_APPOINTMENT",
                "Nurse cancelled appointment ID " + appointmentId);
        return saved;
    }

    @Transactional
    public Appointment scheduleAppointment(User patient, User doctor, LocalDateTime dateTime, String notes) {
        assertNurse();
        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .scheduledAt(dateTime)
                .notes(notes)
                .status(Appointment.AppointmentStatus.PENDING)
                .build();
        Appointment saved = appointmentRepository.save(appointment);
        activityLogService.log(sessionManager.getCurrentUser(), "SCHEDULE_APPOINTMENT",
                "Nurse scheduled appointment for " + patient.getFullName());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<User> getAllPatients() {
        assertNurse();
        return userRepository.findByRole(Role.PATIENT);
    }

    @Transactional(readOnly = true)
    public List<User> getAllDoctors() {
        assertNurse();
        return userRepository.findByRole(Role.DOCTOR);
    }
}
