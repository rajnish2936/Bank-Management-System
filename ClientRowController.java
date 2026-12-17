package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Models.Client;
import com.vbank.Photos;
import com.vbank.Views;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

public class ClientRowController {

    @FXML private Label firstName;
    @FXML private Label lastName;
    @FXML private Label payee;
    @FXML private Label checking;
    @FXML private Label savings;
    @FXML private Label date;

    private Client client;
    private Runnable afterDelete;

    static Node create(Client client, Runnable afterDelete) {
        FXMLLoader loader = Views.loader("ClientRow");
        ClientRowController row = loader.getController();
        row.client = client;
        row.afterDelete = afterDelete;
        row.firstName.setText(client.firstName());
        row.lastName.setText(client.lastName());
        row.payee.setText(client.payeeAddress());
        row.checking.setText(client.checking() == null ? "-" : client.checking().number());
        row.savings.setText(client.savings() == null ? "-" : client.savings().number());
        row.date.setText(client.created().toString());
        return loader.getRoot();
    }

    @FXML
    private void downloadPhoto() {
        try {
            Photos.download(date.getScene().getWindow(), client.id(), client.payeeAddress());
        } catch (BankException e) {
            Views.error(e.getMessage());
        }
    }

    @FXML
    private void delete() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + client.payeeAddress() + " and all their accounts?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            BankDao.deleteClient(client.id());
            afterDelete.run();
        } catch (BankException e) {
            Views.error(e.getMessage());
        }
    }
}
