package com.mondial2030.dao;

import com.mondial2030.config.HibernateUtil;
import com.mondial2030.model.Purchase;
import com.mondial2030.model.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Purchase entity using Hibernate SessionFactory.
 */
public class PurchaseDAO {

    public Purchase save(Purchase purchase) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(purchase);
            transaction.commit();
            return purchase;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }

    public Purchase update(Purchase purchase) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(purchase);
            transaction.commit();
            return purchase;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }

    public Optional<Purchase> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Purchase purchase = session.get(Purchase.class, id);
            return Optional.ofNullable(purchase);
        }
    }

    public List<Purchase> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Purchase", Purchase.class).list();
        }
    }

    /**
     * Find purchases by user using HQL
     */
    public List<Purchase> findByUser(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Purchase> query = session.createQuery(
                    "FROM Purchase p WHERE p.user = :user", Purchase.class);
            query.setParameter("user", user);
            return query.list();
        }
    }

    /**
     * Find purchases by user ID using HQL
     */
    public List<Purchase> findByUserId(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Purchase> query = session.createQuery(
                    "FROM Purchase p WHERE p.user.id = :userId", Purchase.class);
            query.setParameter("userId", userId);
            return query.list();
        }
    }

    /**
     * Find purchases by user ID ordered by date descending using HQL
     */
    public List<Purchase> findByUserIdOrderByPurchaseDateDesc(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Purchase> query = session.createQuery(
                    "FROM Purchase p WHERE p.user.id = :userId ORDER BY p.purchaseDate DESC", Purchase.class);
            query.setParameter("userId", userId);
            return query.list();
        }
    }

    public void deleteById(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Purchase purchase = session.get(Purchase.class, id);
            if (purchase != null) {
                session.remove(purchase);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }
}
