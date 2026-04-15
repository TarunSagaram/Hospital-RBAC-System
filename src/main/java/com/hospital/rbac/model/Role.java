package com.hospital.rbac.model;

/**
 * Role Enum — defines all user roles in the Hospital RBAC system.
 * Each role grants specific access permissions enforced at the service layer.
 */
public enum Role {
    DOCTOR,
    NURSE,
    PATIENT,
    ADMIN
}
