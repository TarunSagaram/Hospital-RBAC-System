package com.hospital.rbac.controller;

import com.hospital.rbac.model.*;
import com.hospital.rbac.service.DoctorService;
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

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DoctorController — JavaFX Controller for the Doctor Dashboard.
 */
@Component
public class DoctorController {

    private final DoctorService doctorService;
    private final SessionManager sessionManager;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    @Autowired
    public DoctorController(DoctorService doctorService, SessionManager sessionManager) {
        this.doctorService = doctorService;
        this.sessionManager = sessionManager;
    }

    @FXML private Label welcomeLabel;

    @FXML private TableView<PatientRecord> recordsTable;
    @FXML private TableColumn<PatientRecord, String> recPatientCol;
    @FXML private TableColumn<PatientRecord, String> recDiagnosisCol;
    @FXML private TableColumn<PatientRecord, String> recTreatmentCol;
    @FXML private TableColumn<PatientRecord, String> recDateCol;

    @FXML private ComboBox<User> patientComboBox;
    @FXML private TextField diagnosisField;
    @FXML private TextField treatmentField;
    @FXML private TextArea notesArea;
    @FXML private Label recordMessageLabel;

    @FXML private TableView<Prescription> prescriptionsTable;
    @FXML private TableColumn<Prescription, String> presPatientCol;
    @FXML private TableColumn<Prescription, String> presMedCol;
    @FXML private TableColumn<Prescription, String> presDosageCol;
    @FXML private TableColumn<Prescription, String> presDateCol;

    @FXML private ComboBox<User> presPatientComboBox;
    @FXML private TextField medicationField;
    @FXML private TextField dosageField;
    @FXML private TextField instructionsField;
    @FXML private Label prescriptionMessageLabel;

    @FXML private TableView<Appointment> appointmentsTable;
    @FXML private TableColumn<Appointment, String> apptPatientCol;
    @FXML private TableColumn<Appointment, String> apptDateCol;
    @FXML private TableColumn<Appointment, String> apptStatusCol;
    @FXML private Label appointmentMessageLabel;

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + sessionManager.getCurrentUser().getFullName());
        setupRecordsTable();
        setupPrescriptionsTable();
        setupAppointmentsTable();
        loadPatients();
        refreshAll();
    }

    private void setupRecordsTable() {
        recPatientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getFullName()));
        recDiagnosisCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDiagnosis()));
        recTreatmentCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTreatment() != null ? c.getValue().getTreatment() : ""));
        recDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAt().format(FMT)));
    }

    private void setupPrescriptionsTable() {
        presPatientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getFullName()));
        presMedCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedication()));
        presDosageCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDosage()));
        presDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrescribedAt().format(FMT)));
    }

    private void setupAppointmentsTable() {
        apptPatientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getFullName()));
        apptDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getScheduledAt().format(FMT)));
        apptStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
    }

    private void loadPatients() {
        List<User> patients = doctorService.getAllPatients();
        StringConverter<User> conv = userConverter();
        patientComboBox.setItems(FXCollections.observableArrayList(patients));
        presPatientComboBox.setItems(FXCollections.observableArrayList(patients));
        patientComboBox.setConverter(conv);
        presPatientComboBox.setConverter(conv);
    }

    @FXML
    public void handleAddRecord() {
        User patient = patientComboBox.getValue();
        String diagnosis = diagnosisField.getText().trim();
        String treatment = treatmentField.getText().trim();
        String notes = notesArea.getText().trim();
        if (patient == null || diagnosis.isEmpty()) {
            showMsg(recordMessageLabel, "Patient and Diagnosis are required.", "error"); return;
        }
        try {
            doctorService.addPatientRecord(patient, diagnosis, treatment, notes);
            showMsg(recordMessageLabel, "Medical record added successfully.", "success");
            diagnosisField.clear(); treatmentField.clear(); notesArea.clear();
            refreshAllRecords();
        } catch (Exception e) { showMsg(recordMessageLabel, "Error: " + e.getMessage(), "error"); }
    }

    @FXML
    public void handlePrescribe() {
        User patient = presPatientComboBox.getValue();
        String med = medicationField.getText().trim();
        String dos = dosageField.getText().trim();
        String instr = instructionsField.getText().trim();
        if (patient == null || med.isEmpty() || dos.isEmpty()) {
            showMsg(prescriptionMessageLabel, "Patient, Medication and Dosage are required.", "error"); return;
        }
        try {
            doctorService.prescribeMedication(patient, med, dos, instr);
            showMsg(prescriptionMessageLabel, "Prescription added successfully.", "success");
            medicationField.clear(); dosageField.clear(); instructionsField.clear();
            refreshAllPrescriptions();
        } catch (Exception e) { showMsg(prescriptionMessageLabel, "Error: " + e.getMessage(), "error"); }
    }

    @FXML
    public void handleCancelAppointment() {
        Appointment selected = appointmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showMsg(appointmentMessageLabel, "Please select an appointment.", "error"); return; }
        if (selected.getStatus() == Appointment.AppointmentStatus.CANCELLED) {
            showMsg(appointmentMessageLabel, "Already cancelled.", "error"); return;
        }
        try {
            doctorService.cancelAppointment(selected.getId());
            showMsg(appointmentMessageLabel, "Appointment cancelled.", "success");
            refreshAllAppointments();
        } catch (Exception e) { showMsg(appointmentMessageLabel, "Error: " + e.getMessage(), "error"); }
    }

    @FXML public void handleRefresh() { refreshAll(); }

    @FXML
    public void handleLogout() { sessionManager.clearSession(); loadLogin(); }

    private void refreshAll() { refreshAllRecords(); refreshAllPrescriptions(); refreshAllAppointments(); }

    private void refreshAllRecords() {
        recordsTable.setItems(FXCollections.observableArrayList(doctorService.getAllPatientRecords()));
    }
    private void refreshAllPrescriptions() {
        prescriptionsTable.setItems(FXCollections.observableArrayList(doctorService.getMyPrescriptions()));
    }
    private void refreshAllAppointments() {
        appointmentsTable.setItems(FXCollections.observableArrayList(doctorService.getMyAppointments()));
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

    private void showMsg(Label lbl, String text, String type) {
        lbl.setText(text);
        lbl.getStyleClass().removeAll("success-label", "error-label");
        lbl.getStyleClass().add(type.equals("success") ? "success-label" : "error-label");
    }
}
