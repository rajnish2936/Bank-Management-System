package com.vbank.controllers;

import com.vbank.Models.Transaction;
import com.vbank.Money;
import com.vbank.Views;
import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.SVGPath;

public class TransactionRowController {

    @FXML private SVGPath inArrow;
    @FXML private SVGPath outArrow;
    @FXML private Label date;
    @FXML private Label sender;
    @FXML private Label receiver;
    @FXML private Label amount;

    private Transaction transaction;

    static void fill(Pane list, List<Transaction> transactions, String myAddress) {
        list.getChildren().clear();
        for (Transaction t : transactions) {
            FXMLLoader loader = Views.loader("TransactionRow");
            TransactionRowController row = loader.getController();
            row.set(t, myAddress);
            list.getChildren().add(loader.getRoot());
        }
        if (transactions.isEmpty()) {
            list.getChildren().add(new Label("No transactions yet."));
        }
    }

    private void set(Transaction t, String myAddress) {
        transaction = t;
        boolean incoming = t.receiver().equals(myAddress);
        inArrow.getStyleClass().add(incoming ? "arrow-in" : "arrow-off");
        outArrow.getStyleClass().add(incoming ? "arrow-off" : "arrow-out");
        date.setText(t.date().toString());
        sender.setText(t.sender());
        receiver.setText(t.receiver());
        amount.setText("₹ " + Money.format(t.amount()));
    }

    @FXML
    private void showMessage() {
        FXMLLoader loader = Views.loader("Message");
        MessageController popup = loader.getController();
        String text = transaction.message() == null || transaction.message().isBlank()
                ? "(no message)" : transaction.message();
        popup.setText(transaction.sender() + ": " + text);
        Views.popup("Message", loader.getRoot());
    }
}
