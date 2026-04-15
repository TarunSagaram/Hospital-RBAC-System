package com.hospital.rbac.controller;

import com.hospital.rbac.model.Role;
import com.hospital.rbac.model.User;
import com.hospital.rbac.service.AuthService;
import com.hospital.rbac.util.SessionManager;
import com.hospital.rbac.util.SpringContext;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * LoginController — MVC Controller for the Login/Registration screen.
 */
@Component
public class LoginController {

    private final AuthService authService;
    private final SessionManager sessionManager;

    @Autowired
    public LoginController(AuthService authService, SessionManager sessionManager) {
        this.authService = authService;
        this.sessionManager = sessionManager;
    }

    @FXML private TextField loginUsernameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Label loginMessageLabel;
    @FXML private Button loginButton;

    @FXML private TextField regUsernameField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField regConfirmPasswordField;
    @FXML private TextField regFullNameField;
    @FXML private TextField regEmailField;
    @FXML private ComboBox<String> regRoleComboBox;
    @FXML private Label regMessageLabel;

    @FXML private TabPane tabPane;

    @FXML
    public void initialize() {
        regRoleComboBox.getItems().addAll("PATIENT", "DOCTOR", "NURSE");
        regRoleComboBox.setValue("PATIENT");
    }

    @FXML
    public void handleLogin() {
        String username = loginUsernameField.getText().trim();
        String password = loginPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage(loginMessageLabel, "Please enter username and password.", "error");
            return;
        }
        try {
            User user = authService.login(username, password);
            sessionManager.setCurrentUser(user);
            loadDashboard(user.getRole());
        } catch (IllegalArgumentException e) {
            showMessage(loginMessageLabel, e.getMessage(), "error");
        }
    }

    @FXML
    public void handleRegister() {
        String username = regUsernameField.getText().trim();
        String password = regPasswordField.getText();
        String confirm  = regConfirmPasswordField.getText();
        String fullName = regFullNameField.getText().trim();
        String email    = regEmailField.getText().trim();
        String roleStr  = regRoleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            showMessage(regMessageLabel, "Please fill in all required fields.", "error"); return;
        }
        if (!password.equals(confirm)) {
            showMessage(regMessageLabel, "Passwords do not match.", "error"); return;
        }
        if (password.length() < 6) {
            showMessage(regMessageLabel, "Password must be at least 6 characters.", "error"); return;
        }
        try {
            Role role = Role.valueOf(roleStr);
            authService.register(username, password, role, fullName, email);
            showMessage(regMessageLabel, "Registration successful! Please log in.", "success");
            clearRegisterForm();
            tabPane.getSelectionModel().selectFirst();
        } catch (IllegalArgumentException e) {
            showMessage(regMessageLabel, e.getMessage(), "error");
        }
    }

    private void loadDashboard(Role role) {
        try {
            String fxmlPath = switch (role) {
                case DOCTOR  -> "/fxml/DoctorDashboard.fxml";
                case NURSE   -> "/fxml/NurseDashboard.fxml";
                case PATIENT -> "/fxml/PatientDashboard.fxml";
                case ADMIN   -> "/fxml/AdminDashboard.fxml";
            };
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(SpringContext.getContext()::getBean);
            Parent root = loader.load();
            Scene scene = new Scene(root, 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/styles/styles.css").toExternalForm());
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Hospital RBAC — " + role.name() + " Dashboard");
            stage.setMaximized(true);
        } catch (Exception e) {
            showMessage(loginMessageLabel, "Failed to load dashboard: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }

    private void clearRegisterForm() {
        regUsernameField.clear(); regPasswordField.clear();
        regConfirmPasswordField.clear(); regFullNameField.clear();
        regEmailField.clear(); regRoleComboBox.setValue("PATIENT");
    }

    private void showMessage(Label label, String text, String type) {
        label.setText(text);
        label.getStyleClass().removeAll("success-label", "error-label");
        label.getStyleClass().add(type.equals("success") ? "success-label" : "error-label");
    }
}
