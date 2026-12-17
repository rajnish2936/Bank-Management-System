package com.vbank.controllers;

import com.vbank.BankException;
import com.vbank.Session;
import com.vbank.Views;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

public class AdminShellController {

    @FXML private BorderPane root;

    @FXML
    private void initialize() {
        showCreateClient();
    }

    @FXML private void showCreateClient() { open("CreateClient"); }
    @FXML private void showClients() { open("Clients"); }
    @FXML private void showDeposit() { open("Deposit"); }
    @FXML private void showAdminAccount() { open("AdminAccount"); }
    @FXML private void logout() { Session.logout(); }

    private void open(String page) {
        try {
            root.setCenter(Views.load(page));
        } catch (BankException e) {
            Views.error(e.getMessage());
        }
    }
}
