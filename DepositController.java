package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Models.Client;
import com.vbank.Money;
import java.math.BigDecimal;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class DepositController {

    @FXML private TextField searchField;
    @FXML private VBox result;
    @FXML private TextField amountField;
    @FXML private Label status;

    private Client selected;

    @FXML
    private void search() {
        try {
            result.getChildren().clear();
            status.setText("");
            selected = BankDao.findClient(searchField.getText().trim());
            if (selected == null) {
                Status.failure(status, "No client has that payee address.");
                return;
            }
            result.getChildren().add(ClientRowController.create(selected, () -> {
                selected = null;
                result.getChildren().clear();
            }));
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }

    @FXML
    private void deposit() {
        try {
            if (selected == null) {
                throw new BankException("Search for a client first.");
            }
            BigDecimal amount = Money.parse(amountField.getText(), false);
            BankDao.deposit(selected.id(), amount);
            amountField.clear();
            Status.success(status, "₹" + Money.format(amount) + " deposited to " + selected.payeeAddress());
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }
}
