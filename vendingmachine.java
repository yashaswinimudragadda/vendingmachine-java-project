package vend;

import java.util.Scanner;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

class Product {
    int price;
    int code;
    int quantities;
    static int totalSale = 0; 
    String name;

    Product(String name, int price, int code, int quantities) {
        this.name = name;
        this.price = price;
        this.code = code;
        this.quantities = quantities;
    }

    void update() {
        this.quantities--;
        totalSale += this.price;
    }
}

public class vendingmachine {
    static Product[] inventory;
    static final String DB_URL = "jdbc:sqlite:vending_machine.db";

    // 1. Initialize Database and Table
    public static void initializeDB() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            String sql = "CREATE TABLE IF NOT EXISTS sales_history (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "total_amount INTEGER, " +
                         "sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            stmt.execute(sql);
            
        } catch (Exception e) {
            System.out.println("Database Initialization Error: " + e.getMessage());
        }
    }

    // 2. Insert Sale Record
    public static void saveSaleToDB(int amount) {
        String sql = "INSERT INTO sales_history(total_amount) VALUES(?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, amount);
            pstmt.executeUpdate();
            System.out.println(">>> Success: Transaction stored in database.");
            
        } catch (Exception e) {
            System.out.println("Database Insert Error: " + e.getMessage());
        }
    }

    // 3. View Records (Use this to verify data is stored)
    public static void viewSalesHistory() {
        String sql = "SELECT * FROM sales_history";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.println("\n--- DATABASE SALES LOG ---");
            System.out.printf("%-5s | %-10s | %-20s\n", "ID", "Amount", "Date & Time");
            System.out.println("------------------------------------------");
            
            while (rs.next()) {
                System.out.printf("%-5d | %-7d Rs | %-20s\n", 
                    rs.getInt("id"), 
                    rs.getInt("total_amount"), 
                    rs.getString("sale_date"));
            }
        } catch (Exception e) {
            System.out.println("Error reading DB: " + e.getMessage());
        }
    }

    public static int choose(int code) {
        if (code >= 301 && code <= 303) {
            for (int i = 0; i < inventory.length; i++) {
                if (code == inventory[i].code) return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        initializeDB(); 
        Scanner sc = new Scanner(System.in);
        
        inventory = new Product[] {
            new Product("Munch", 10, 301, 40),
            new Product("Five Star", 5, 302, 50),
            new Product("Water", 15, 303, 60)
        };

        while (true) {
            System.out.println("\n--- Menu ---");
            for (Product p : inventory) {
                System.out.println(p.code + ": " + p.name + " [" + p.price + " Rs] (" + p.quantities + " left)");
            }

            System.out.println("\nEnter code (0 to Exit, 999 to View DB History):");
            int selection = sc.nextInt();
            
            if (selection == 0) break;
            
            // Secret code to verify data
            if (selection == 999) {
                viewSalesHistory();
                continue;
            }

            int index = choose(selection);
            if (index != -1) {
                Product item = inventory[index];
                if (item.quantities > 0) {
                    System.out.print("Price: " + item.price + ". Insert Money: ");
                    int money = sc.nextInt();

                    if (money >= item.price) {
                        item.update();
                        saveSaleToDB(item.price); 
                        System.out.println("Change: " + (money - item.price));
                    } else {
                        System.out.println("Error: Insufficient funds. Need " + (item.price - money) + " more.");
                    }
                } else {
                    System.out.println("Error: Out of stock!");
                }
            } else {
                System.out.println("Error: Invalid code.");
            }
        }
        sc.close();
        System.out.println("System Closed.");
    }
}