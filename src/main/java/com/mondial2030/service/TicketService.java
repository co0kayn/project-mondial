package com.mondial2030.service;

import com.mondial2030.model.Match;
import com.mondial2030.model.Ticket;
import com.mondial2030.model.Purchase;
import com.mondial2030.model.User;
import com.mondial2030.model.Stade;
import com.mondial2030.dao.MatchDAO;
import com.mondial2030.dao.TicketDAO;
import com.mondial2030.dao.PurchaseDAO;
import com.mondial2030.dao.StadeDAO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Ticket Service using Hibernate DAOs for all database operations.
 */
public class TicketService {

    private final TicketDAO ticketDAO;
    private final MatchDAO matchDAO;
    private final PurchaseDAO purchaseDAO;
    private final StadeDAO stadeDAO;

    public TicketService() {
        this.ticketDAO = new TicketDAO();
        this.matchDAO = new MatchDAO();
        this.purchaseDAO = new PurchaseDAO();
        this.stadeDAO = new StadeDAO();
    }

    // Ticket Operations
    public List<Ticket> getAllTickets() {
        return ticketDAO.findAll();
    }

    public List<Ticket> getAvailableTickets() {
        return ticketDAO.findByAvailableQuantityGreaterThan(0);
    }

    public Optional<Ticket> getTicketById(Long id) {
        if (id == null)
            return Optional.empty();
        return ticketDAO.findById(id);
    }

    public List<Ticket> getTicketsByMatch(Long matchId) {
        return ticketDAO.findByMatchId(matchId);
    }

    public List<Ticket> getAvailableTicketsByMatch(Long matchId) {
        return ticketDAO.findByMatchIdAndAvailableQuantityGreaterThan(matchId, 0);
    }

    public Ticket createTicket(Long matchId, String category, BigDecimal price, Integer quantity) {
        if (matchId == null)
            throw new RuntimeException("Match ID cannot be null");
        Match match = matchDAO.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Match not found"));

        Ticket ticket = new Ticket();
        ticket.setMatch(match);
        ticket.setCategory(category);
        ticket.setPrice(price);
        ticket.setAvailableQuantity(quantity);
        ticket.setTotalQuantity(quantity);

        return ticketDAO.save(ticket);
    }

    public Ticket updateTicket(Long id, String category, BigDecimal price, Integer availableQuantity) {
        if (id == null)
            throw new RuntimeException("Ticket ID cannot be null");
        Ticket ticket = ticketDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setCategory(category);
        ticket.setPrice(price);
        ticket.setAvailableQuantity(availableQuantity);

        return ticketDAO.update(ticket);
    }

    public void deleteTicket(Long id) {
        if (id == null)
            throw new RuntimeException("Ticket ID cannot be null");
        ticketDAO.deleteById(id);
    }

    public int getTotalTicketsAllocatedForMatch(Long matchId) {
        List<Ticket> tickets = ticketDAO.findByMatchId(matchId);
        return tickets.stream()
                .mapToInt(Ticket::getTotalQuantity)
                .sum();
    }

    // Match Operations
    public List<Match> getAllMatches() {
        return matchDAO.findAllByOrderByDateHeureAsc();
    }

    public Optional<Match> getMatchById(Long id) {
        if (id == null)
            return Optional.empty();
        return matchDAO.findById(id);
    }

    public Match createMatch(String equipeDomicile, String equipeExterieur,
            LocalDateTime dateHeure, Long stadeId, BigDecimal prixBase) {
        Match match = new Match();
        match.setEquipeDomicile(equipeDomicile);
        match.setEquipeExterieur(equipeExterieur);
        match.setDateHeure(dateHeure);
        match.setPrixBase(prixBase);
        match.setStatut(com.mondial2030.model.StatutMatch.PREVU);

        if (stadeId != null) {
            stadeDAO.findById(stadeId).ifPresent(match::setStade);
        }

        return matchDAO.save(match);
    }

    public void deleteMatch(Long id) {
        if (id == null)
            throw new RuntimeException("Match ID cannot be null");
        matchDAO.deleteById(id);
    }

    public List<Stade> getAllStades() {
        return stadeDAO.findAll();
    }

    // Purchase Operations
    public Purchase purchaseTicket(User user, Long ticketId, Integer quantity) {
        if (ticketId == null)
            throw new RuntimeException("Ticket ID cannot be null");
        Ticket ticket = ticketDAO.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (ticket.getAvailableQuantity() < quantity) {
            throw new RuntimeException("Not enough tickets available");
        }

        // Reduce available quantity
        ticket.setAvailableQuantity(ticket.getAvailableQuantity() - quantity);
        ticketDAO.update(ticket);

        // Create purchase
        Purchase purchase = new Purchase();
        purchase.setUser(user);
        purchase.setTicket(ticket);
        purchase.setQuantity(quantity);
        purchase.setTotalPrice(ticket.getPrice().multiply(BigDecimal.valueOf(quantity)));

        return purchaseDAO.save(purchase);
    }

    public List<Purchase> getUserPurchases(Long userId) {
        return purchaseDAO.findByUserIdOrderByPurchaseDateDesc(userId);
    }
}
