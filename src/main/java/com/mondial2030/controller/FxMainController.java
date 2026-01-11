package com.mondial2030.controller;

import com.mondial2030.EmbeddedServer;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

/**
 * Main JavaFX Controller that uses WebView to render HTML pages
 */
public class FxMainController {

    private BorderPane root;
    private WebView webView;
    private WebEngine webEngine;
    private HBox navigationBar;
    private TextField urlField;
    private ProgressBar progressBar;
    
    // Navigation buttons for dynamic updates
    private Button loginBtn;
    private Label userLabel;
    private boolean isUserLoggedIn = false;
    private boolean isAdminLoggedIn = false;

    public FxMainController() {
        createUI();
    }

    private void createUI() {
        root = new BorderPane();
        root.getStyleClass().add("main-container");

        // Create navigation bar
        navigationBar = createNavigationBar();
        root.setTop(navigationBar);

        // Create WebView
        webView = new WebView();
        webView.getStyleClass().add("web-view");
        webEngine = webView.getEngine();
        
        // Enable JavaScript
        webEngine.setJavaScriptEnabled(true);

        // Handle page load progress
        webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                // Update URL field
                String location = webEngine.getLocation();
                if (location != null && !location.isEmpty()) {
                    String displayUrl = location.replace(EmbeddedServer.getBaseUrl(), "");
                    urlField.setText(displayUrl.isEmpty() ? "/" : displayUrl);
                }
                progressBar.setVisible(false);
                
                // Inject bridge for Java-JavaScript communication
                injectJavaBridge();
                
                // Check login status from localStorage
                checkLoginStatus();
            } else if (newState == Worker.State.RUNNING) {
                progressBar.setVisible(true);
            } else if (newState == Worker.State.FAILED) {
                progressBar.setVisible(false);
                showError("Failed to load page");
            }
        });

        // Progress bar for loading
        webEngine.getLoadWorker().progressProperty().addListener((obs, oldVal, newVal) -> {
            progressBar.setProgress(newVal.doubleValue());
        });

        // Create content wrapper
        VBox contentWrapper = new VBox();
        contentWrapper.getStyleClass().add("content-wrapper");
        
        progressBar = new ProgressBar();
        progressBar.getStyleClass().add("loading-progress");
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setVisible(false);
        
        contentWrapper.getChildren().addAll(progressBar, webView);
        VBox.setVgrow(webView, Priority.ALWAYS);
        
        root.setCenter(contentWrapper);
    }

    private HBox createNavigationBar() {
        HBox navBar = new HBox(10);
        navBar.getStyleClass().add("nav-bar");
        navBar.setPadding(new Insets(10, 15, 10, 15));
        navBar.setAlignment(Pos.CENTER_LEFT);

        // Logo
        Label logo = new Label("⚽ MONDIAL 2030");
        logo.getStyleClass().add("logo-label");
        logo.setOnMouseClicked(e -> navigateTo("index.html"));

        // Spacer
        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.SOMETIMES);

        // Navigation buttons
        Button homeBtn = createNavButton("🏠 Home", "index.html");
        Button matchesBtn = createNavButton("⚽ Matches", "matches.html");
        Button ticketsBtn = createNavButton("🎫 Tickets", "tickets.html");
        Button myTicketsBtn = createNavButton("🎟️ My Tickets", "my-tickets.html");

        // Spacer
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.SOMETIMES);

        // URL field
        urlField = new TextField();
        urlField.getStyleClass().add("url-field");
        urlField.setPrefWidth(250);
        urlField.setPromptText("Enter page path...");
        urlField.setOnAction(e -> {
            String path = urlField.getText();
            if (!path.startsWith("/")) {
                path = "/" + path;
            }
            navigateTo(path);
        });

        // Refresh button
        Button refreshBtn = new Button("🔄");
        refreshBtn.getStyleClass().add("nav-button");
        refreshBtn.setOnAction(e -> webEngine.reload());

        // User label (shown when logged in)
        userLabel = new Label("");
        userLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-padding: 0 10 0 0;");
        userLabel.setVisible(false);

        // Login button
        loginBtn = new Button("🔐 Login");
        loginBtn.getStyleClass().addAll("nav-button", "login-button");
        loginBtn.setOnAction(e -> navigateTo("login.html"));

        navBar.getChildren().addAll(
                logo, spacer1,
                homeBtn, matchesBtn, ticketsBtn, myTicketsBtn,
                spacer2, urlField, refreshBtn, userLabel, loginBtn
        );

        return navBar;
    }

    private Button createNavButton(String text, String targetPage) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setOnAction(e -> navigateTo(targetPage));
        return btn;
    }

    public void navigateTo(String page) {
        String url = EmbeddedServer.getBaseUrl() + "/" + page.replaceFirst("^/+", "");
        System.out.println("[INFO] Navigating to: " + url);
        webEngine.load(url);
    }

    private void injectJavaBridge() {
        try {
            // Create a Java bridge object that JavaScript can call
            JSObject window = (JSObject) webEngine.executeScript("window");
            window.setMember("javaBridge", new JavaBridge(this));
            
            // Override API_BASE to use localhost
            webEngine.executeScript(
                "if (typeof API_BASE === 'undefined') { window.API_BASE = '" + EmbeddedServer.getBaseUrl() + "'; }" +
                "console.log('Java bridge initialized. API_BASE:', window.API_BASE || API_BASE);"
            );
        } catch (Exception e) {
            System.err.println("[WARN] Could not inject Java bridge: " + e.getMessage());
        }
    }
    
    private void checkLoginStatus() {
        try {
            // Check if user is logged in
            Object userResult = webEngine.executeScript("localStorage.getItem('user')");
            Object adminResult = webEngine.executeScript("localStorage.getItem('adminUser')");
            
            isUserLoggedIn = userResult != null && !"null".equals(userResult.toString()) && !userResult.toString().isEmpty();
            isAdminLoggedIn = adminResult != null && !"null".equals(adminResult.toString()) && !adminResult.toString().isEmpty();
            
            Platform.runLater(() -> updateNavbarForLoginState());
        } catch (Exception e) {
            System.err.println("[WARN] Could not check login status: " + e.getMessage());
        }
    }
    
    private void updateNavbarForLoginState() {
        if (isAdminLoggedIn) {
            // Admin is logged in - show logout and admin label
            loginBtn.setText("🚪 Logout");
            loginBtn.setOnAction(e -> handleLogout());
            loginBtn.setVisible(true);
            loginBtn.setManaged(true);
            userLabel.setText("👨‍💼 Admin");
            userLabel.setVisible(true);
        } else if (isUserLoggedIn) {
            // Regular user is logged in - show logout option
            loginBtn.setText("🚪 Logout");
            loginBtn.setOnAction(e -> handleLogout());
            loginBtn.setVisible(true);
            loginBtn.setManaged(true);
            
            // Get user name
            try {
                Object userName = webEngine.executeScript(
                    "var u = localStorage.getItem('user'); u ? JSON.parse(u).name : ''"
                );
                if (userName != null && !userName.toString().isEmpty()) {
                    userLabel.setText("👋 " + userName);
                    userLabel.setVisible(true);
                }
            } catch (Exception e) {
                userLabel.setVisible(false);
            }
        } else {
            // Not logged in - show login button
            loginBtn.setText("🔐 Login");
            loginBtn.setOnAction(e -> navigateTo("login.html"));
            loginBtn.setVisible(true);
            loginBtn.setManaged(true);
            userLabel.setVisible(false);
        }
    }
    
    private void handleLogout() {
        try {
            webEngine.executeScript("localStorage.removeItem('user'); localStorage.removeItem('adminUser');");
            isUserLoggedIn = false;
            isAdminLoggedIn = false;
            updateNavbarForLoginState();
            navigateTo("index.html");
        } catch (Exception e) {
            System.err.println("[WARN] Could not logout: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getRoot() {
        return root;
    }

    public WebEngine getWebEngine() {
        return webEngine;
    }
    
    public void refreshLoginStatus() {
        checkLoginStatus();
    }

    /**
     * Java Bridge class for JavaScript to call Java methods
     */
    public static class JavaBridge {
        private final FxMainController controller;

        public JavaBridge(FxMainController controller) {
            this.controller = controller;
        }

        public void log(String message) {
            System.out.println("[JS] " + message);
        }

        public void navigateTo(String page) {
            controller.navigateTo(page);
        }
        
        public void onLoginStateChanged() {
            Platform.runLater(() -> controller.refreshLoginStatus());
        }

        public void showAlert(String title, String message) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle(title);
                alert.setContentText(message);
                alert.showAndWait();
            });
        }

        public void showConfirm(String title, String message) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle(title);
                alert.setContentText(message);
                alert.showAndWait();
            });
        }
    }
}
