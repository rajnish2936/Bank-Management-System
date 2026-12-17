package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

public class ReportController {

    @FXML private TextArea message;
    @FXML private Label status;

    @FXML
    private void submit() {
        try {
            String text = message.getText().trim();
            if (text.isEmpty() || text.length() > 1000) {
                throw new BankException("Write 1 to 1000 characters.");
            }
            BankDao.saveReport(Session.client().id(), text);
            message.clear();
            Status.success(status, "Thank you! Report saved.");
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }
}
