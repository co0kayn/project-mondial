package com.mondial2030.controller;

import com.mondial2030.TicketingApplication;
import com.mondial2030.model.*;
import com.mondial2030.service.AuthService;
import com.mondial2030.service.TicketService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Native JavaFX Controller - Pure JavaFX UI without WebView
 * Provides the same functionality as the web pages
 */
public class NativeFxController {

    private BorderPane root;
    private StackPane contentPane;
    private User currentUser;
    private final AuthService authService;
    private final TicketService ticketService;

    // Navigation buttons for updating active state
    private Button homeBtn, matchesBtn, ticketsBtn, myTicketsBtn, loginBtn;

    public NativeFxController() {
        this.authService = TicketingApplication.getAuthService();
        this.ticketService = TicketingApplication.getTicketService();
        createUI();
    }

    private void createUI() {
        root = new BorderPane();
        root.getStyleClass().add("main-container");
        root.setStyle("-fx-background-color: #0a0a0f;");

        // Navigation bar
        HBox navBar = createNavigationBar();
        root.setTop(navBar);

        // Content pane
        contentPane = new StackPane();
        contentPane.setStyle("-fx-background-color: #0a0a0f;");
        root.setCenter(contentPane);

        // Show home page initially
        showHomePage();
    }

    private HBox createNavigationBar() {
        HBox navBar = new HBox(15);
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(15, 25, 15, 25));
        navBar.setStyle("-fx-background-color: rgba(10, 10, 15, 0.95); " +
                "-fx-border-color: rgba(255, 255, 255, 0.1); " +
                "-fx-border-width: 0 0 1 0;");

