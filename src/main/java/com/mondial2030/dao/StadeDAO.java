package com.mondial2030.dao;

import com.mondial2030.config.HibernateUtil;
import com.mondial2030.model.Stade;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Stade entity using Hibernate SessionFactory.
 */
public class StadeDAO {

    public Stade save(Stade stade) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(stade);
            transaction.commit();
            return stade;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }

    public Stade update(Stade stade) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(stade);
            transaction.commit();
            return stade;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }

    public Optional<Stade> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Stade stade = session.get(Stade.class, id);
            return Optional.ofNullable(stade);
        }
    }

    public List<Stade> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Stade", Stade.class).list();
        }
    }

    public void deleteById(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Stade stade = session.get(Stade.class, id);
            if (stade != null) {
                session.remove(stade);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }
}
