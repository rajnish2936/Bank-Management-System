package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Money;
import com.vbank.Photos;
import java.math.BigDecimal;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

public class CreateClientController {

    @FXML private TextField firstName;
    @FXML private TextField lastName;
    @FXML private TextField password;
    @FXML private CheckBox payeeCheck;
    @FXML private TextField payeeAddress;
    @FXML private CheckBox checkingCheck;
    @FXML private TextField checkingBalance;
    @FXML private CheckBox savingsCheck;
    @FXML private TextField savingsBalance;
    @FXML private Label status;
    @FXML private ImageView photoView;

    private Photos.Photo photo;

    @FXML
    private void initialize() {
        Photos.show(photoView, null);
        checkingBalance.disableProperty().bind(checkingCheck.selectedProperty().not());
        savingsBalance.disableProperty().bind(savingsCheck.selectedProperty().not());
        firstName.textProperty().addListener((obs, old, value) -> resetPayee());
        lastName.textProperty().addListener((obs, old, value) -> resetPayee());
    }

    @FXML
    private void choosePhoto() {
        try {
            Photos.Photo chosen = Photos.choose(photoView.getScene().getWindow());
            if (chosen != null) {
                photo = chosen;
                Photos.show(photoView, photo.small());
            }
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }

    private void resetPayee() {
        payeeCheck.setSelected(false);
        payeeAddress.clear();
    }

    @FXML
    private void generatePayee() {
        try {
            if (!payeeCheck.isSelected()) {
                payeeAddress.clear();
                return;
            }
            checkNames();
            payeeAddress.setText(BankDao.newPayeeAddress(firstName.getText().trim(), lastName.getText().trim()));
            status.setText("");
        } catch (BankException e) {
            payeeCheck.setSelected(false);
            Status.failure(status, e.getMessage());
        }
    }

    private void checkNames() {
        String first = firstName.getText().trim();
        String last = lastName.getText().trim();
        if (first.isEmpty() || last.isEmpty() || first.length() > 50 || last.length() > 50) {
            throw new BankException("Enter first name and last name (50 letters maximum).");
        }
    }

    @FXML
    private void create() {
        try {
            checkNames();
            if (password.getText().length() < 6) {
                throw new BankException("Password needs at least 6 characters.");
            }
            if (!payeeCheck.isSelected()) {
                throw new BankException("Tick the Payee Address box.");
            }
            if (!checkingCheck.isSelected() && !savingsCheck.isSelected()) {
                throw new BankException("Add at least one account.");
            }
            BigDecimal checking = checkingCheck.isSelected() ? Money.parse(checkingBalance.getText(), true) : null;
            BigDecimal savings = savingsCheck.isSelected() ? Money.parse(savingsBalance.getText(), true) : null;
            BankDao.createClient(firstName.getText().trim(), lastName.getText().trim(), password.getText(),
                    payeeAddress.getText(), checking, savings, photo);
            photo = null;
            Photos.show(photoView, null);
            firstName.clear();
            lastName.clear();
            password.clear();
            checkingCheck.setSelected(false);
            savingsCheck.setSelected(false);
            checkingBalance.clear();
            savingsBalance.clear();
            Status.success(status, "Client Created Successfully!");
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }
}
