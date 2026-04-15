package com.hospital.rbac;

import com.hospital.rbac.model.Role;
import com.hospital.rbac.model.User;
import com.hospital.rbac.repository.UserRepository;
import com.hospital.rbac.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * DataInitializer — seeds the database with default users on first startup.
 *
 * Default accounts:
 *   admin      / admin123   (ADMIN)
 *   dr.smith   / password   (DOCTOR)
 *   dr.jones   / password   (DOCTOR)
 *   nurse.jane / password   (NURSE)
 *   john.doe   / password   (PATIENT)
 *   mary.jones / password   (PATIENT)
 *   bob.martin / password   (PATIENT)
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordUtil passwordUtil;

    @Autowired
    public DataInitializer(UserRepository userRepository, PasswordUtil passwordUtil) {
        this.userRepository = userRepository;
        this.passwordUtil = passwordUtil;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping initialization.");
            return;
        }

        log.info("Seeding database with default users...");
        createUser("admin",      "admin123",  Role.ADMIN,   "System Administrator", "admin@hospital.com");
        createUser("dr.smith",   "password",  Role.DOCTOR,  "Dr. John Smith",       "john.smith@hospital.com");
        createUser("dr.jones",   "password",  Role.DOCTOR,  "Dr. Emily Jones",      "emily.jones@hospital.com");
        createUser("nurse.jane", "password",  Role.NURSE,   "Jane Williams RN",     "jane.williams@hospital.com");
        createUser("john.doe",   "password",  Role.PATIENT, "John Doe",             "john.doe@email.com");
        createUser("mary.jones", "password",  Role.PATIENT, "Mary Jones",           "mary.jones@email.com");
        createUser("bob.martin", "password",  Role.PATIENT, "Bob Martin",           "bob.martin@email.com");

        log.info("Database seeded successfully with {} users.", userRepository.count());
    }

    private void createUser(String username, String password, Role role, String fullName, String email) {
        User user = User.builder()
                .username(username)
                .password(passwordUtil.hashPassword(password))
                .role(role)
                .fullName(fullName)
                .email(email)
                .build();
        userRepository.save(user);
        log.info("  Created: {} [{}]", username, role);
    }
}
