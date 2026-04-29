package com.logistics.service;

import com.logistics.dao.AgentDAO;
import com.logistics.dao.UserDAO;
import com.logistics.model.Agent;
import com.logistics.model.User;
import com.logistics.util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO   = new UserDAO();
    private final AgentDAO agentDAO = new AgentDAO();

    public User registerUser(String name, String email, String plainPassword) throws SQLException {
        if (userDAO.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email already registered");
        }
        User u = new User(0, name, email, PasswordUtil.sha256(plainPassword), "USER");
        userDAO.insert(u);
        return u;
    }

    public User loginUser(String email, String plainPassword) throws SQLException {
        User u = userDAO.findByEmail(email);
        if (u == null) return null;
        return u.getPasswordHash().equals(PasswordUtil.sha256(plainPassword)) ? u : null;
    }

    public Agent loginAgent(String email, String plainPassword) throws SQLException {
        Agent a = agentDAO.findByEmail(email);
        if (a == null || a.getPasswordHash() == null) return null;
        return a.getPasswordHash().equals(PasswordUtil.sha256(plainPassword)) ? a : null;
    }
}
