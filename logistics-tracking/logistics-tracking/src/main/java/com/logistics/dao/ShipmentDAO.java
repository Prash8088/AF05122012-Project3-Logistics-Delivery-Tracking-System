package com.logistics.dao;

import com.logistics.db.DBConnection;
import com.logistics.model.Shipment;
import com.logistics.model.Shipment.Status;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShipmentDAO {

    /**
     * Insert a shipment using a caller-provided connection so it can participate in a transaction.
     */
    public int insert(Connection conn, Shipment s) throws SQLException {
        String sql = "INSERT INTO shipments (tracking_id, user_id, sender_name, receiver_name, " +
                     "  source, destination, status, estimated_delivery, agent_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getTrackingId());
            ps.setInt(2, s.getUserId());
            ps.setString(3, s.getSenderName());
            ps.setString(4, s.getReceiverName());
            ps.setString(5, s.getSource());
            ps.setString(6, s.getDestination());
            ps.setString(7, s.getStatus().name());
            if (s.getEstimatedDelivery() != null) {
                ps.setDate(8, Date.valueOf(s.getEstimatedDelivery()));
            } else {
                ps.setNull(8, Types.DATE);
            }
            if (s.getAgentId() != null) ps.setInt(9, s.getAgentId());
            else ps.setNull(9, Types.INTEGER);

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    s.setId(rs.getInt(1));
                    return s.getId();
                }
            }
        }
        return -1;
    }

    public boolean trackingIdExists(String trackingId) throws SQLException {
        String sql = "SELECT 1 FROM shipments WHERE tracking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trackingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Shipment findByTrackingId(String trackingId) throws SQLException {
        String sql = baseSelect() + " WHERE s.tracking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trackingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Shipment findById(int id) throws SQLException {
        String sql = baseSelect() + " WHERE s.shipment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Shipment> findByUser(int userId) throws SQLException {
        String sql = baseSelect() + " WHERE s.user_id = ? ORDER BY s.created_at DESC";
        return query(sql, ps -> ps.setInt(1, userId));
    }

    public List<Shipment> findByAgent(int agentId) throws SQLException {
        String sql = baseSelect() + " WHERE s.agent_id = ? ORDER BY s.created_at DESC";
        return query(sql, ps -> ps.setInt(1, agentId));
    }

    public List<Shipment> findAll() throws SQLException {
        String sql = baseSelect() + " ORDER BY s.created_at DESC";
        return query(sql, ps -> { });
    }

    public boolean updateStatus(Connection conn, int shipmentId, Status status) throws SQLException {
        String sql = "UPDATE shipments SET status = ? WHERE shipment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, shipmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean assignAgent(int shipmentId, int agentId) throws SQLException {
        String sql = "UPDATE shipments SET agent_id = ? WHERE shipment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, agentId);
            ps.setInt(2, shipmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int shipmentId) throws SQLException {
        String sql = "DELETE FROM shipments WHERE shipment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipmentId);
            return ps.executeUpdate() > 0;
        }
    }

    // ------------- helpers -------------

    private String baseSelect() {
        return "SELECT s.shipment_id, s.tracking_id, s.user_id, s.sender_name, s.receiver_name, " +
               "       s.source, s.destination, s.status, s.estimated_delivery, " +
               "       s.agent_id, a.name AS agent_name, s.created_at, s.updated_at " +
               "FROM shipments s LEFT JOIN agents a ON a.agent_id = s.agent_id";
    }

    @FunctionalInterface
    private interface PsBinder { void bind(PreparedStatement ps) throws SQLException; }

    private List<Shipment> query(String sql, PsBinder binder) throws SQLException {
        List<Shipment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Shipment map(ResultSet rs) throws SQLException {
        Shipment s = new Shipment();
        s.setId(rs.getInt("shipment_id"));
        s.setTrackingId(rs.getString("tracking_id"));
        s.setUserId(rs.getInt("user_id"));
        s.setSenderName(rs.getString("sender_name"));
        s.setReceiverName(rs.getString("receiver_name"));
        s.setSource(rs.getString("source"));
        s.setDestination(rs.getString("destination"));
        s.setStatus(Status.valueOf(rs.getString("status")));
        Date est = rs.getDate("estimated_delivery");
        if (est != null) s.setEstimatedDelivery(est.toLocalDate());
        int agentId = rs.getInt("agent_id");
        if (!rs.wasNull()) s.setAgentId(agentId);
        s.setAgentName(rs.getString("agent_name"));
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp u = rs.getTimestamp("updated_at");
        if (c != null) s.setCreatedAt(c.toLocalDateTime());
        if (u != null) s.setUpdatedAt(u.toLocalDateTime());
        return s;
    }
}
