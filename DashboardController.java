package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Models.Account;
import com.vbank.Models.Client;
import com.vbank.Money;
import com.vbank.Photos;
import com.vbank.Session;
import java.math.BigDecimal;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.scene.layout.VBox;

public class DashboardController {

    @FXML
    private ImageView photoView;
    @FXML
    private Label greeting;
    @FXML
    private Label today;
    @FXML
    private Label checkingBalance;
    @FXML
    private Label checkingNumber;
    @FXML
    private Label savingsBalance;
    @FXML
    private Label savingsNumber;
    @FXML
    private Label income;
    @FXML
    private Label expenses;
    @FXML
    private VBox latest;
    @FXML
    private TextField payeeField;
    @FXML
    private TextField amountField;
    @FXML
    private TextArea messageField;
    @FXML
    private Label status;

    @FXML
    private void initialize() {
        Photos.show(photoView, BankDao.photo(Session.client().id()));
        photoView.setClip(new Circle(28, 28, 28));
        refresh();
    }

    private void refresh() {
        Client client = Session.client();
        greeting.setText("Welcome, " + client.firstName());
        today.setText("Today, " + LocalDate.now());
        show(client.checking(), checkingBalance, checkingNumber);
        show(client.savings(), savingsBalance, savingsNumber);
        BigDecimal[] totals = BankDao.summary(client.payeeAddress());
        income.setText("+ ₹" + Money.format(totals[0]));
        expenses.setText("- ₹" + Money.format(totals[1]));
        TransactionRowController.fill(latest, BankDao.transactions(client.payeeAddress(), 4), client.payeeAddress());
    }

    private void show(Account account, Label balance, Label number) {
        balance.setText(account == null ? "No account" : "₹" + Money.format(account.balance()));
        number.setText(account == null ? "" : "**** **** ****  " + account.number());
    }

    @FXML
    private void sendMoney() {
        try {
            String payee = payeeField.getText().trim();
            BigDecimal amount = Money.parse(amountField.getText(), false);
            String message = messageField.getText().trim();
            if (message.length() > 255) {
                throw new BankException("Message is too long (255 letters maximum).");
            }
            BankDao.sendMoney(Session.client().id(), payee, amount, message);
            payeeField.clear();
            amountField.clear();
            messageField.clear();
            refresh();
            Status.success(status, "Money sent successfully!");
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }
}
