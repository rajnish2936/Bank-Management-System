package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Only reachable after an admin login. */
public class AdminAccountController {

    @FXML private TextField username;
    @FXML private PasswordField currentPassword;
    @FXML private PasswordField newPassword;
    @FXML private PasswordField confirmPassword;
    @FXML private Label status;

    @FXML
    private void initialize() {
        username.setText(Session.adminName());
    }

    @FXML
    private void save() {
        try {
            String name = username.getText().trim();
            String current = currentPassword.getText();
            String changed = newPassword.getText();
            if (name.length() < 3 || name.length() > 50) {
                throw new BankException("Username needs 3 to 50 characters.");
            }
            if (!changed.isEmpty() && changed.length() < 6) {
                throw new BankException("New password needs at least 6 characters.");
            }
            if (!changed.equals(confirmPassword.getText())) {
                throw new BankException("New passwords do not match.");
            }
            // An empty new password means: keep the current one.
            BankDao.updateAdmin(Session.adminName(), current, name, changed.isEmpty() ? current : changed);
            Session.loginAdmin(name);
            currentPassword.clear();
            newPassword.clear();
            confirmPassword.clear();
            Status.success(status, "Admin details saved!");
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }
}
