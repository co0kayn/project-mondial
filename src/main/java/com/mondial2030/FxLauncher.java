package com.mondial2030;

import com.mondial2030.config.HibernateUtil;
import com.mondial2030.controller.FxMainController;
import com.mondial2030.controller.NativeFxController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * JavaFX Application Launcher for Mondial 2030 Ticketing System
 * Offers choice between WebView (HTML pages) and Native JavaFX UI
 */
public class FxLauncher extends Application {

    private static Stage primaryStage;
    private static boolean useWebView = true;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // Initialize Hibernate
        System.out.println("\n[INFO] Initializing Hibernate SessionFactory...");
        HibernateUtil.getSessionFactory();
        System.out.println("[INFO] Hibernate initialized successfully!");

        // Initialize Services
        TicketingApplication.init();

        // Show mode selection
        showModeSelection();
    }

    private void showModeSelection() {
        VBox root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.setStyle("-fx-background-color: #0a0a0f;");

        Label logo = new Label("⚽ MONDIAL 2030");
        logo.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #00d4aa;");

        Label title = new Label("World Cup Ticketing System");
        title.setStyle("-fx-font-size: 24px; -fx-text-fill: white;");

        Label subtitle = new Label("Choose your interface mode:");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: rgba(255, 255, 255, 0.7);");

        // WebView Mode Button
        VBox webViewOption = new VBox(8);
        webViewOption.setAlignment(Pos.CENTER);
        webViewOption.setPadding(new Insets(20));
        webViewOption.setStyle("-fx-background-color: rgba(0, 212, 170, 0.1); " +
                "-fx-background-radius: 16; -fx-border-color: #00d4aa; " +
                "-fx-border-radius: 16; -fx-border-width: 2;");
        webViewOption.setMaxWidth(400);

        Label webViewTitle = new Label("🌐 Web Mode (Recommended)");
        webViewTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #00d4aa;");

        Label webViewDesc = new Label("Uses WebView to render the original HTML/CSS pages.\n" +
                "Full styling and animations. Requires embedded server.");
        webViewDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: rgba(255, 255, 255, 0.7); " +
                "-fx-text-alignment: center;");
        webViewDesc.setWrapText(true);

        Button webViewBtn = new Button("Launch Web Mode");
        webViewBtn.setStyle("-fx-background-color: #00d4aa; -fx-text-fill: #0a0a0f; " +
                "-fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-padding: 12 30 12 30; -fx-background-radius: 8; -fx-cursor: hand;");
        webViewBtn.setOnAction(e -> launchWebViewMode());

        webViewOption.getChildren().addAll(webViewTitle, webViewDesc, webViewBtn);

        // Native Mode Button
        VBox nativeOption = new VBox(8);
        nativeOption.setAlignment(Pos.CENTER);
        nativeOption.setPadding(new Insets(20));
        nativeOption.setStyle("-fx-background-color: rgba(255, 215, 0, 0.1); " +
                "-fx-background-radius: 16; -fx-border-color: #ffd700; " +
                "-fx-border-radius: 16; -fx-border-width: 2;");
        nativeOption.setMaxWidth(400);

        Label nativeTitle = new Label("🖥️ Native JavaFX Mode");
        nativeTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffd700;");

        Label nativeDesc = new Label("Pure JavaFX UI with native controls.\n" +
                "Faster startup, no web dependencies.");
        nativeDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: rgba(255, 255, 255, 0.7); " +
                "-fx-text-alignment: center;");
        nativeDesc.setWrapText(true);

        Button nativeBtn = new Button("Launch Native Mode");
        nativeBtn.setStyle("-fx-background-color: #ffd700; -fx-text-fill: #0a0a0f; " +
                "-fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-padding: 12 30 12 30; -fx-background-radius: 8; -fx-cursor: hand;");
        nativeBtn.setOnAction(e -> launchNativeMode());

        nativeOption.getChildren().addAll(nativeTitle, nativeDesc, nativeBtn);

        root.getChildren().addAll(logo, title, subtitle, webViewOption, nativeOption);

        Scene scene = new Scene(root, 600, 550);
        primaryStage.setTitle("Mondial 2030 - Launcher");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void launchWebViewMode() {
        useWebView = true;

        // Start the embedded server for WebView mode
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

        // Navigate to home page
        mainController.navigateTo("index.html");
    }

    private void launchNativeMode() {
        useWebView = false;

        // Create the native controller and scene
        NativeFxController nativeController = new NativeFxController();
        Scene scene = new Scene(nativeController.getRoot(), 1400, 900);

        // Apply custom stylesheet
        String css = getClass().getResource("/fxml/fx-style.css").toExternalForm();
        scene.getStylesheets().add(css);

        // Set up the primary stage
        primaryStage.setTitle("Mondial 2030 - World Cup Ticketing (Native)");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
    }

    @Override
    public void stop() {
        System.out.println("\n[INFO] Shutting down...");
        if (useWebView) {
            EmbeddedServer.stop();
        }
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
