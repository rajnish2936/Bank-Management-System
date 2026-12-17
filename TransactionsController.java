package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.Models.Client;
import com.vbank.Session;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;

public class TransactionsController {

    @FXML private VBox list;

    @FXML
    private void initialize() {
        Client client = Session.client();
        TransactionRowController.fill(list, BankDao.transactions(client.payeeAddress(), 500), client.payeeAddress());
    }
}
