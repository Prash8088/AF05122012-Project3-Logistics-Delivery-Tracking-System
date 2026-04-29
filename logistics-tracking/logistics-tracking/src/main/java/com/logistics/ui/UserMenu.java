package com.logistics.ui;

import com.logistics.dao.ShipmentDAO;
import com.logistics.dao.TrackingDAO;
import com.logistics.model.Shipment;
import com.logistics.model.TrackingEvent;
import com.logistics.model.User;
import com.logistics.service.AuthService;
import com.logistics.service.ShipmentService;

import java.util.List;
import java.util.Scanner;

public class UserMenu {

    private final Scanner sc;
    private final AuthService authService = new AuthService();
    private final ShipmentService shipmentService = new ShipmentService();
    private final ShipmentDAO shipmentDAO = new ShipmentDAO();
    private final TrackingDAO trackingDAO = new TrackingDAO();

    public UserMenu(Scanner sc) { this.sc = sc; }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("--- User ---");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Track parcel (no login)");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> { User u = doLogin(); if (u != null) loggedInLoop(u); }
                    case "2" -> doRegister();
                    case "3" -> trackParcelPublic();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private User doLogin() throws Exception {
        System.out.print("Email: ");    String email = sc.nextLine().trim();
        System.out.print("Password: "); String pwd   = sc.nextLine();
        User u = authService.loginUser(email, pwd);
        if (u == null) { System.out.println("Invalid credentials."); return null; }
        System.out.println("Welcome, " + u.getName() + "!");
        return u;
    }

    private void doRegister() throws Exception {
        System.out.print("Name: ");     String name  = sc.nextLine().trim();
        System.out.print("Email: ");    String email = sc.nextLine().trim();
        System.out.print("Password: "); String pwd   = sc.nextLine();
        User u = authService.registerUser(name, email, pwd);
        System.out.println("Registered with id " + u.getId() + ". Please log in.");
    }

    private void loggedInLoop(User u) {
        while (true) {
            System.out.println();
            System.out.println("--- Logged in as " + u.getName() + " ---");
            System.out.println("1. Create shipment");
            System.out.println("2. My shipments");
            System.out.println("3. Track by ID");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();
            try {
                switch (c) {
                    case "1" -> createShipment(u);
                    case "2" -> myShipments(u);
                    case "3" -> trackParcelPublic();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void createShipment(User u) throws Exception {
        System.out.print("Sender name: ");   String sender   = sc.nextLine().trim();
        System.out.print("Receiver name: "); String receiver = sc.nextLine().trim();
        System.out.print("Source city: ");   String source   = sc.nextLine().trim();
        System.out.print("Destination: ");   String dest     = sc.nextLine().trim();
        System.out.print("ETA in days (default 3): ");
        String etaInput = sc.nextLine().trim();
        int eta = etaInput.isEmpty() ? 3 : Integer.parseInt(etaInput);

        Shipment s = shipmentService.createShipment(u.getId(), sender, receiver, source, dest, eta, null);
        System.out.println("Shipment created. Tracking ID: " + s.getTrackingId());
        System.out.println("Estimated delivery: " + s.getEstimatedDelivery());
    }

    private void myShipments(User u) throws Exception {
        List<Shipment> list = shipmentDAO.findByUser(u.getId());
        if (list.isEmpty()) { System.out.println("No shipments yet."); return; }
        printShipmentTable(list);
    }

    private void trackParcelPublic() throws Exception {
        System.out.print("Tracking ID: ");
        String id = sc.nextLine().trim();
        Shipment s = shipmentDAO.findByTrackingId(id);
        if (s == null) { System.out.println("Tracking ID not found."); return; }

        System.out.println();
        System.out.println("Tracking: " + s.getTrackingId());
        System.out.println("From " + s.getSource() + " to " + s.getDestination()
                + " | Status: " + s.getStatus()
                + " | ETA: " + s.getEstimatedDelivery()
                + (s.getAgentName() != null ? " | Agent: " + s.getAgentName() : ""));

        System.out.println();
        System.out.println("--- History ---");
        List<TrackingEvent> events = trackingDAO.findByShipment(s.getId());
        for (TrackingEvent ev : events) {
            System.out.printf("%s | %-17s | %s%s%n",
                    ev.getCreatedAt(),
                    ev.getStatus(),
                    ev.getLocation() == null ? "-" : ev.getLocation(),
                    ev.getNote() != null && !ev.getNote().isBlank() ? " (" + ev.getNote() + ")" : "");
        }
    }

    static void printShipmentTable(List<Shipment> list) {
        System.out.printf("%-14s %-15s %-15s %-20s %-12s %-15s%n",
                "TrackingID", "From", "To", "Receiver", "Status", "Agent");
        System.out.println("-".repeat(94));
        for (Shipment s : list) {
            System.out.printf("%-14s %-15s %-15s %-20s %-12s %-15s%n",
                    s.getTrackingId(),
                    trim(s.getSource(), 15),
                    trim(s.getDestination(), 15),
                    trim(s.getReceiverName(), 20),
                    s.getStatus(),
                    s.getAgentName() == null ? "-" : trim(s.getAgentName(), 15));
        }
    }

    private static String trim(String v, int n) {
        if (v == null) return "";
        return v.length() <= n ? v : v.substring(0, n - 1) + "…";
    }
}
