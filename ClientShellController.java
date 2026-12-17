package com.vbank.controllers;

import com.vbank.BankException;
import com.vbank.Session;
import com.vbank.Views;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

/** Client window: menu on the left, the selected page in the centre. */
public class ClientShellController {

    @FXML private BorderPane root;

    @FXML
    private void initialize() {
        showDashboard();
    }

    @FXML private void showDashboard() { open("Dashboard"); }
    @FXML private void showTransactions() { open("Transactions"); }
    @FXML private void showAccounts() { open("Accounts"); }
    @FXML private void showProfile() { open("Profile"); }
    @FXML private void report() { Views.popup("Report", Views.load("Report")); }
    @FXML private void logout() { Session.logout(); }

    private void open(String page) {
        try {
            root.setCenter(Views.load(page));
        } catch (BankException e) {
            Views.error(e.getMessage());
        }
    }
}
