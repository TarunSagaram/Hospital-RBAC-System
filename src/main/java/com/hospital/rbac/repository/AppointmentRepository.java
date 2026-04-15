package com.hospital.rbac.repository;

import com.hospital.rbac.model.Appointment;
import com.hospital.rbac.model.Appointment.AppointmentStatus;
import com.hospital.rbac.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AppointmentRepository — Spring Data JPA repository for Appointment entities.
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatient(User patient);

    List<Appointment> findByDoctor(User doctor);

    List<Appointment> findByStatus(AppointmentStatus status);

    List<Appointment> findByPatientAndStatus(User patient, AppointmentStatus status);

    List<Appointment> findByDoctorAndStatus(User doctor, AppointmentStatus status);

    List<Appointment> findAllByOrderByScheduledAtDesc();
}
