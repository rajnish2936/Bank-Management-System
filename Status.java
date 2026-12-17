package com.vbank.controllers;

import javafx.scene.control.Label;

/** Blue text for success, red text for errors. */
final class Status {

    private Status() {
    }

    static void success(Label label, String text) {
        label.getStyleClass().remove("error");
        label.getStyleClass().add("success");
        label.setText(text);
    }

    static void failure(Label label, String text) {
        label.getStyleClass().remove("success");
        label.getStyleClass().add("error");
        label.setText(text);
    }
}
