package com.logistics.ui;

import com.logistics.dao.AgentDAO;
import com.logistics.dao.ShipmentDAO;
import com.logistics.model.Agent;
import com.logistics.model.Shipment;
import com.logistics.model.Shipment.Status;
import com.logistics.model.User;
import com.logistics.service.AuthService;
import com.logistics.service.ShipmentService;
import com.logistics.util.PasswordUtil;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private final Scanner sc;
    private final AuthService authService = new AuthService();
    private final ShipmentService shipmentService = new ShipmentService();
    private final ShipmentDAO shipmentDAO = new ShipmentDAO();
    private final AgentDAO agentDAO = new AgentDAO();

    public AdminMenu(Scanner sc) { this.sc = sc; }

    public void run() {
        try {
            System.out.print("Admin email: ");    String email = sc.nextLine().trim();
            System.out.print("Admin password: "); String pwd   = sc.nextLine();
            User u = authService.loginUser(email, pwd);
            if (u == null || !"ADMIN".equals(u.getRole())) {
                System.out.println("Invalid admin credentials.");
                return;
            }
            System.out.println("Welcome, " + u.getName() + " (admin)");
            loop();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void loop() {
        while (true) {
            System.out.println();
            System.out.println("--- Admin ---");
            System.out.println("1. View all shipments");
            System.out.println("2. Update shipment status");
            System.out.println("3. Assign agent to shipment");
            System.out.println("4. Delete shipment");
            System.out.println("5. List agents");
            System.out.println("6. Add agent");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();
            try {
                switch (c) {
                    case "1" -> listAll();
                    case "2" -> updateStatus();
                    case "3" -> assignAgent();
                    case "4" -> deleteShipment();
                    case "5" -> listAgents();
                    case "6" -> addAgent();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void listAll() throws Exception {
        List<Shipment> all = shipmentDAO.findAll();
        if (all.isEmpty()) { System.out.println("No shipments."); return; }
        UserMenu.printShipmentTable(all);
    }

    private void updateStatus() throws Exception {
        System.out.print("Shipment ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("New status (IN_TRANSIT / OUT_FOR_DELIVERY / DELIVERED / CANCELLED): ");
        Status status = Status.valueOf(sc.nextLine().trim().toUpperCase());
        System.out.print("Location: "); String loc  = sc.nextLine().trim();
        System.out.print("Note: ");     String note = sc.nextLine().trim();
        shipmentService.updateStatus(id, status, loc, note);
        System.out.println("Status updated.");
    }

    private void assignAgent() throws Exception {
        System.out.print("Shipment ID: ");
        int sid = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Agent ID: ");
        int aid = Integer.parseInt(sc.nextLine().trim());
        boolean ok = shipmentDAO.assignAgent(sid, aid);
        System.out.println(ok ? "Agent assigned." : "Update failed.");
    }

    private void deleteShipment() throws Exception {
        System.out.print("Shipment ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        boolean ok = shipmentDAO.delete(id);
        System.out.println(ok ? "Deleted." : "Delete failed.");
    }

    private void listAgents() throws Exception {
        List<Agent> agents = agentDAO.findAll();
        if (agents.isEmpty()) { System.out.println("No agents."); return; }
        System.out.printf("%-4s %-25s %-20s %-25s%n", "ID", "Name", "Contact", "Email");
        System.out.println("-".repeat(76));
        for (Agent a : agents) {
            System.out.printf("%-4d %-25s %-20s %-25s%n",
                    a.getId(), a.getName(), a.getContact(),
                    a.getEmail() == null ? "-" : a.getEmail());
        }
    }

    private void addAgent() throws Exception {
        System.out.print("Name: ");    String name    = sc.nextLine().trim();
        System.out.print("Contact: "); String contact = sc.nextLine().trim();
        System.out.print("Email (optional): "); String email = sc.nextLine().trim();
        System.out.print("Password (optional, for agent login): ");
        String pwd = sc.nextLine();

        Agent a = new Agent();
        a.setName(name);
        a.setContact(contact);
        a.setEmail(email.isBlank() ? null : email);
        a.setPasswordHash(pwd.isBlank() ? null : PasswordUtil.sha256(pwd));
        int id = agentDAO.insert(a);
        System.out.println("Agent added with id " + id);
    }
}
