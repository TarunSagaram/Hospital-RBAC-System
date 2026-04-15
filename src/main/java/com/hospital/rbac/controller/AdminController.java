package com.hospital.rbac.controller;

import com.hospital.rbac.model.*;
import com.hospital.rbac.service.AdminService;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * AdminController — JavaFX Controller for the Admin Dashboard.
 */
@Component
public class AdminController {

    private final AdminService adminService;
    private final SessionManager sessionManager;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    @Autowired
    public AdminController(AdminService adminService, SessionManager sessionManager) {
        this.adminService = adminService;
        this.sessionManager = sessionManager;
    }

    @FXML private Label welcomeLabel;

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> userIdCol;
    @FXML private TableColumn<User, String> userNameCol;
    @FXML private TableColumn<User, String> userFullNameCol;
    @FXML private TableColumn<User, String> userRoleCol;
    @FXML private TableColumn<User, String> userEmailCol;
    @FXML private TableColumn<User, String> userStatusCol;
    @FXML private Label userMessageLabel;

    @FXML private TextField newUsernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private TextField newFullNameField;
    @FXML private TextField newEmailField;
    @FXML private ComboBox<String> newRoleComboBox;

    @FXML private TableView<User> roleUsersTable;
    @FXML private TableColumn<User, String> roleUserNameCol;
    @FXML private TableColumn<User, String> roleCurrentRoleCol;
    @FXML private ComboBox<String> newRoleAssignComboBox;
    @FXML private Label roleMessageLabel;

    @FXML private TableView<ActivityLog> logsTable;
    @FXML private TableColumn<ActivityLog, String> logUserCol;
    @FXML private TableColumn<ActivityLog, String> logActionCol;
    @FXML private TableColumn<ActivityLog, String> logDetailsCol;
    @FXML private TableColumn<ActivityLog, String> logTimeCol;

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + sessionManager.getCurrentUser().getFullName());
        newRoleComboBox.getItems().addAll("ADMIN", "DOCTOR", "NURSE", "PATIENT");
        newRoleComboBox.setValue("PATIENT");
        newRoleAssignComboBox.getItems().addAll("ADMIN", "DOCTOR", "NURSE", "PATIENT");
        newRoleAssignComboBox.setValue("DOCTOR");
        setupUsersTable();
        setupRoleTable();
        setupLogsTable();
        refreshAll();
    }

    private void setupUsersTable() {
        userIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId().toString()));
        userNameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        userFullNameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        userRoleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().name()));
        userEmailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail() != null ? c.getValue().getEmail() : ""));
        userStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Active" : "Inactive"));
    }

    private void setupRoleTable() {
        roleUserNameCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getUsername() + " (" + c.getValue().getFullName() + ")"));
        roleCurrentRoleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().name()));
    }

    private void setupLogsTable() {
        logUserCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getUser() != null ? c.getValue().getUser().getUsername() : "system"));
        logActionCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAction()));
        logDetailsCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetails() != null ? c.getValue().getDetails() : ""));
        logTimeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTimestamp().format(FMT)));
    }

    @FXML
    public void handleCreateUser() {
        String uname = newUsernameField.getText().trim();
        String pass  = newPasswordField.getText();
        String full  = newFullNameField.getText().trim();
        String email = newEmailField.getText().trim();
        String roleStr = newRoleComboBox.getValue();
        if (uname.isEmpty() || pass.isEmpty() || full.isEmpty()) {
            showUserMsg("Username, Password and Full Name are required.", "error"); return;
        }
        try {
            adminService.createUser(uname, pass, Role.valueOf(roleStr), full, email);
            showUserMsg("User '" + uname + "' created with role " + roleStr, "success");
            newUsernameField.clear(); newPasswordField.clear(); newFullNameField.clear(); newEmailField.clear();
            refreshUsers();
        } catch (Exception e) { showUserMsg("Error: " + e.getMessage(), "error"); }
    }

    @FXML
    public void handleDeactivateUser() {
        User sel = usersTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showUserMsg("Select a user first.", "error"); return; }
        if (sel.getId().equals(sessionManager.getCurrentUser().getId())) {
            showUserMsg("Cannot deactivate your own account.", "error"); return;
        }
        try {
            adminService.deactivateUser(sel.getId());
            showUserMsg("User '" + sel.getUsername() + "' deactivated.", "success");
            refreshUsers();
        } catch (Exception e) { showUserMsg("Error: " + e.getMessage(), "error"); }
    }

    @FXML
    public void handleActivateUser() {
        User sel = usersTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showUserMsg("Select a user first.", "error"); return; }
        try {
            adminService.activateUser(sel.getId());
            showUserMsg("User '" + sel.getUsername() + "' activated.", "success");
            refreshUsers();
        } catch (Exception e) { showUserMsg("Error: " + e.getMessage(), "error"); }
    }

    @FXML
    public void handleDeleteUser() {
        User sel = usersTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showUserMsg("Select a user first.", "error"); return; }
        if (sel.getId().equals(sessionManager.getCurrentUser().getId())) {
            showUserMsg("Cannot delete your own account.", "error"); return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete user '" + sel.getUsername() + "'? This cannot be undone.", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    adminService.deleteUser(sel.getId());
                    showUserMsg("User deleted.", "success");
                    refreshUsers();
                } catch (Exception e) { showUserMsg("Error: " + e.getMessage(), "error"); }
            }
        });
    }

    @FXML
    public void handleAssignRole() {
        User sel = roleUsersTable.getSelectionModel().getSelectedItem();
        String roleStr = newRoleAssignComboBox.getValue();
        if (sel == null) { showRoleMsg("Select a user first.", "error"); return; }
        try {
            adminService.updateUserRole(sel.getId(), Role.valueOf(roleStr));
            showRoleMsg("Role updated to " + roleStr + " for " + sel.getUsername(), "success");
            refreshUsers();
        } catch (Exception e) { showRoleMsg("Error: " + e.getMessage(), "error"); }
    }

    @FXML public void handleRefresh() { refreshAll(); }

    @FXML
    public void handleLogout() { sessionManager.clearSession(); loadLogin(); }

    private void refreshAll() {
        refreshUsers();
        logsTable.setItems(FXCollections.observableArrayList(adminService.getAllActivityLogs()));
    }

    private void refreshUsers() {
        var users = adminService.getAllUsers();
        usersTable.setItems(FXCollections.observableArrayList(users));
        roleUsersTable.setItems(FXCollections.observableArrayList(users));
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

    private void showUserMsg(String text, String type) {
        userMessageLabel.setText(text);
        userMessageLabel.getStyleClass().removeAll("success-label", "error-label");
        userMessageLabel.getStyleClass().add(type.equals("success") ? "success-label" : "error-label");
    }

    private void showRoleMsg(String text, String type) {
        roleMessageLabel.setText(text);
        roleMessageLabel.getStyleClass().removeAll("success-label", "error-label");
        roleMessageLabel.getStyleClass().add(type.equals("success") ? "success-label" : "error-label");
    }
}
