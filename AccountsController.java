package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Models.Client;
import com.vbank.Money;
import com.vbank.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AccountsController {

    @FXML private Label checkingNumber;
    @FXML private Label checkingLimit;
    @FXML private Label checkingDate;
    @FXML private Label checkingBalance;
    @FXML private Label savingsNumber;
    @FXML private Label savingsLimit;
    @FXML private Label savingsDate;
    @FXML private Label savingsBalance;
    @FXML private TextField toSavingsField;
    @FXML private TextField toCheckingField;
    @FXML private Label status;

    @FXML
    private void initialize() {
        Client client = Session.client();
        if (client.checking() != null) {
            checkingNumber.setText(client.checking().number());
            checkingLimit.setText(client.checking().limit().intValue() + " per day");
            checkingDate.setText(client.checking().created().toString());
            checkingBalance.setText("₹" + Money.format(client.checking().balance()));
        }
        if (client.savings() != null) {
            savingsNumber.setText(client.savings().number());
            savingsLimit.setText("₹" + Money.format(client.savings().limit()));
            savingsDate.setText(client.savings().created().toString());
            savingsBalance.setText("₹" + Money.format(client.savings().balance()));
        }
    }

    @FXML
    private void moveToSavings() {
        move(toSavingsField, true);
    }

    @FXML
    private void moveToChecking() {
        move(toCheckingField, false);
    }

    private void move(TextField field, boolean toSavings) {
        try {
            BankDao.moveFunds(Session.client().id(), toSavings, Money.parse(field.getText(), false));
            field.clear();
            initialize();
            Status.success(status, "Transfer successful!");
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }
}
