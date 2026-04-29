package com.logistics.dao;

import com.logistics.db.DBConnection;
import com.logistics.model.Shipment;
import com.logistics.model.TrackingEvent;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrackingDAO {

    /** Add a tracking event using a caller-provided connection (for transactional flow). */
    public int insert(Connection conn, TrackingEvent e) throws SQLException {
        String sql = "INSERT INTO tracking_history (shipment_id, status, location, note) " +
                     "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getShipmentId());
            ps.setString(2, e.getStatus().name());
            ps.setString(3, e.getLocation());
            ps.setString(4, e.getNote());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                    return e.getId();
                }
            }
        }
        return -1;
    }

    public List<TrackingEvent> findByShipment(int shipmentId) throws SQLException {
        String sql = "SELECT history_id, shipment_id, status, location, note, created_at " +
                     "FROM tracking_history WHERE shipment_id = ? ORDER BY created_at ASC, history_id ASC";
        List<TrackingEvent> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TrackingEvent(
                            rs.getInt("history_id"),
                            rs.getInt("shipment_id"),
                            Shipment.Status.valueOf(rs.getString("status")),
                            rs.getString("location"),
                            rs.getString("note"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                    ));
                }
            }
        }
        return list;
    }
}
