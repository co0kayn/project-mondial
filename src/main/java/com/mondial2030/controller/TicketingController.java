package com.mondial2030.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class TicketingController {

    @FXML
    private Label welcomeLabel;

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome to the Mondial 2030 Ticketing System!");
    }
}