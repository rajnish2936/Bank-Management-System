package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Session;
import com.vbank.Views;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private ChoiceBox<String> accountType;
    @FXML private Label userLabel;
    @FXML private TextField userField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        accountType.getItems().setAll("CLIENT", "ADMIN");
        accountType.setValue("CLIENT");
        accountType.valueProperty().addListener((obs, old, type) -> {
            userLabel.setText(type.equals("ADMIN") ? "Username:" : "Payee Address:");
            userField.clear();
            passwordField.clear();
            errorLabel.setText("");
        });
    }

    @FXML
    private void login() {
        String user = userField.getText().trim();
        String password = passwordField.getText();
        try {
            if (accountType.getValue().equals("ADMIN")) {
                if (BankDao.adminLogin(user, password)) {
                    Session.loginAdmin(user);
                    Views.show("AdminShell");
                    return;
                }
            } else {
                int id = BankDao.clientLogin(user, password);
                if (id != 0) {
                    Session.login(id);
                    Views.show("ClientShell");
                    return;
                }
            }
            errorLabel.setText("No Such Login Credentials.");
        } catch (BankException e) {
            Views.error(e.getMessage());
        }
    }
}
