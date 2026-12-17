package com.vbank.controllers;

import com.vbank.BankDao;
import com.vbank.BankException;
import com.vbank.Models.Client;
import com.vbank.Photos;
import com.vbank.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.image.ImageView;

public class ProfileController {

    @FXML private ImageView photoView;
    @FXML private Label name;
    @FXML private Label payee;
    @FXML private Label joined;
    @FXML private PasswordField oldPassword;
    @FXML private PasswordField newPassword;
    @FXML private PasswordField confirmPassword;
    @FXML private Label status;

    @FXML
    private void initialize() {
        Client client = Session.client();
        name.setText(client.firstName() + " " + client.lastName());
        payee.setText(client.payeeAddress());
        joined.setText(client.created().toString());
        Photos.show(photoView, BankDao.photo(client.id()));
    }

    @FXML
    private void changePhoto() {
        try {
            Photos.Photo chosen = Photos.choose(photoView.getScene().getWindow());
            if (chosen != null) {
                BankDao.savePhoto(Session.client().id(), chosen);
                Photos.show(photoView, chosen.small());
                Status.success(status, "Photo saved!");
            }
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }

    @FXML
    private void downloadPhoto() {
        try {
            Client client = Session.client();
            if (Photos.download(photoView.getScene().getWindow(), client.id(), client.payeeAddress())) {
                Status.success(status, "Photo downloaded!");
            }
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }

    @FXML
    private void changePassword() {
        try {
            if (newPassword.getText().length() < 6) {
                throw new BankException("New password needs at least 6 characters.");
            }
            if (!newPassword.getText().equals(confirmPassword.getText())) {
                throw new BankException("New passwords do not match.");
            }
            BankDao.changePassword(Session.client().id(), oldPassword.getText(), newPassword.getText());
            oldPassword.clear();
            newPassword.clear();
            confirmPassword.clear();
            Status.success(status, "Password changed successfully!");
        } catch (BankException e) {
            Status.failure(status, e.getMessage());
        }
    }
}
