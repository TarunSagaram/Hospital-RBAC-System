package com.hospital.rbac;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

/**
 * SpringConfig — marks the Spring Boot application context root.
 *
 * Excludes Spring Security's auto web configuration (not needed for desktop app).
 * Spring Boot will scan this package and all sub-packages for components.
 */
@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
public class SpringConfig {
    // Spring Boot configuration marker — no main() here.
    // Entry point is Launcher.java → HospitalRbacApplication.java
}
