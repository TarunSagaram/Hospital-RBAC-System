package com.hospital.rbac;

import javafx.application.Application;

/**
 * Launcher — the actual JVM entry point.
 *
 * Required because Spring Boot's fat-jar manifest conflicts with JavaFX's
 * module system when Application.launch() is called from a class that
 * extends Application directly within a shaded JAR.
 *
 * This thin wrapper delegates to Application.launch() without extending Application,
 * sidestepping the JavaFX module restriction.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(HospitalRbacApplication.class, args);
    }
}
