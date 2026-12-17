package com.vbank.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MessageController {

    @FXML private Label text;

    void setText(String value) {
        text.setText(value);
    }
}
