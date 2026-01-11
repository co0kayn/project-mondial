package com.mondial2030.controller;

import com.mondial2030.TicketingApplication;
import com.mondial2030.model.*;
import com.mondial2030.service.AuthService;
import com.mondial2030.service.TicketService;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * API Controller to handle all REST API requests
 */
public class ApiController {

    private final AuthService authService;
    private final TicketService ticketService;

    public ApiController() {
        this.authService = TicketingApplication.getAuthService();
        this.ticketService = TicketingApplication.getTicketService();
    }

    public String handleRequest(String path, String method, String body, String query) {
        try {
            // Parse path
            String[] parts = path.split("/");
            
            // /api/matches
            if (path.equals("/api/matches") || path.equals("/api/matches/")) {
                if ("GET".equals(method)) {
                    return matchesToJson(ticketService.getAllMatches());
                } else if ("POST".equals(method)) {
                    return createMatch(body);
                }
            }
            
            // /api/matches/{id}
            if (path.matches("/api/matches/\\d+")) {
                Long id = Long.parseLong(parts[3]);
                if ("GET".equals(method)) {
                    return ticketService.getMatchById(id)
                            .map(this::matchToJson)
                            .orElse("{\"error\": \"Match not found\"}");
                } else if ("DELETE".equals(method)) {
                    ticketService.deleteMatch(id);
                    return "{\"success\": true}";
                }
            }

            // /api/tickets
            if (path.equals("/api/tickets") || path.equals("/api/tickets/")) {
                if ("GET".equals(method)) {
                    return ticketsToJson(ticketService.getAllTickets());
                } else if ("POST".equals(method)) {
                    return createTicket(body);
                }
            }

            // /api/tickets/{id}
            if (path.matches("/api/tickets/\\d+")) {
                Long id = Long.parseLong(parts[3]);
                if ("GET".equals(method)) {
                    return ticketService.getTicketById(id)
                            .map(this::ticketToJson)
                            .orElse("{\"error\": \"Ticket not found\"}");
                } else if ("DELETE".equals(method)) {
                    ticketService.deleteTicket(id);
                    return "{\"success\": true}";
                }
            }

            // /api/stades
            if (path.equals("/api/stades") || path.equals("/api/stades/")) {
                return stadesToJson(ticketService.getAllStades());
            }

            // /api/users
            if (path.equals("/api/users") || path.equals("/api/users/")) {
                if ("GET".equals(method)) {
                    return usersToJson(authService.getAllUsers());
                }
            }

            // /api/login
            if (path.equals("/api/login") && "POST".equals(method)) {
                return handleLogin(body);
            }

            // /api/register
            if (path.equals("/api/register") && "POST".equals(method)) {
                return handleRegister(body);
            }

            // /api/purchase
            if (path.equals("/api/purchase") && "POST".equals(method)) {
                return handlePurchase(body);
            }

            // /api/users/{id}/purchases
            if (path.matches("/api/users/\\d+/purchases")) {
                Long userId = Long.parseLong(parts[3]);
                return purchasesToJson(ticketService.getUserPurchases(userId));
            }

            // /api/matches/{id}/allocated-tickets
            if (path.matches("/api/matches/\\d+/allocated-tickets")) {
                Long matchId = Long.parseLong(parts[3]);
                int allocated = ticketService.getTotalTicketsAllocatedForMatch(matchId);
                return "{\"allocatedTickets\": " + allocated + "}";
            }

            return "{\"error\": \"Endpoint not found: " + path + "\"}";
            
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"success\": false, \"error\": \"" + escapeJson(e.getMessage()) + "\"}";
        }
    }

    private String handleLogin(String body) {
        Map<String, String> params = parseFormData(body);
        String email = params.get("email");
        String password = params.get("password");

        return authService.authenticateUser(email, password)
                .map(user -> "{\"success\": true, \"data\": " + userToJson(user) + "}")
                .orElse("{\"success\": false, \"error\": \"Invalid email or password\"}");
    }

    private String handleRegister(String body) {
        Map<String, String> params = parseFormData(body);
        try {
            User user = authService.registerUser(
                    params.get("name"),
                    params.get("email"),
                    params.get("phoneNumber"),
                    params.get("password")
            );
            return "{\"success\": true, \"data\": " + userToJson(user) + "}";
        } catch (Exception e) {
            return "{\"success\": false, \"error\": \"" + escapeJson(e.getMessage()) + "\"}";
        }
    }

    private String handlePurchase(String body) {
        Map<String, String> params = parseFormData(body);
        try {
            Long userId = Long.parseLong(params.get("userId"));
            Long ticketId = Long.parseLong(params.get("ticketId"));
            Integer quantity = Integer.parseInt(params.get("quantity"));

            User user = authService.getUserById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Purchase purchase = ticketService.purchaseTicket(user, ticketId, quantity);
            return "{\"success\": true, \"data\": " + purchaseToJson(purchase) + "}";
        } catch (Exception e) {
            return "{\"success\": false, \"error\": \"" + escapeJson(e.getMessage()) + "\"}";
        }
    }

    private String createMatch(String body) {
        Map<String, String> params = parseFormData(body);
        try {
            String home = params.get("equipeDomicile");
            String away = params.get("equipeExterieur");
            String dateStr = params.get("dateHeure");
            Long stadeId = params.containsKey("stadeId") ? Long.parseLong(params.get("stadeId")) : null;
            BigDecimal price = new BigDecimal(params.get("prixBase"));

            LocalDateTime dateTime = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            Match match = ticketService.createMatch(home, away, dateTime, stadeId, price);
            return "{\"success\": true, \"data\": " + matchToJson(match) + "}";
        } catch (Exception e) {
            return "{\"success\": false, \"error\": \"" + escapeJson(e.getMessage()) + "\"}";
        }
    }

