package com.mondial2030;

import com.mondial2030.config.HibernateUtil;
import com.mondial2030.controller.FxMainController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX Application for Mondial 2030 Ticketing System
 * Renders the web pages inside JavaFX using WebView
 */
public class FxApplication extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // Initialize Hibernate
        System.out.println("\n[INFO] Initializing Hibernate SessionFactory...");
        HibernateUtil.getSessionFactory();
        System.out.println("[INFO] Hibernate initialized successfully!");

        // Initialize Services
        TicketingApplication.init();

        // Start the embedded server
        System.out.println("[INFO] Starting embedded server...");
        EmbeddedServer.start();

        // Create the main controller and scene
        FxMainController mainController = new FxMainController();
        Scene scene = new Scene(mainController.getRoot(), 1400, 900);
        
        // Apply custom stylesheet
        String css = getClass().getResource("/fxml/fx-style.css").toExternalForm();
        scene.getStylesheets().add(css);

        // Set up the primary stage
        primaryStage.setTitle("Mondial 2030 - World Cup Ticketing");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();

        // Navigate to home page
        mainController.navigateTo("index.html");
    }

    @Override
    public void stop() {
        System.out.println("\n[INFO] Shutting down...");
        EmbeddedServer.stop();
        HibernateUtil.shutdown();
        System.out.println("[INFO] Application terminated.");
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}