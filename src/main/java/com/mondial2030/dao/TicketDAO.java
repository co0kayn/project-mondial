package com.mondial2030.dao;

import com.mondial2030.config.HibernateUtil;
import com.mondial2030.model.Match;
import com.mondial2030.model.Ticket;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Ticket entity using Hibernate SessionFactory.
 */
public class TicketDAO {

    public Ticket save(Ticket ticket) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(ticket);
            transaction.commit();
            return ticket;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }

    public Ticket update(Ticket ticket) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(ticket);
            transaction.commit();
            return ticket;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }

    public Optional<Ticket> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Ticket ticket = session.get(Ticket.class, id);
            return Optional.ofNullable(ticket);
        }
    }

    public List<Ticket> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Ticket", Ticket.class).list();
        }
    }

    /**
     * Find tickets by match using HQL
     */
    public List<Ticket> findByMatch(Match match) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Ticket> query = session.createQuery(
                    "FROM Ticket t WHERE t.match = :match", Ticket.class);
            query.setParameter("match", match);
            return query.list();
        }
    }

    /**
     * Find tickets by match ID using HQL
     */
    public List<Ticket> findByMatchId(Long matchId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Ticket> query = session.createQuery(
                    "FROM Ticket t WHERE t.match.id = :matchId", Ticket.class);
            query.setParameter("matchId", matchId);
            return query.list();
        }
    }

    /**
     * Find available tickets using HQL
     */
    public List<Ticket> findByAvailableQuantityGreaterThan(Integer quantity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Ticket> query = session.createQuery(
                    "FROM Ticket t WHERE t.availableQuantity > :quantity", Ticket.class);
            query.setParameter("quantity", quantity);
            return query.list();
        }
    }

    /**
     * Find available tickets for a specific match using HQL
     */
    public List<Ticket> findByMatchIdAndAvailableQuantityGreaterThan(Long matchId, Integer quantity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Ticket> query = session.createQuery(
                    "FROM Ticket t WHERE t.match.id = :matchId AND t.availableQuantity > :quantity", Ticket.class);
            query.setParameter("matchId", matchId);
            query.setParameter("quantity", quantity);
            return query.list();
        }
    }

    public void deleteById(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Ticket ticket = session.get(Ticket.class, id);
            if (ticket != null) {
                session.remove(ticket);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }
}
