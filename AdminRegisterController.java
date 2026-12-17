package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Views;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Shown only the first time, while no admin is registered. */
public class AdminRegisterController {

    @FXML private TextField username;
    @FXML private PasswordField password;
    @FXML private PasswordField confirm;
    @FXML private Label status;

    @FXML
    private void register() {
        try {
            String name = username.getText().trim();
            if (name.length() < 3 || name.length() > 50) {
                throw new BankException("Username needs 3 to 50 characters.");
            }
            if (password.getText().length() < 6) {
                throw new BankException("Password needs at least 6 characters.");
            }
            if (!password.getText().equals(confirm.getText())) {
                throw new BankException("Passwords do not match.");
            }
            BankDao.registerAdmin(name, password.getText());
            Views.show("Login");
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }
}
