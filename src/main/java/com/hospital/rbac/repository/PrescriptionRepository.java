package com.hospital.rbac.repository;

import com.hospital.rbac.model.Prescription;
import com.hospital.rbac.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PrescriptionRepository — Spring Data JPA repository for Prescription entities.
 */
@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByPatient(User patient);

    List<Prescription> findByDoctor(User doctor);

    List<Prescription> findByPatientOrderByPrescribedAtDesc(User patient);
}
