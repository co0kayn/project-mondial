package com.mondial2030;

import com.mondial2030.config.HibernateUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class FxApplication extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Initialize Hibernate
        System.out.println("\n[INFO] Initializing Hibernate SessionFactory...");
        HibernateUtil.getSessionFactory();
        System.out.println("[INFO] Hibernate initialized successfully!");

        // Load FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TicketingView.fxml"));
        Parent root = loader.load();

        // Set up the primary stage
        primaryStage.setTitle("Mondial 2030 Ticketing");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    @Override
    public void stop() {
        System.out.println("\n[INFO] Shutting down...");
        HibernateUtil.shutdown();
        System.out.println("[INFO] Application terminated.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}