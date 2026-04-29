package com.logistics.dao;

import com.logistics.db.DBConnection;
import com.logistics.model.Agent;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AgentDAO {

    public int insert(Agent a) throws SQLException {
        String sql = "INSERT INTO agents (name, contact, email, password) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getName());
            ps.setString(2, a.getContact());
            ps.setString(3, a.getEmail());
            ps.setString(4, a.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                    return a.getId();
                }
            }
        }
        return -1;
    }

    public Agent findByEmail(String email) throws SQLException {
        String sql = "SELECT agent_id, name, contact, email, password FROM agents WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Agent findById(int id) throws SQLException {
        String sql = "SELECT agent_id, name, contact, email, password FROM agents WHERE agent_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Agent> findAll() throws SQLException {
        String sql = "SELECT agent_id, name, contact, email, password FROM agents ORDER BY agent_id";
        List<Agent> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Agent map(ResultSet rs) throws SQLException {
        return new Agent(
                rs.getInt("agent_id"),
                rs.getString("name"),
                rs.getString("contact"),
                rs.getString("email"),
                rs.getString("password")
        );
    }
}
