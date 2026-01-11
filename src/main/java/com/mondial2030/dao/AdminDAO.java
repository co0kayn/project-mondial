package com.mondial2030.dao;

import com.mondial2030.config.HibernateUtil;
import com.mondial2030.model.Admin;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Admin entity using Hibernate SessionFactory.
 */
public class AdminDAO {

    public Admin save(Admin admin) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(admin);
            transaction.commit();
            return admin;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw e;
        }
    }

    public Optional<Admin> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Admin admin = session.get(Admin.class, id);
            return Optional.ofNullable(admin);
        }
    }

    public Optional<Admin> findByUsername(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Admin> query = session.createQuery(
                    "FROM Admin a WHERE a.username = :username", Admin.class);
            query.setParameter("username", username);
            return query.uniqueResultOptional();
        }
    }

    public Optional<Admin> findByUsernameAndPassword(String username, String password) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Admin> query = session.createQuery(
                    "FROM Admin a WHERE a.username = :username AND a.password = :password", Admin.class);
            query.setParameter("username", username);
            query.setParameter("password", password);
            return query.uniqueResultOptional();
        }
    }

    public List<Admin> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Admin", Admin.class).list();
        }
    }
}
