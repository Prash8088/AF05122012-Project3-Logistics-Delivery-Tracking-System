package com.logistics;

import com.logistics.ui.AdminMenu;
import com.logistics.ui.AgentMenu;
import com.logistics.ui.UserMenu;

import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println();
                System.out.println("=== Logistics & Delivery Tracking System ===");
                System.out.println("1. User");
                System.out.println("2. Admin");
                System.out.println("3. Delivery Agent");
                System.out.println("4. Exit");
                System.out.print("Choose role: ");

                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1" -> new UserMenu(sc).run();
                    case "2" -> new AdminMenu(sc).run();
                    case "3" -> new AgentMenu(sc).run();
                    case "4" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option, please try again.");
                }
            }
        }
    }
}
