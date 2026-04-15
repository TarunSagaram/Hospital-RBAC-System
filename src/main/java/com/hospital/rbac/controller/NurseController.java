package com.hospital.rbac.controller;

import com.hospital.rbac.model.*;
import com.hospital.rbac.service.NurseService;
import com.hospital.rbac.util.SessionManager;
import com.hospital.rbac.util.SpringContext;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * NurseController — JavaFX Controller for the Nurse Dashboard.
 */
@Component
public class NurseController {

    private final NurseService nurseService;
    private final SessionManager sessionManager;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    @Autowired
    public NurseController(NurseService nurseService, SessionManager sessionManager) {
        this.nurseService = nurseService;
        this.sessionManager = sessionManager;
    }

    @FXML private Label welcomeLabel;

    @FXML private TableView<PatientRecord> recordsTable;
    @FXML private TableColumn<PatientRecord, String> recPatientCol;
    @FXML private TableColumn<PatientRecord, String> recDiagnosisCol;
    @FXML private TableColumn<PatientRecord, String> recTreatmentCol;
    @FXML private TableColumn<PatientRecord, String> recDoctorCol;
    @FXML private TableColumn<PatientRecord, String> recDateCol;

    @FXML private TableView<Appointment> appointmentsTable;
    @FXML private TableColumn<Appointment, String> apptPatientCol;
    @FXML private TableColumn<Appointment, String> apptDoctorCol;
    @FXML private TableColumn<Appointment, String> apptDateCol;
    @FXML private TableColumn<Appointment, String> apptStatusCol;
    @FXML private Label apptMessageLabel;

    @FXML private ComboBox<User> apptPatientComboBox;
    @FXML private ComboBox<User> apptDoctorComboBox;
    @FXML private DatePicker apptDatePicker;
    @FXML private TextField apptNotesField;

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + sessionManager.getCurrentUser().getFullName());
        setupRecordsTable();
        setupAppointmentsTable();
        loadCombos();
        refreshAll();
    }

    private void setupRecordsTable() {
        recPatientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getFullName()));
        recDiagnosisCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDiagnosis()));
        recTreatmentCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTreatment() != null ? c.getValue().getTreatment() : ""));
        recDoctorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedBy().getFullName()));
        recDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAt().format(FMT)));
    }

    private void setupAppointmentsTable() {
        apptPatientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getFullName()));
        apptDoctorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctor().getFullName()));
        apptDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getScheduledAt().format(FMT)));
        apptStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
    }

    private void loadCombos() {
        StringConverter<User> conv = userConverter();
        apptPatientComboBox.setItems(FXCollections.observableArrayList(nurseService.getAllPatients()));
        apptDoctorComboBox.setItems(FXCollections.observableArrayList(nurseService.getAllDoctors()));
        apptPatientComboBox.setConverter(conv);
        apptDoctorComboBox.setConverter(conv);
    }

    @FXML
    public void handleScheduleAppointment() {
        User patient = apptPatientComboBox.getValue();
        User doctor  = apptDoctorComboBox.getValue();
        String notes = apptNotesField.getText().trim();
        if (patient == null || doctor == null || apptDatePicker.getValue() == null) {
            showMsg("Patient, Doctor and Date are required.", "error"); return;
        }
        LocalDateTime dateTime = apptDatePicker.getValue().atTime(9, 0);
        try {
            nurseService.scheduleAppointment(patient, doctor, dateTime, notes);
            showMsg("Appointment scheduled successfully.", "success");
            apptNotesField.clear(); apptDatePicker.setValue(null);
            refreshAppointments();
        } catch (Exception e) { showMsg("Error: " + e.getMessage(), "error"); }
    }

    @FXML
    public void handleConfirmAppointment() {
        Appointment sel = appointmentsTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showMsg("Select an appointment to confirm.", "error"); return; }
        try {
            nurseService.confirmAppointment(sel.getId());
            showMsg("Appointment confirmed.", "success");
            refreshAppointments();
        } catch (Exception e) { showMsg("Error: " + e.getMessage(), "error"); }
    }

    @FXML
    public void handleCancelAppointment() {
        Appointment sel = appointmentsTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showMsg("Select an appointment to cancel.", "error"); return; }
        try {
            nurseService.cancelAppointment(sel.getId());
            showMsg("Appointment cancelled.", "success");
            refreshAppointments();
        } catch (Exception e) { showMsg("Error: " + e.getMessage(), "error"); }
    }

    @FXML public void handleRefresh() { refreshAll(); }

    @FXML
    public void handleLogout() { sessionManager.clearSession(); loadLogin(); }

    private void refreshAll() {
        recordsTable.setItems(FXCollections.observableArrayList(nurseService.getAllPatientRecords()));
        refreshAppointments();
    }

    private void refreshAppointments() {
        appointmentsTable.setItems(FXCollections.observableArrayList(nurseService.getAllAppointments()));
    }

    private void loadLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            loader.setControllerFactory(SpringContext.getContext()::getBean);
            Parent root = loader.load();
            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(getClass().getResource("/styles/styles.css").toExternalForm());
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(scene); stage.setTitle("Hospital RBAC System");
            stage.setMaximized(false); stage.setWidth(900); stage.setHeight(600);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private StringConverter<User> userConverter() {
        return new StringConverter<>() {
            @Override public String toString(User u) { return u == null ? "" : u.getFullName(); }
            @Override public User fromString(String s) { return null; }
        };
    }

    private void showMsg(String text, String type) {
        apptMessageLabel.setText(text);
        apptMessageLabel.getStyleClass().removeAll("success-label", "error-label");
        apptMessageLabel.getStyleClass().add(type.equals("success") ? "success-label" : "error-label");
    }
}
