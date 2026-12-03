package com.flightreservation.controller;

import com.flightreservation.data.CustomerDAO;
import com.flightreservation.data.UserDAO;
import com.flightreservation.model.Customer;
import com.flightreservation.model.User;
import com.flightreservation.model.UserRole;

/**
 * Controller coordinating user authentication and registration use cases.
 * Stereotype: <<control>>
 */
public class AuthController {
    private final UserDAO userDAO;
    private final CustomerDAO customerDAO;

    public AuthController() {
        this.userDAO = new UserDAO();
        this.customerDAO = new CustomerDAO();
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return null;
        }
        return userDAO.authenticate(username.trim(), password.trim());
    }

    public void logout() {
        // Session cleared by MainFrame
    }

    public boolean registerCustomer(String username, String password, String firstName,
                                    String lastName, String email, String phone) {
        if (isBlank(username) || isBlank(password) || isBlank(firstName) || isBlank(lastName) || isBlank(email)) {
            return false;
        }
        if (userDAO.findByUsername(username.trim()) != null) {
            return false; // Username already taken
        }

        int userId = userDAO.createUser(username.trim(), password.trim(), UserRole.CUSTOMER);
        if (userId <= 0) {
            return false;
        }

        Customer customer = new Customer(userId, username.trim(), password.trim(), 0,
                firstName.trim(),
                lastName.trim(),
                email.trim(),
                phone != null ? phone.trim() : "");

        int customerId = customerDAO.createCustomer(customer);
        return customerId > 0;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