        // Logo
        Label logo = new Label("⚽ MONDIAL 2030");
        logo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; " +
                "-fx-text-fill: linear-gradient(to right, #00d4aa, #ffd700);");
        logo.setOnMouseClicked(e -> showHomePage());

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        // Navigation buttons
        homeBtn = createNavButton("🏠 Home");
        homeBtn.setOnAction(e -> showHomePage());

        matchesBtn = createNavButton("⚽ Matches");
        matchesBtn.setOnAction(e -> showMatchesPage());

        ticketsBtn = createNavButton("🎫 Tickets");
        ticketsBtn.setOnAction(e -> showTicketsPage());

        myTicketsBtn = createNavButton("🎟️ My Tickets");
        myTicketsBtn.setOnAction(e -> showMyTicketsPage());

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        // Auth button
        loginBtn = new Button("🔐 Login");
        styleButton(loginBtn, true);
        loginBtn.setOnAction(e -> {
            if (currentUser != null) {
                logout();
            } else {
                showLoginDialog();
            }
        });

        navBar.getChildren().addAll(logo, spacer1, homeBtn, matchesBtn, ticketsBtn, 
                myTicketsBtn, spacer2, loginBtn);

        return navBar;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: transparent; " +
                "-fx-text-fill: rgba(255, 255, 255, 0.7); " +
                "-fx-font-size: 14px; -fx-padding: 8 16 8 16; " +
                "-fx-background-radius: 8; -fx-cursor: hand;");

        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle().replace(
                "rgba(255, 255, 255, 0.7)", "white")));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle().replace(
                "white", "rgba(255, 255, 255, 0.7)")));

        return btn;
    }

    private void styleButton(Button btn, boolean primary) {
        if (primary) {
            btn.setStyle("-fx-background-color: rgba(0, 212, 170, 0.2); " +
                    "-fx-border-color: #00d4aa; -fx-border-width: 1; " +
                    "-fx-text-fill: #00d4aa; -fx-font-size: 13px; " +
                    "-fx-padding: 8 16 8 16; -fx-background-radius: 8; " +
                    "-fx-border-radius: 8; -fx-cursor: hand;");
        } else {
            btn.setStyle("-fx-background-color: transparent; " +
                    "-fx-border-color: rgba(255, 255, 255, 0.3); " +
                    "-fx-border-width: 1; -fx-text-fill: white; " +
                    "-fx-font-size: 13px; -fx-padding: 8 16 8 16; " +
                    "-fx-background-radius: 8; -fx-border-radius: 8; " +
                    "-fx-cursor: hand;");
        }
    }

    private void updateAuthUI() {
        if (currentUser != null) {
            loginBtn.setText("👋 " + currentUser.getName() + " | Logout");
        } else {
            loginBtn.setText("🔐 Login");
        }
    }

    // ==================== PAGES ====================

    private void showHomePage() {
        VBox homePage = new VBox(30);
        homePage.setAlignment(Pos.TOP_CENTER);
        homePage.setPadding(new Insets(40));
        homePage.setStyle("-fx-background-color: #0a0a0f;");

        // Hero Section
        VBox hero = createHeroSection();

        // Stats Section
        HBox stats = createStatsSection();

        // Featured Matches
        VBox matchesSection = createFeaturedMatchesSection();

        // Stadiums Section
        VBox stadiumsSection = createStadiumsSection();

        ScrollPane scrollPane = new ScrollPane(new VBox(30, hero, stats, matchesSection, stadiumsSection));
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #0a0a0f; -fx-background: #0a0a0f;");

        contentPane.getChildren().clear();
        contentPane.getChildren().add(scrollPane);
    }

    private VBox createHeroSection() {
        VBox hero = new VBox(20);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(60, 40, 60, 40));
        hero.setStyle("-fx-background-color: rgba(20, 20, 30, 0.5); " +
                "-fx-background-radius: 20;");

        Label badge = new Label("⚽ FIFA World Cup 2030");
        badge.setStyle("-fx-text-fill: #00d4aa; -fx-font-size: 14px; " +
                "-fx-padding: 8 16 8 16; -fx-background-color: rgba(0, 212, 170, 0.1); " +
                "-fx-background-radius: 20; -fx-border-color: rgba(0, 212, 170, 0.3); " +
                "-fx-border-radius: 20;");

        Label title = new Label("Experience the Beautiful Game");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 42px; -fx-font-weight: bold;");

        Label subtitle = new Label("Secure your tickets to the world's greatest football tournament.\n" +
                "Morocco, Spain & Portugal await you in 2030.");
        subtitle.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 18px;");
        subtitle.setWrapText(true);

        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER);

        Button browseBtn = new Button("🎫 Browse Matches");
        browseBtn.setStyle("-fx-background-color: linear-gradient(to right, #00d4aa, #00a88a); " +
                "-fx-text-fill: #0a0a0f; -fx-font-size: 16px; -fx-font-weight: bold; " +
                "-fx-padding: 15 30 15 30; -fx-background-radius: 12; -fx-cursor: hand;");
        browseBtn.setOnAction(e -> showMatchesPage());

        Button stadiumsBtn = new Button("🏟️ View Stadiums");
        stadiumsBtn.setStyle("-fx-background-color: transparent; " +
                "-fx-border-color: rgba(255, 255, 255, 0.3); -fx-border-width: 1; " +
                "-fx-text-fill: white; -fx-font-size: 16px; " +
                "-fx-padding: 15 30 15 30; -fx-background-radius: 12; " +
                "-fx-border-radius: 12; -fx-cursor: hand;");

        buttons.getChildren().addAll(browseBtn, stadiumsBtn);
        hero.getChildren().addAll(badge, title, subtitle, buttons);

        return hero;
    }

    private HBox createStatsSection() {
        HBox stats = new HBox(30);
        stats.setAlignment(Pos.CENTER);
        stats.setPadding(new Insets(20));

        List<Match> matches = ticketService.getAllMatches();
        List<Stade> stades = ticketService.getAllStades();

        stats.getChildren().addAll(
                createStatCard(String.valueOf(matches.size()), "Matches"),
                createStatCard(String.valueOf(stades.size()), "Stadiums"),
                createStatCard("3", "Countries")
        );

        return stats;
    }

    private VBox createStatCard(String value, String label) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: rgba(20, 20, 30, 0.8); " +
                "-fx-background-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.1); " +
                "-fx-border-radius: 12;");
        card.setMinWidth(150);

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: #00d4aa; -fx-font-size: 36px; -fx-font-weight: bold;");

        Label labelLabel = new Label(label);
        labelLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 14px;");

        card.getChildren().addAll(valueLabel, labelLabel);
        return card;
    }

    private VBox createFeaturedMatchesSection() {
        VBox section = new VBox(20);
        section.setPadding(new Insets(20));

        Label title = new Label("Upcoming Matches");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");

        FlowPane matchesGrid = new FlowPane(20, 20);
        matchesGrid.setAlignment(Pos.CENTER);

        List<Match> matches = ticketService.getAllMatches();
        int count = 0;
        for (Match match : matches) {
            if (count++ >= 3) break;
            matchesGrid.getChildren().add(createMatchCard(match));
        }

        if (matches.isEmpty()) {
            Label noMatches = new Label("No matches scheduled yet. Check back soon!");
            noMatches.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.5); -fx-font-size: 16px;");
            matchesGrid.getChildren().add(noMatches);
        }

        Button viewAllBtn = new Button("View All Matches →");
        viewAllBtn.setStyle("-fx-background-color: #00d4aa; -fx-text-fill: #0a0a0f; " +
                "-fx-font-weight: bold; -fx-padding: 12 24 12 24; " +
                "-fx-background-radius: 8; -fx-cursor: hand;");
        viewAllBtn.setOnAction(e -> showMatchesPage());

        section.getChildren().addAll(title, matchesGrid, viewAllBtn);
        section.setAlignment(Pos.CENTER);

        return section;
    }

    private VBox createMatchCard(Match match) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: rgba(20, 20, 30, 0.8); " +
                "-fx-background-radius: 16; -fx-border-color: rgba(255, 255, 255, 0.1); " +
                "-fx-border-radius: 16;");
        card.setMinWidth(300);
        card.setMaxWidth(350);

        HBox teams = new HBox(10);
        teams.setAlignment(Pos.CENTER);

        Label homeTeam = new Label(match.getEquipeDomicile());
        homeTeam.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label vs = new Label("VS");
        vs.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.5); -fx-font-size: 12px; " +
                "-fx-padding: 4 8 4 8; -fx-background-color: rgba(255, 255, 255, 0.1); " +
                "-fx-background-radius: 4;");

        Label awayTeam = new Label(match.getEquipeExterieur());
        awayTeam.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        teams.getChildren().addAll(homeTeam, vs, awayTeam);

        String dateStr = match.getDateHeure() != null ?
                match.getDateHeure().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")) : "TBD";
        Label dateLabel = new Label("📅 " + dateStr);
        dateLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 13px;");

        String stadium = match.getStade() != null ? match.getStade().getNom() : "TBD";
        Label stadiumLabel = new Label("🏟️ " + stadium);
        stadiumLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 13px;");

        Label priceLabel = new Label("From €" + (match.getPrixBase() != null ? match.getPrixBase() : "TBD"));
        priceLabel.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 18px; -fx-font-weight: bold;");

        Button buyBtn = new Button("🎫 Buy Tickets");
        buyBtn.setStyle("-fx-background-color: #00d4aa; -fx-text-fill: #0a0a0f; " +
                "-fx-font-weight: bold; -fx-padding: 10 20 10 20; " +
                "-fx-background-radius: 8; -fx-cursor: hand;");
        buyBtn.setMaxWidth(Double.MAX_VALUE);
        buyBtn.setOnAction(e -> showTicketsPage());

        card.getChildren().addAll(teams, dateLabel, stadiumLabel, priceLabel, buyBtn);

        return card;
    }

    private VBox createStadiumsSection() {
        VBox section = new VBox(20);
        section.setPadding(new Insets(20));
        section.setAlignment(Pos.CENTER);

        Label title = new Label("World Cup Stadiums");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitle = new Label("Discover the magnificent venues across Morocco, Spain & Portugal");
        subtitle.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 16px;");

        FlowPane stadiumsGrid = new FlowPane(20, 20);
        stadiumsGrid.setAlignment(Pos.CENTER);

        List<Stade> stadiums = ticketService.getAllStades();
        for (Stade stadium : stadiums) {
            stadiumsGrid.getChildren().add(createStadiumCard(stadium));
        }

        if (stadiums.isEmpty()) {
            Label noStadiums = new Label("No stadiums available");
            noStadiums.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.5); -fx-font-size: 16px;");
            stadiumsGrid.getChildren().add(noStadiums);
        }

        section.getChildren().addAll(title, subtitle, stadiumsGrid);
        return section;
    }

    private VBox createStadiumCard(Stade stadium) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: rgba(20, 20, 30, 0.8); " +
                "-fx-background-radius: 16; -fx-border-color: rgba(255, 255, 255, 0.1); " +
                "-fx-border-radius: 16;");
        card.setMinWidth(250);
        card.setMaxWidth(280);

        Label nameLabel = new Label(stadium.getNom());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        nameLabel.setWrapText(true);

        Label locationLabel = new Label("📍 " + stadium.getVille() + ", " + stadium.getPays());
        locationLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 13px;");

        Integer capacity = stadium.getCapaciteTotale();
        Label capacityLabel = new Label("🏟️ " + (capacity != null ? String.format("%,d", capacity) : "N/A") + " seats");
        capacityLabel.setStyle("-fx-text-fill: #00d4aa; -fx-font-size: 14px; -fx-font-weight: bold;");

        card.getChildren().addAll(nameLabel, locationLabel, capacityLabel);
        return card;
    }

    // ==================== MATCHES PAGE ====================

    private void showMatchesPage() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: #0a0a0f;");

        // Header
        VBox header = new VBox(5);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(40));
        header.setStyle("-fx-background-color: rgba(20, 20, 30, 0.5); -fx-background-radius: 16;");

        Label title = new Label("World Cup Matches");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");

        Label subtitle = new Label("Browse all scheduled matches and secure your tickets");
        subtitle.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 16px;");

        header.getChildren().addAll(title, subtitle);

        // Matches Grid
        FlowPane matchesGrid = new FlowPane(20, 20);
        matchesGrid.setAlignment(Pos.CENTER);

        List<Match> matches = ticketService.getAllMatches();
        for (Match match : matches) {
            matchesGrid.getChildren().add(createMatchCard(match));
        }

        if (matches.isEmpty()) {
            Label noMatches = new Label("No matches scheduled yet. Check back later!");
            noMatches.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.5); -fx-font-size: 18px; -fx-padding: 40;");
            matchesGrid.getChildren().add(noMatches);
        }

        ScrollPane scrollPane = new ScrollPane(new VBox(30, header, matchesGrid));
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #0a0a0f; -fx-background: #0a0a0f;");

        contentPane.getChildren().clear();
        contentPane.getChildren().add(scrollPane);
    }

    // ==================== TICKETS PAGE ====================

    private void showTicketsPage() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: #0a0a0f;");

        // Header
        VBox header = new VBox(5);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(40));
        header.setStyle("-fx-background-color: rgba(20, 20, 30, 0.5); -fx-background-radius: 16;");

        Label title = new Label("Buy Tickets");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");

        Label subtitle = new Label("Secure your spot at the World Cup 2030");
        subtitle.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 16px;");

        header.getChildren().addAll(title, subtitle);

        // Tickets Grid
        FlowPane ticketsGrid = new FlowPane(20, 20);
        ticketsGrid.setAlignment(Pos.CENTER);

        List<Ticket> tickets = ticketService.getAllTickets();
        for (Ticket ticket : tickets) {
            ticketsGrid.getChildren().add(createTicketCard(ticket));
        }

        if (tickets.isEmpty()) {
            Label noTickets = new Label("No tickets available yet. Tickets will be available once matches are scheduled.");
            noTickets.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.5); -fx-font-size: 18px; -fx-padding: 40;");
            noTickets.setWrapText(true);
            ticketsGrid.getChildren().add(noTickets);
        }

        ScrollPane scrollPane = new ScrollPane(new VBox(30, header, ticketsGrid));
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #0a0a0f; -fx-background: #0a0a0f;");

        contentPane.getChildren().clear();
        contentPane.getChildren().add(scrollPane);
    }

    private VBox createTicketCard(Ticket ticket) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: rgba(20, 20, 30, 0.8); " +
                "-fx-background-radius: 16; -fx-border-color: rgba(255, 255, 255, 0.1); " +
                "-fx-border-radius: 16;");
        card.setMinWidth(300);
        card.setMaxWidth(350);

        // Category badge
        String categoryStyle = ticket.getCategory().toLowerCase().contains("vip") ?
                "-fx-background-color: linear-gradient(to right, #ffd700, #ffaa00);" :
                ticket.getCategory().toLowerCase().contains("premium") ?
                        "-fx-background-color: linear-gradient(to right, #9b59b6, #8e44ad);" :
                        "-fx-background-color: linear-gradient(to right, #00d4aa, #00a88a);";

        Label categoryLabel = new Label(ticket.getCategory());
        categoryLabel.setStyle(categoryStyle + " -fx-text-fill: #0a0a0f; -fx-font-weight: bold; " +
                "-fx-padding: 6 12 6 12; -fx-background-radius: 20; -fx-font-size: 13px;");

        // Price
        Label priceLabel = new Label("€" + ticket.getPrice());
        priceLabel.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label perTicket = new Label("per ticket");
        perTicket.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.5); -fx-font-size: 12px;");

        // Match info
        Match match = ticket.getMatch();
        String matchInfo = match != null ?
                match.getEquipeDomicile() + " vs " + match.getEquipeExterieur() : "Match TBD";
        Label matchLabel = new Label("🎮 " + matchInfo);
        matchLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 14px;");
        matchLabel.setWrapText(true);

        // Availability
        int available = ticket.getAvailableQuantity() != null ? ticket.getAvailableQuantity() : 0;
        String availStyle = available < 10 ? "-fx-text-fill: #ff4757;" : "-fx-text-fill: #00d4aa;";
        Label availableLabel = new Label("🎫 " + available + " tickets available");
        availableLabel.setStyle(availStyle + " -fx-font-size: 13px;");

        // Buy button
        Button buyBtn = new Button(available > 0 ? "Buy Now" : "Sold Out");
        buyBtn.setStyle("-fx-background-color: " + (available > 0 ? "#00d4aa" : "#555") + "; " +
                "-fx-text-fill: " + (available > 0 ? "#0a0a0f" : "#999") + "; " +
                "-fx-font-weight: bold; -fx-padding: 12 20 12 20; " +
                "-fx-background-radius: 8; -fx-cursor: hand;");
        buyBtn.setMaxWidth(Double.MAX_VALUE);
        buyBtn.setDisable(available <= 0);
        buyBtn.setOnAction(e -> showPurchaseDialog(ticket));

        card.getChildren().addAll(categoryLabel, priceLabel, perTicket, matchLabel, availableLabel, buyBtn);

        return card;
    }

    // ==================== MY TICKETS PAGE ====================

    private void showMyTicketsPage() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: #0a0a0f;");
        page.setAlignment(Pos.CENTER);

        if (currentUser == null) {
            // Not logged in
            VBox loginPrompt = new VBox(15);
            loginPrompt.setAlignment(Pos.CENTER);
            loginPrompt.setPadding(new Insets(60));
            loginPrompt.setStyle("-fx-background-color: rgba(20, 20, 30, 0.8); " +
                    "-fx-background-radius: 16; -fx-border-color: rgba(255, 255, 255, 0.1); " +
                    "-fx-border-radius: 16;");

            Label icon = new Label("🔒");
            icon.setStyle("-fx-font-size: 48px;");

            Label message = new Label("Please Log In");
            message.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

            Label submessage = new Label("You need to be logged in to view your purchased tickets.");
            submessage.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 14px;");

            Button loginBtn = new Button("Login to Continue");
            loginBtn.setStyle("-fx-background-color: #00d4aa; -fx-text-fill: #0a0a0f; " +
                    "-fx-font-weight: bold; -fx-padding: 12 30 12 30; " +
                    "-fx-background-radius: 8; -fx-cursor: hand;");
            loginBtn.setOnAction(e -> showLoginDialog());

            loginPrompt.getChildren().addAll(icon, message, submessage, loginBtn);
            page.getChildren().add(loginPrompt);
        } else {
            // Show user's tickets
            Label title = new Label("🎫 My Tickets");
            title.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");

            List<Purchase> purchases = ticketService.getUserPurchases(currentUser.getId());

            if (purchases.isEmpty()) {
                VBox emptyState = new VBox(15);
                emptyState.setAlignment(Pos.CENTER);
                emptyState.setPadding(new Insets(60));
                emptyState.setStyle("-fx-background-color: rgba(20, 20, 30, 0.8); " +
                        "-fx-background-radius: 16;");

                Label icon = new Label("🎫");
                icon.setStyle("-fx-font-size: 48px; -fx-opacity: 0.5;");

                Label message = new Label("No Tickets Yet");
                message.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

                Label submessage = new Label("You haven't purchased any tickets yet. Browse available matches and get your tickets!");
                submessage.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 14px;");
                submessage.setWrapText(true);

                Button browseBtn = new Button("Browse Tickets");
                browseBtn.setStyle("-fx-background-color: #00d4aa; -fx-text-fill: #0a0a0f; " +
                        "-fx-font-weight: bold; -fx-padding: 12 30 12 30; " +
                        "-fx-background-radius: 8; -fx-cursor: hand;");
                browseBtn.setOnAction(e -> showTicketsPage());

                emptyState.getChildren().addAll(icon, message, submessage, browseBtn);
                page.getChildren().addAll(title, emptyState);
            } else {
                VBox purchasesList = new VBox(15);
                for (Purchase purchase : purchases) {
                    purchasesList.getChildren().add(createPurchaseCard(purchase));
                }

                ScrollPane scrollPane = new ScrollPane(new VBox(30, title, purchasesList));
                scrollPane.setFitToWidth(true);
                scrollPane.setStyle("-fx-background-color: #0a0a0f; -fx-background: #0a0a0f;");

                page.getChildren().add(scrollPane);
            }
        }

        contentPane.getChildren().clear();
        contentPane.getChildren().add(page);
    }

    private VBox createPurchaseCard(Purchase purchase) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: rgba(20, 20, 30, 0.8); " +
                "-fx-background-radius: 16; -fx-border-color: rgba(255, 255, 255, 0.1); " +
                "-fx-border-radius: 16;");

        Ticket ticket = purchase.getTicket();
        Match match = ticket != null ? ticket.getMatch() : null;

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(header, Priority.ALWAYS);

        String purchaseDate = purchase.getPurchaseDate() != null ?
                purchase.getPurchaseDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) : "N/A";
        Label dateLabel = new Label("📅 Purchased: " + purchaseDate);
        dateLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 13px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label orderLabel = new Label("Order #" + purchase.getId());
        orderLabel.setStyle("-fx-text-fill: #ffd700; -fx-font-weight: bold; -fx-font-size: 13px;");

        header.getChildren().addAll(dateLabel, spacer, orderLabel);

        // Match info
        String matchInfo = match != null ?
                match.getEquipeDomicile() + " vs " + match.getEquipeExterieur() : "TBD";
        Label matchLabel = new Label("⚽ " + matchInfo);
        matchLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        // Details grid
        HBox details = new HBox(20);
        details.setAlignment(Pos.CENTER_LEFT);
        details.setPadding(new Insets(10));
        details.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 8;");

        VBox categoryBox = createDetailBox("Category", ticket != null ? ticket.getCategory() : "N/A", "#ffd700");
        VBox quantityBox = createDetailBox("Quantity", String.valueOf(purchase.getQuantity()), "white");
        VBox totalBox = createDetailBox("Total Paid", "€" + purchase.getTotalPrice(), "#00d4aa");

        details.getChildren().addAll(categoryBox, quantityBox, totalBox);

        card.getChildren().addAll(header, matchLabel, details);

        return card;
    }

    private VBox createDetailBox(String label, String value, String valueColor) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.setMinWidth(100);

        Label labelLbl = new Label(label);
        labelLbl.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.5); -fx-font-size: 11px; " +
                "-fx-text-transform: uppercase;");

        Label valueLbl = new Label(value);
        valueLbl.setStyle("-fx-text-fill: " + valueColor + "; -fx-font-size: 16px; -fx-font-weight: bold;");

        box.getChildren().addAll(labelLbl, valueLbl);
        return box;
    }

    // ==================== DIALOGS ====================

    private void showLoginDialog() {
        Dialog<Object> dialog = new Dialog<>();
        dialog.setTitle("Login");
        dialog.setHeaderText("Sign in to your account");

        // Style dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #1a1a2e;");
        dialogPane.setMinWidth(400);

        // Buttons
        ButtonType loginButtonType = new ButtonType("Login", ButtonBar.ButtonData.OK_DONE);
        ButtonType registerButtonType = new ButtonType("Register", ButtonBar.ButtonData.LEFT);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, registerButtonType, ButtonType.CANCEL);

        // Create TabPane for User/Admin login
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // User Login Tab
        Tab userTab = new Tab("👤 User Login");
        GridPane userGrid = new GridPane();
        userGrid.setHgap(10);
        userGrid.setVgap(10);
        userGrid.setPadding(new Insets(20, 20, 10, 10));

        TextField emailField = new TextField();
        emailField.setPromptText("your@email.com");
        emailField.setPrefWidth(200);
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        userGrid.add(new Label("Email:"), 0, 0);
        userGrid.add(emailField, 1, 0);
        userGrid.add(new Label("Password:"), 0, 1);
        userGrid.add(passwordField, 1, 1);
        userTab.setContent(userGrid);

        // Admin Login Tab
        Tab adminTab = new Tab("🛡️ Admin Login");
        GridPane adminGrid = new GridPane();
        adminGrid.setHgap(10);
        adminGrid.setVgap(10);
        adminGrid.setPadding(new Insets(20, 20, 10, 10));

        Label adminNotice = new Label("🔒 Admin access only");
        adminNotice.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 11px;");
        
        TextField adminUsernameField = new TextField();
        adminUsernameField.setPromptText("admin");
        adminUsernameField.setPrefWidth(200);
        PasswordField adminPasswordField = new PasswordField();
        adminPasswordField.setPromptText("Password");

        adminGrid.add(adminNotice, 0, 0, 2, 1);
        adminGrid.add(new Label("Username:"), 0, 1);
        adminGrid.add(adminUsernameField, 1, 1);
        adminGrid.add(new Label("Password:"), 0, 2);
        adminGrid.add(adminPasswordField, 1, 2);
        adminTab.setContent(adminGrid);

        tabPane.getTabs().addAll(userTab, adminTab);
        dialog.getDialogPane().setContent(tabPane);

        // Focus email field
        Platform.runLater(emailField::requestFocus);

        // Handle result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                if (tabPane.getSelectionModel().getSelectedItem() == adminTab) {
                    // Admin login
                    String username = adminUsernameField.getText();
                    String password = adminPasswordField.getText();
                    if ("admin".equals(username) && "admin".equals(password)) {
                        return "ADMIN_LOGIN";
                    } else {
                        showAlert("Error", "Invalid admin credentials");
                    }
                } else {
                    // User login
                    Optional<User> user = authService.authenticateUser(
                            emailField.getText(), passwordField.getText());
                    if (user.isPresent()) {
                        return user.get();
                    } else {
                        showAlert("Error", "Invalid email or password");
                    }
                }
            } else if (dialogButton == registerButtonType) {
                showRegisterDialog();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            if ("ADMIN_LOGIN".equals(result)) {
                showAdminDashboard();
            } else if (result instanceof User) {
                currentUser = (User) result;
                updateAuthUI();
                showAlert("Success", "Welcome back, " + currentUser.getName() + "!");
            }
        });
    }

    private void showAdminDashboard() {
        // Show full admin dashboard in Native mode
        VBox adminPage = new VBox(20);
        adminPage.setAlignment(Pos.TOP_CENTER);
        adminPage.setPadding(new Insets(30));
        adminPage.setStyle("-fx-background-color: #0a0a0f;");

        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("🛡️ Admin Dashboard");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #ffd700;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button logoutBtn = new Button("🚪 Logout");
        logoutBtn.setStyle("-fx-background-color: rgba(255, 100, 100, 0.2); " +
                "-fx-border-color: #ff6464; -fx-text-fill: #ff6464; " +
                "-fx-padding: 8 16; -fx-background-radius: 8; -fx-border-radius: 8;");
        logoutBtn.setOnAction(e -> {
            showHomePage();
            showAlert("Info", "Logged out successfully");
        });
        
        header.getChildren().addAll(title, spacer, logoutBtn);

        // Stats cards
        HBox statsRow = new HBox(20);
        statsRow.setAlignment(Pos.CENTER);
        
        List<Match> allMatches = ticketService.getAllMatches();
        List<Ticket> allTickets = ticketService.getAllTickets();
        List<User> allUsers = authService.getAllUsers();
        List<Stade> allStades = ticketService.getAllStades();
        
        statsRow.getChildren().addAll(
            createStatCard("⚽", "Matches", String.valueOf(allMatches.size()), "#00d4aa"),
            createStatCard("🎫", "Tickets", String.valueOf(allTickets.size()), "#ffd700"),
            createStatCard("👥", "Users", String.valueOf(allUsers.size()), "#00b4d8"),
            createStatCard("🏟️", "Stadiums", String.valueOf(allStades.size()), "#9b59b6")
        );

        // Action buttons
        HBox actionsRow = new HBox(15);
        actionsRow.setAlignment(Pos.CENTER);
        
        Button addMatchBtn = new Button("➕ Add Match");
        styleAdminButton(addMatchBtn, "#00d4aa");
        addMatchBtn.setOnAction(e -> showAddMatchDialog());
        
        Button addTicketBtn = new Button("🎟️ Add Tickets");
        styleAdminButton(addTicketBtn, "#ffd700");
        addTicketBtn.setOnAction(e -> showAddTicketDialog());
        
        Button viewUsersBtn = new Button("👥 View Users");
        styleAdminButton(viewUsersBtn, "#00b4d8");
        viewUsersBtn.setOnAction(e -> showUsersDialog());
        
        Button refreshBtn = new Button("🔄 Refresh");
        styleAdminButton(refreshBtn, "#9b59b6");
        refreshBtn.setOnAction(e -> showAdminDashboard());
        
        actionsRow.getChildren().addAll(addMatchBtn, addTicketBtn, viewUsersBtn, refreshBtn);

        // Matches table
        VBox matchesSection = createMatchesTableSection(allMatches);
        
        // Tickets table
        VBox ticketsSection = createTicketsTableSection(allTickets);

        ScrollPane scrollPane = new ScrollPane(new VBox(25, header, statsRow, actionsRow, matchesSection, ticketsSection));
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #0a0a0f; -fx-background: #0a0a0f;");

        contentPane.getChildren().clear();
        contentPane.getChildren().add(scrollPane);
    }

    private VBox createStatCard(String icon, String label, String value, String color) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setMinWidth(150);
        card.setStyle("-fx-background-color: rgba(255,255,255,0.05); " +
                "-fx-background-radius: 12; -fx-border-color: " + color + "; " +
                "-fx-border-radius: 12; -fx-border-width: 1;");
        
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 24px;");
        
        Label valueLbl = new Label(value);
        valueLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        Label labelLbl = new Label(label);
        labelLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: rgba(255,255,255,0.7);");
        
        card.getChildren().addAll(iconLbl, valueLbl, labelLbl);
        return card;
    }

    private void styleAdminButton(Button btn, String color) {
        btn.setStyle("-fx-background-color: rgba(255,255,255,0.1); " +
                "-fx-border-color: " + color + "; -fx-text-fill: " + color + "; " +
                "-fx-padding: 12 24; -fx-background-radius: 8; -fx-border-radius: 8; " +
                "-fx-font-size: 14px; -fx-cursor: hand;");
    }

    private VBox createMatchesTableSection(List<Match> matches) {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: rgba(255,255,255,0.03); -fx-background-radius: 12;");
        
        Label title = new Label("⚽ Matches");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        VBox table = new VBox(5);
        if (matches.isEmpty()) {
            Label empty = new Label("No matches yet. Click 'Add Match' to create one.");
            empty.setStyle("-fx-text-fill: rgba(255,255,255,0.5);");
            table.getChildren().add(empty);
        } else {
            for (Match m : matches) {
                HBox row = new HBox(15);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(10));
                row.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 8;");
                
                Label info = new Label(m.getEquipeDomicile() + " vs " + m.getEquipeExterieur());
                info.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
                
                Label date = new Label(m.getDateHeure() != null ? m.getDateHeure().toString() : "TBD");
                date.setStyle("-fx-text-fill: rgba(255,255,255,0.6);");
                
                Label stadium = new Label(m.getStade() != null ? m.getStade().getNom() : "No stadium");
                stadium.setStyle("-fx-text-fill: #00d4aa;");
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                Button deleteBtn = new Button("🗑️");
                deleteBtn.setStyle("-fx-background-color: rgba(255,100,100,0.2); -fx-text-fill: #ff6464; -fx-background-radius: 5;");
                deleteBtn.setOnAction(e -> {
                    ticketService.deleteMatch(m.getId());
                    showAdminDashboard();
                    showAlert("Success", "Match deleted");
                });
                
                row.getChildren().addAll(info, date, stadium, spacer, deleteBtn);
                table.getChildren().add(row);
            }
        }
        
        section.getChildren().addAll(title, table);
        return section;
    }

    private VBox createTicketsTableSection(List<Ticket> tickets) {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: rgba(255,255,255,0.03); -fx-background-radius: 12;");
        
        Label title = new Label("🎫 Tickets");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        VBox table = new VBox(5);
        if (tickets.isEmpty()) {
            Label empty = new Label("No tickets yet. Create matches first, then add tickets.");
            empty.setStyle("-fx-text-fill: rgba(255,255,255,0.5);");
            table.getChildren().add(empty);
        } else {
            for (Ticket t : tickets) {
                HBox row = new HBox(15);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(10));
                row.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 8;");
                
                String matchInfo = t.getMatch() != null ? 
                    t.getMatch().getEquipeDomicile() + " vs " + t.getMatch().getEquipeExterieur() : "N/A";
                Label match = new Label(matchInfo);
                match.setStyle("-fx-text-fill: white;");
                
                Label category = new Label(t.getCategory());
                category.setStyle("-fx-text-fill: #ffd700; -fx-font-weight: bold;");
                
                Label price = new Label("€" + t.getPrice());
                price.setStyle("-fx-text-fill: #00d4aa;");
                
                Label qty = new Label(t.getAvailableQuantity() + "/" + t.getTotalQuantity() + " available");
                qty.setStyle("-fx-text-fill: rgba(255,255,255,0.6);");
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                Button deleteBtn = new Button("🗑️");
                deleteBtn.setStyle("-fx-background-color: rgba(255,100,100,0.2); -fx-text-fill: #ff6464; -fx-background-radius: 5;");
                deleteBtn.setOnAction(e -> {
                    ticketService.deleteTicket(t.getId());
                    showAdminDashboard();
                    showAlert("Success", "Ticket deleted");
                });
                
                row.getChildren().addAll(match, category, price, qty, spacer, deleteBtn);
                table.getChildren().add(row);
            }
        }
        
        section.getChildren().addAll(title, table);
        return section;
    }

    private void showAddMatchDialog() {
        Dialog<Match> dialog = new Dialog<>();
        dialog.setTitle("Add New Match");
        dialog.setHeaderText("Create a new match");

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField homeField = new TextField();
        homeField.setPromptText("e.g. Morocco");
        TextField awayField = new TextField();
        awayField.setPromptText("e.g. Spain");
        TextField dateField = new TextField();
        dateField.setPromptText("2030-06-15T18:00");
        TextField priceField = new TextField();
        priceField.setPromptText("100");
        
        ComboBox<Stade> stadiumCombo = new ComboBox<>();
        stadiumCombo.getItems().addAll(ticketService.getAllStades());
        stadiumCombo.setPromptText("Select Stadium");

        grid.add(new Label("Home Team:"), 0, 0);
        grid.add(homeField, 1, 0);
        grid.add(new Label("Away Team:"), 0, 1);
        grid.add(awayField, 1, 1);
        grid.add(new Label("Date/Time:"), 0, 2);
        grid.add(dateField, 1, 2);
        grid.add(new Label("Stadium:"), 0, 3);
        grid.add(stadiumCombo, 1, 3);
        grid.add(new Label("Base Price (€):"), 0, 4);
        grid.add(priceField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                try {
                    LocalDateTime dateTime = LocalDateTime.parse(dateField.getText());
                    Long stadeId = stadiumCombo.getValue() != null ? stadiumCombo.getValue().getId() : null;
                    return ticketService.createMatch(
                            homeField.getText(),
                            awayField.getText(),
                            dateTime,
                            stadeId,
                            new BigDecimal(priceField.getText())
                    );
                } catch (Exception e) {
                    showAlert("Error", "Invalid input: " + e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(match -> {
            showAlert("Success", "Match created: " + match.getEquipeDomicile() + " vs " + match.getEquipeExterieur());
            showAdminDashboard();
        });
    }

    private void showAddTicketDialog() {
        List<Match> allMatches = ticketService.getAllMatches();
        if (allMatches.isEmpty()) {
            showAlert("Error", "Please create a match first");
            return;
        }

        Dialog<Ticket> dialog = new Dialog<>();
        dialog.setTitle("Add Tickets");
        dialog.setHeaderText("Create tickets for a match");

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        ComboBox<Match> matchCombo = new ComboBox<>();
        matchCombo.getItems().addAll(allMatches);
        matchCombo.setPromptText("Select Match");
        
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Standard", "Premium", "VIP", "Platinum");
        categoryCombo.setValue("Standard");
        
        TextField priceField = new TextField();
        priceField.setPromptText("150");
        TextField quantityField = new TextField();
        quantityField.setPromptText("1000");

        grid.add(new Label("Match:"), 0, 0);
        grid.add(matchCombo, 1, 0);
        grid.add(new Label("Category:"), 0, 1);
        grid.add(categoryCombo, 1, 1);
        grid.add(new Label("Price (€):"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Quantity:"), 0, 3);
        grid.add(quantityField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                try {
                    if (matchCombo.getValue() == null) {
                        showAlert("Error", "Please select a match");
                        return null;
                    }
                    return ticketService.createTicket(
                            matchCombo.getValue().getId(),
                            categoryCombo.getValue(),
                            new BigDecimal(priceField.getText()),
                            Integer.parseInt(quantityField.getText())
                    );
                } catch (Exception e) {
                    showAlert("Error", "Invalid input: " + e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(ticket -> {
            showAlert("Success", "Tickets created: " + ticket.getTotalQuantity() + " x " + ticket.getCategory());
            showAdminDashboard();
        });
    }

    private void showUsersDialog() {
        List<User> allUsers = authService.getAllUsers();
        
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Registered Users");
        dialog.setHeaderText("All registered users (" + allUsers.size() + ")");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setMinWidth(500);

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        
        if (allUsers.isEmpty()) {
            content.getChildren().add(new Label("No registered users yet."));
        } else {
            for (User u : allUsers) {
                HBox row = new HBox(15);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(8));
                row.setStyle("-fx-background-color: rgba(0,0,0,0.1); -fx-background-radius: 5;");
                
                Label name = new Label("👤 " + u.getName());
                name.setStyle("-fx-font-weight: bold;");
                Label email = new Label(u.getEmail());
                Label phone = new Label(u.getPhoneNumber() != null ? u.getPhoneNumber() : "No phone");
                phone.setStyle("-fx-text-fill: gray;");
                
                row.getChildren().addAll(name, email, phone);
                content.getChildren().add(row);
            }
        }

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(300);
        dialog.getDialogPane().setContent(scrollPane);
        
        dialog.showAndWait();
    }

    private void showRegisterDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Register");
        dialog.setHeaderText("Create a new account");

        ButtonType registerButtonType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone (optional)");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Password:"), 0, 3);
        grid.add(passwordField, 1, 3);

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(nameField::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == registerButtonType) {
                try {
                    return authService.registerUser(
                            nameField.getText(),
                            emailField.getText(),
                            phoneField.getText(),
                            passwordField.getText()
                    );
                } catch (Exception e) {
                    showAlert("Error", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(user -> {
            currentUser = user;
            updateAuthUI();
            showAlert("Success", "Welcome, " + user.getName() + "!");
        });
    }

    private void showPurchaseDialog(Ticket ticket) {
        if (currentUser == null) {
            showAlert("Login Required", "Please login to purchase tickets.");
            showLoginDialog();
            return;
        }

        Dialog<Purchase> dialog = new Dialog<>();
        dialog.setTitle("Purchase Tickets");

        Match match = ticket.getMatch();
        String matchInfo = match != null ?
                match.getEquipeDomicile() + " vs " + match.getEquipeExterieur() : "Match";

        dialog.setHeaderText(ticket.getCategory() + " Ticket - " + matchInfo);

        ButtonType purchaseButtonType = new ButtonType("🎫 Confirm Purchase", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(purchaseButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label priceLabel = new Label("Price per ticket: €" + ticket.getPrice());
        Label availableLabel = new Label("Available: " + ticket.getAvailableQuantity() + " tickets");

        Spinner<Integer> quantitySpinner = new Spinner<>(1,
                ticket.getAvailableQuantity() != null ? ticket.getAvailableQuantity() : 1, 1);

        Label totalLabel = new Label("Total: €" + ticket.getPrice());
        totalLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        quantitySpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            BigDecimal total = ticket.getPrice().multiply(BigDecimal.valueOf(newVal));
            totalLabel.setText("Total: €" + total);
        });

        content.getChildren().addAll(priceLabel, availableLabel,
                new Label("Quantity:"), quantitySpinner, totalLabel);

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == purchaseButtonType) {
                try {
                    return ticketService.purchaseTicket(currentUser,
                            ticket.getId(), quantitySpinner.getValue());
                } catch (Exception e) {
                    showAlert("Error", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(purchase -> {
            showAlert("Success", "Purchase successful! Check your tickets in 'My Tickets'.");
            showTicketsPage(); // Refresh to show updated availability
        });
    }

    private void logout() {
        currentUser = null;
        updateAuthUI();
        showAlert("Logged Out", "You have been logged out successfully.");
        showHomePage();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getRoot() {
        return root;
    }
}
