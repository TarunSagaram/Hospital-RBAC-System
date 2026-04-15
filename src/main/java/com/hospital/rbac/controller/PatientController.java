package com.hospital.rbac.controller;

import com.hospital.rbac.model.*;
import com.hospital.rbac.service.PatientService;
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
 * PatientController — JavaFX Controller for the Patient Dashboard.
 */
@Component
public class PatientController {

    private final PatientService patientService;
    private final SessionManager sessionManager;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    @Autowired
    public PatientController(PatientService patientService, SessionManager sessionManager) {
        this.patientService = patientService;
        this.sessionManager = sessionManager;
    }

    @FXML private Label welcomeLabel;

    @FXML private TableView<PatientRecord> recordsTable;
    @FXML private TableColumn<PatientRecord, String> recDiagnosisCol;
    @FXML private TableColumn<PatientRecord, String> recTreatmentCol;
    @FXML private TableColumn<PatientRecord, String> recDoctorCol;
    @FXML private TableColumn<PatientRecord, String> recDateCol;

    @FXML private TableView<Prescription> prescriptionsTable;
    @FXML private TableColumn<Prescription, String> presMedCol;
    @FXML private TableColumn<Prescription, String> presDosageCol;
    @FXML private TableColumn<Prescription, String> presInstrCol;
    @FXML private TableColumn<Prescription, String> presDateCol;

    @FXML private ComboBox<User> doctorComboBox;
    @FXML private DatePicker appointmentDatePicker;
    @FXML private TextField appointmentNotesField;
    @FXML private Label bookMessageLabel;

    @FXML private TableView<Appointment> appointmentsTable;
    @FXML private TableColumn<Appointment, String> apptDoctorCol;
    @FXML private TableColumn<Appointment, String> apptDateCol;
    @FXML private TableColumn<Appointment, String> apptStatusCol;
    @FXML private TableColumn<Appointment, String> apptNotesCol;

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + sessionManager.getCurrentUser().getFullName());
        setupRecordsTable();
        setupPrescriptionsTable();
        setupAppointmentsTable();
        loadDoctors();
        refreshAll();
    }

    private void setupRecordsTable() {
        recDiagnosisCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDiagnosis()));
        recTreatmentCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTreatment() != null ? c.getValue().getTreatment() : ""));
        recDoctorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedBy().getFullName()));
        recDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAt().format(FMT)));
    }

    private void setupPrescriptionsTable() {
        presMedCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedication()));
        presDosageCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDosage()));
        presInstrCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInstructions() != null ? c.getValue().getInstructions() : ""));
        presDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrescribedAt().format(FMT)));
    }

    private void setupAppointmentsTable() {
        apptDoctorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctor().getFullName()));
        apptDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getScheduledAt().format(FMT)));
        apptStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        apptNotesCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNotes() != null ? c.getValue().getNotes() : ""));
    }

    private void loadDoctors() {
        doctorComboBox.setItems(FXCollections.observableArrayList(patientService.getAvailableDoctors()));
        doctorComboBox.setConverter(new StringConverter<>() {
            @Override public String toString(User u) { return u == null ? "" : u.getFullName(); }
            @Override public User fromString(String s) { return null; }
        });
    }

    @FXML
    public void handleBookAppointment() {
        User doctor = doctorComboBox.getValue();
        String notes = appointmentNotesField.getText().trim();
        if (doctor == null || appointmentDatePicker.getValue() == null) {
            showMsg("Please select a doctor and date.", "error"); return;
        }
        LocalDateTime dateTime = appointmentDatePicker.getValue().atTime(10, 0);
        try {
            patientService.bookAppointment(doctor.getId(), dateTime, notes);
            showMsg("Appointment booked! Status: PENDING", "success");
            appointmentDatePicker.setValue(null); appointmentNotesField.clear();
            refreshAppointments();
        } catch (Exception e) { showMsg("Error: " + e.getMessage(), "error"); }
    }

    @FXML public void handleRefresh() { refreshAll(); }

    @FXML
    public void handleLogout() { sessionManager.clearSession(); loadLogin(); }

    private void refreshAll() {
        recordsTable.setItems(FXCollections.observableArrayList(patientService.getMyRecords()));
        prescriptionsTable.setItems(FXCollections.observableArrayList(patientService.getMyPrescriptions()));
        refreshAppointments();
    }

    private void refreshAppointments() {
        appointmentsTable.setItems(FXCollections.observableArrayList(patientService.getMyAppointments()));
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

    private void showMsg(String text, String type) {
        bookMessageLabel.setText(text);
        bookMessageLabel.getStyleClass().removeAll("success-label", "error-label");
        bookMessageLabel.getStyleClass().add(type.equals("success") ? "success-label" : "error-label");
    }
}
