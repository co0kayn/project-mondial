package com.mondial2030.service;

import com.mondial2030.model.Admin;
import com.mondial2030.model.User;
import com.mondial2030.dao.AdminDAO;
import com.mondial2030.dao.UserDAO;

import java.util.List;
import java.util.Optional;

/**
 * Authentication Service using Hibernate DAOs
 */
public class AuthService {

    private final UserDAO userDAO;
    private final AdminDAO adminDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
        this.adminDAO = new AdminDAO();
    }

    // User Authentication
    public Optional<User> authenticateUser(String email, String password) {
        return userDAO.findByEmailAndPassword(email, password);
    }

    public User registerUser(String name, String email, String phoneNumber, String password) {
        if (userDAO.existsByEmail(email)) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setPassword(password);

        return userDAO.save(user);
    }

    public Optional<User> getUserById(Long id) {
        if (id == null)
            return Optional.empty();
        return userDAO.findById(id);
    }

    public Optional<User> getUserByEmail(String email) {
        return userDAO.findByEmail(email);
    }

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    // Admin Authentication
    public Optional<Admin> authenticateAdmin(String username, String password) {
        return adminDAO.findByUsernameAndPassword(username, password);
    }

    public Optional<Admin> getAdminByUsername(String username) {
        return adminDAO.findByUsername(username);
    }
}
