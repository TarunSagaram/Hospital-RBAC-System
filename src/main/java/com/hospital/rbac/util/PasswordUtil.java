package com.hospital.rbac.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * PasswordUtil — wraps BCrypt hashing for secure password storage.
 * Uses strength factor 12 (good balance of security and performance).
 */
@Component
public class PasswordUtil {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    /**
     * Hashes a plain-text password using BCrypt.
     * @param plainText the raw password
     * @return BCrypt-hashed password string
     */
    public String hashPassword(String plainText) {
        return encoder.encode(plainText);
    }

    /**
     * Verifies a plain-text password against a stored BCrypt hash.
     * @param plainText the raw password to check
     * @param hashed the BCrypt hash from the database
     * @return true if the password matches
     */
    public boolean checkPassword(String plainText, String hashed) {
        return encoder.matches(plainText, hashed);
    }
}
