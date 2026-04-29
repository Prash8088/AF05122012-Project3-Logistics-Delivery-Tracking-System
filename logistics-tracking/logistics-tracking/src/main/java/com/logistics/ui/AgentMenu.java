package com.logistics.ui;

import com.logistics.dao.ShipmentDAO;
import com.logistics.model.Agent;
import com.logistics.model.Shipment;
import com.logistics.model.Shipment.Status;
import com.logistics.service.AuthService;
import com.logistics.service.ShipmentService;

import java.util.List;
import java.util.Scanner;

public class AgentMenu {

    private final Scanner sc;
    private final AuthService authService = new AuthService();
    private final ShipmentService shipmentService = new ShipmentService();
    private final ShipmentDAO shipmentDAO = new ShipmentDAO();

    public AgentMenu(Scanner sc) { this.sc = sc; }

    public void run() {
        try {
            System.out.print("Agent email: ");    String email = sc.nextLine().trim();
            System.out.print("Agent password: "); String pwd   = sc.nextLine();
            Agent a = authService.loginAgent(email, pwd);
            if (a == null) { System.out.println("Invalid credentials."); return; }
            System.out.println("Welcome, " + a.getName());
            loop(a);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void loop(Agent a) {
        while (true) {
            System.out.println();
            System.out.println("--- Agent ---");
            System.out.println("1. My assigned shipments");
            System.out.println("2. Update shipment status");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();
            try {
                switch (c) {
                    case "1" -> myShipments(a);
                    case "2" -> updateStatus();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void myShipments(Agent a) throws Exception {
        List<Shipment> list = shipmentDAO.findByAgent(a.getId());
        if (list.isEmpty()) { System.out.println("No assignments."); return; }
        UserMenu.printShipmentTable(list);
    }

    private void updateStatus() throws Exception {
        System.out.print("Shipment ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("New status (IN_TRANSIT / OUT_FOR_DELIVERY / DELIVERED): ");
        Status status = Status.valueOf(sc.nextLine().trim().toUpperCase());
        System.out.print("Location: "); String loc  = sc.nextLine().trim();
        System.out.print("Note: ");     String note = sc.nextLine().trim();
        shipmentService.updateStatus(id, status, loc, note);
        System.out.println("Status updated.");
    }
}
