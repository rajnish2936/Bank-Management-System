package com.vbank;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Opens windows and loads FXML screens. */
public final class Views {

    private static Stage mainStage;

    private Views() {
    }

    public static FXMLLoader loader(String name) {
        FXMLLoader loader = new FXMLLoader(Views.class.getResource("fxml/" + name + ".fxml"));
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + name + ".fxml", e);
        }
        return loader;
    }

    public static Parent load(String name) {
        return loader(name).getRoot();
    }

    public static void start(Stage stage) {
        mainStage = stage;
        stage.setResizable(true);
        stage.setTitle("VBank");
        stage.getIcons().add(icon());
        String first = "Login";
        String problem = null;
        try {
            if (!BankDao.adminExists()) {
                first = "AdminRegister";
            }
        } catch (BankException e) {
            problem = e.getMessage();
        }
        show(first);
        stage.show();
        if (problem != null) {
            error(problem);
        }
    }

    /** Replaces the content of the main window. Every screen resizes with the window. */
    public static void show(String name) {
        Region root = (Region) load(name);
        if (mainStage.getScene() != null && (mainStage.isMaximized() || mainStage.isFullScreen())) {
            mainStage.getScene().setRoot(root); // stay maximized
        } else {
            mainStage.setScene(new Scene(root));
            mainStage.sizeToScene();
            mainStage.centerOnScreen();
        }
        // The smallest window size comes from minWidth/minHeight in each FXML file.
        mainStage.setMinWidth(root.getMinWidth() + 16);
        mainStage.setMinHeight(root.getMinHeight() + 39);
    }

    /** Opens a small popup window on top of the main window. */
    public static Stage popup(String title, Parent root) {
        Stage stage = new Stage();
        stage.initOwner(mainStage);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);
        stage.setTitle(title);
        stage.getIcons().add(icon());
        stage.setScene(new Scene(root));
        stage.show();
        return stage;
    }

    public static void error(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    private static Image icon() {
        return new Image(Views.class.getResourceAsStream("images/iconic.png"));
    }
}
