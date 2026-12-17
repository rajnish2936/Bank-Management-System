package com.vbank;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 *
 * @author Administrator
 */
public class App {

    public static class Window extends Application {

        @Override
        public void start(Stage stage) {
            Views.start(stage);
        }
    }

    public static void main(String[] args) {
        Application.launch(Window.class, args);
    }
}