    private String createTicket(String body) {
        Map<String, String> params = parseFormData(body);
        try {
            Long matchId = Long.parseLong(params.get("matchId"));
            String category = params.get("category");
            BigDecimal price = new BigDecimal(params.get("price"));
            Integer quantity = Integer.parseInt(params.get("quantity"));

            Ticket ticket = ticketService.createTicket(matchId, category, price, quantity);
            return "{\"success\": true, \"data\": " + ticketToJson(ticket) + "}";
        } catch (Exception e) {
            return "{\"success\": false, \"error\": \"" + escapeJson(e.getMessage()) + "\"}";
        }
    }

    // Helper methods for parsing
    private Map<String, String> parseFormData(String body) {
        Map<String, String> params = new HashMap<>();
        if (body == null || body.isEmpty()) return params;

        for (String pair : body.split("&")) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
                params.put(key, value);
            }
        }
        return params;
    }

    // JSON serialization methods
    private String matchesToJson(List<Match> matches) {
        return "[" + matches.stream()
                .map(this::matchToJson)
                .collect(Collectors.joining(",")) + "]";
    }

    private String matchToJson(Match match) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(match.getId()).append(",");
        sb.append("\"equipeDomicile\":\"").append(escapeJson(match.getEquipeDomicile())).append("\",");
        sb.append("\"equipeExterieur\":\"").append(escapeJson(match.getEquipeExterieur())).append("\",");
        sb.append("\"dateHeure\":\"").append(match.getDateHeure() != null ? match.getDateHeure().toString() : "").append("\",");
        sb.append("\"prixBase\":").append(match.getPrixBase()).append(",");
        sb.append("\"statut\":\"").append(match.getStatut() != null ? match.getStatut().name() : "").append("\",");
        if (match.getStade() != null) {
            sb.append("\"stade\":").append(stadeToJson(match.getStade()));
        } else {
            sb.append("\"stade\":null");
        }
        sb.append("}");
        return sb.toString();
    }

    private String ticketsToJson(List<Ticket> tickets) {
        return "[" + tickets.stream()
                .map(this::ticketToJson)
                .collect(Collectors.joining(",")) + "]";
    }

    private String ticketToJson(Ticket ticket) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(ticket.getId()).append(",");
        sb.append("\"category\":\"").append(escapeJson(ticket.getCategory())).append("\",");
        sb.append("\"price\":").append(ticket.getPrice()).append(",");
        sb.append("\"availableQuantity\":").append(ticket.getAvailableQuantity()).append(",");
        sb.append("\"totalQuantity\":").append(ticket.getTotalQuantity()).append(",");
        if (ticket.getMatch() != null) {
            sb.append("\"match\":").append(matchToJson(ticket.getMatch()));
        } else {
            sb.append("\"match\":null");
        }
        sb.append("}");
        return sb.toString();
    }

    private String stadesToJson(List<Stade> stades) {
        return "[" + stades.stream()
                .map(this::stadeToJson)
                .collect(Collectors.joining(",")) + "]";
    }

    private String stadeToJson(Stade stade) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(stade.getId()).append(",");
        sb.append("\"nom\":\"").append(escapeJson(stade.getNom())).append("\",");
        sb.append("\"ville\":\"").append(escapeJson(stade.getVille())).append("\",");
        sb.append("\"pays\":\"").append(escapeJson(stade.getPays())).append("\",");
        sb.append("\"capacite\":").append(stade.getCapaciteTotale() != null ? stade.getCapaciteTotale() : 0);
        sb.append("}");
        return sb.toString();
    }

    private String usersToJson(List<User> users) {
        return "[" + users.stream()
                .map(this::userToJson)
                .collect(Collectors.joining(",")) + "]";
    }

    private String userToJson(User user) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(user.getId()).append(",");
        sb.append("\"name\":\"").append(escapeJson(user.getName())).append("\",");
        sb.append("\"email\":\"").append(escapeJson(user.getEmail())).append("\",");
        sb.append("\"phoneNumber\":\"").append(escapeJson(user.getPhoneNumber() != null ? user.getPhoneNumber() : "")).append("\",");
        sb.append("\"createdAt\":\"").append(user.getCreatedAt() != null ? user.getCreatedAt().toString() : "").append("\"");
        sb.append("}");
        return sb.toString();
    }

    private String purchasesToJson(List<Purchase> purchases) {
        return "[" + purchases.stream()
                .map(this::purchaseToJson)
                .collect(Collectors.joining(",")) + "]";
    }

    private String purchaseToJson(Purchase purchase) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(purchase.getId()).append(",");
        sb.append("\"quantity\":").append(purchase.getQuantity()).append(",");
        sb.append("\"totalPrice\":").append(purchase.getTotalPrice()).append(",");
        sb.append("\"purchaseDate\":\"").append(purchase.getPurchaseDate() != null ? purchase.getPurchaseDate().toString() : "").append("\",");
        if (purchase.getTicket() != null) {
            sb.append("\"ticket\":").append(ticketToJson(purchase.getTicket()));
        } else {
            sb.append("\"ticket\":null");
        }
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
