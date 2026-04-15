package com.hospital.rbac.repository;

import com.hospital.rbac.model.PatientRecord;
import com.hospital.rbac.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PatientRecordRepository — Spring Data JPA repository for PatientRecord entities.
 */
@Repository
public interface PatientRecordRepository extends JpaRepository<PatientRecord, Long> {

    List<PatientRecord> findByPatient(User patient);

    List<PatientRecord> findByCreatedBy(User doctor);

    List<PatientRecord> findByPatientOrderByCreatedAtDesc(User patient);
}
