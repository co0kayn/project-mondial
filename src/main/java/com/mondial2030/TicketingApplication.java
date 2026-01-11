package com.mondial2030;

import com.mondial2030.service.AuthService;
import com.mondial2030.service.TicketService;

/**
 * Mondial 2030 Ticketing Application Logic
 */
public class TicketingApplication {

    private static AuthService authService;
    private static TicketService ticketService;

    public static void init() {
        // Initialize services
        authService = new AuthService();
        ticketService = new TicketService();
    }

    public static AuthService getAuthService() {
        return authService;
    }

    public static TicketService getTicketService() {
        return ticketService;
    }
}