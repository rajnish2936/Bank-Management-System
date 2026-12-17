package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.Models.Client;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;

public class ClientsController {

    @FXML private VBox list;

    @FXML
    private void initialize() {
        list.getChildren().clear();
        for (Client client : BankDao.clients()) {
            list.getChildren().add(ClientRowController.create(client, this::initialize));
        }
    }
}
