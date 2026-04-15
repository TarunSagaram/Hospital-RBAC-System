package com.hospital.rbac.util;

import com.hospital.rbac.model.User;
import org.springframework.stereotype.Component;

/**
 * SessionManager — holds the currently authenticated user for the desktop session.
 *
 * Acts as an in-memory session store for the JavaFX application.
 * Cleared on logout to prevent unauthorized access after session ends.
 * Singleton bean managed by Spring IoC container.
 */
@Component
public class SessionManager {

    private User currentUser;

    /**
     * Store the authenticated user after successful login.
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Retrieve the currently logged-in user.
     * @return User or null if no one is logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Check if a user is currently authenticated.
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Clear the session on logout.
     */
    public void clearSession() {
        this.currentUser = null;
    }
}
