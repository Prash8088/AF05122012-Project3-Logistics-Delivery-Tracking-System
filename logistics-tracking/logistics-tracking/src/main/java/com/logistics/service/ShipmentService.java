package com.logistics.service;

import com.logistics.dao.ShipmentDAO;
import com.logistics.dao.TrackingDAO;
import com.logistics.db.DBConnection;
import com.logistics.model.Shipment;
import com.logistics.model.Shipment.Status;
import com.logistics.model.TrackingEvent;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Wraps shipment + tracking writes in transactions so they stay consistent.
 */
public class ShipmentService {

    private static final SecureRandom RNG = new SecureRandom();
    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final ShipmentDAO shipmentDAO = new ShipmentDAO();
    private final TrackingDAO trackingDAO = new TrackingDAO();

    /** Allowed forward-only transitions. */
    private static final Map<Status, Set<Status>> ALLOWED = Map.of(
            Status.DISPATCHED,        EnumSet.of(Status.IN_TRANSIT, Status.CANCELLED),
            Status.IN_TRANSIT,        EnumSet.of(Status.OUT_FOR_DELIVERY, Status.CANCELLED),
            Status.OUT_FOR_DELIVERY,  EnumSet.of(Status.DELIVERED, Status.CANCELLED),
            Status.DELIVERED,         EnumSet.noneOf(Status.class),
            Status.CANCELLED,         EnumSet.noneOf(Status.class)
    );

    /**
     * Creates a shipment AND its initial DISPATCHED tracking event in one transaction.
     */
    public Shipment createShipment(int userId, String sender, String receiver,
                                   String source, String destination,
                                   int etaDays, Integer agentId) throws SQLException {

        Shipment s = new Shipment();
        s.setTrackingId(generateUniqueTrackingId());
        s.setUserId(userId);
        s.setSenderName(sender);
        s.setReceiverName(receiver);
        s.setSource(source);
        s.setDestination(destination);
        s.setStatus(Status.DISPATCHED);
        s.setEstimatedDelivery(LocalDate.now().plusDays(etaDays));
        s.setAgentId(agentId);

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                shipmentDAO.insert(conn, s);

                TrackingEvent ev = new TrackingEvent();
                ev.setShipmentId(s.getId());
                ev.setStatus(Status.DISPATCHED);
                ev.setLocation(source);
                ev.setNote("Shipment created and dispatched");
                trackingDAO.insert(conn, ev);

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return s;
    }

    /**
     * Updates a shipment's status AND appends a tracking event atomically.
     * Throws IllegalStateException for invalid transitions.
     */
    public synchronized void updateStatus(int shipmentId, Status newStatus,
                                          String location, String note) throws SQLException {
        Shipment current = shipmentDAO.findById(shipmentId);
        if (current == null) throw new IllegalArgumentException("Shipment not found: " + shipmentId);

        Set<Status> allowed = ALLOWED.get(current.getStatus());
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new IllegalStateException(
                    "Invalid transition: " + current.getStatus() + " → " + newStatus);
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                shipmentDAO.updateStatus(conn, shipmentId, newStatus);

                TrackingEvent ev = new TrackingEvent();
                ev.setShipmentId(shipmentId);
                ev.setStatus(newStatus);
                ev.setLocation(location);
                ev.setNote(note);
                trackingDAO.insert(conn, ev);

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private String generateUniqueTrackingId() throws SQLException {
        for (int i = 0; i < 5; i++) {
            String candidate = "TRK-" + randomCode(8);
            if (!shipmentDAO.trackingIdExists(candidate)) return candidate;
        }
        throw new IllegalStateException("Could not generate a unique tracking id");
    }

    private String randomCode(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) sb.append(ALPHABET.charAt(RNG.nextInt(ALPHABET.length())));
        return sb.toString();
    }
}
