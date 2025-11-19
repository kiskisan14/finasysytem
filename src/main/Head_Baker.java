package main;

import config.*;
import java.util.*;
import java.time.LocalDate;
import static main.Cashier.capitalizeWords;

public class Head_Baker {

    public static void headbakerMenu() {
        Scanner sc = new Scanner(System.in);
        config db = new config();
        db.autoMarkExpired();
        
        int choice;
        String again;

        do {
            System.out.println("\n=======================================");
            System.out.println("         🍞 HEAD BAKER MENU 🍞");
            System.out.println("=======================================");
            System.out.println("| 1. View All Bread Products          |");
            System.out.println("| 2. Add New Bread Product            |");
            System.out.println("| 3. Update Bread Stock               |");
            System.out.println("| 4. Mark Bread as Expired            |");
            System.out.println("| 5. View Low Stock Breads            |");
            System.out.println("| 6. Logout                           |");
            System.out.println("=======================================");
            
            while (true) {
            System.out.print("👉 Enter your action (1–6): ");
            if (sc.hasNextInt()) {
                choice = sc.nextInt();
                if (choice >= 1 && choice <= 6) {
                    break;
                } else {
                    System.out.println("❌ Invalid choice! Please enter a number between 1 and 6.");
                }
            } else {
                System.out.println("❌ Invalid input! Please enter a number between 1 and 6.");
                sc.next();
            }
        }

            switch (choice) {
                case 1:
                    System.out.println("\n-- Bread Inventory --");
                    String qry = "SELECT * FROM tbl_bread";
                    String[] headers = {"ID", "Product Name", "Type", "Price", "Stock Quantity", "Expiration Date", "Status"};
                    String[] columns = {"b_id", "b_name", "b_type", "price", "stock_quantity", "exp_date", "status"};
                    db.viewRecords(qry, headers, columns);
                    break;

                case 2:
                    System.out.println("\n-- 🥖 ADD NEW BREAD PRODUCT --");

                    sc.nextLine();

                    String bname;
                    do {
                        System.out.print("Enter Bread Name: ");
                        bname = sc.nextLine().trim();
                        if (bname.isEmpty()) {
                            System.out.println("❌ Bread name cannot be empty!");
                        }
                    } while (bname.isEmpty());
                    bname = capitalizeWords(bname);

                    String btype;
                    do {
                        System.out.print("Enter Bread Type: ");
                        btype = sc.nextLine().trim();
                        if (btype.isEmpty()) {
                            System.out.println("❌ Bread type cannot be empty!");
                        }
                    } while (btype.isEmpty());
                    btype = capitalizeWords(btype);

                    double price = 0;
                    while (true) {
                        System.out.print("Enter Price: ");
                        if (sc.hasNextDouble()) {
                            price = sc.nextDouble();
                            if (price <= 0) {
                                System.out.println("❌ Price must be greater than 0!");
                            } else break;
                        } else {
                            System.out.println("❌ Invalid input! Please enter a number.");
                            sc.next();
                        }
                    }

                    int stock = 0;
                    while (true) {
                        System.out.print("Enter Stock Quantity: ");
                        if (sc.hasNextInt()) {
                            stock = sc.nextInt();
                            if (stock <= 0) {
                                System.out.println("❌ Stock quantity must be greater than 0!");
                            } else break;
                        } else {
                            System.out.println("❌ Invalid input! Please enter a whole number.");
                            sc.next();
                        }
                    }

                    sc.nextLine();

                    String exp = "";
                    java.time.LocalDate expDate = null;
                    while (true) {
                        System.out.print("Enter Expiration Date (YYYY-MM-DD): ");
                        exp = sc.nextLine().trim();
                        try {
                            expDate = java.time.LocalDate.parse(exp);
                            java.time.LocalDate today = java.time.LocalDate.now();
                            if (expDate.isBefore(today)) {
                                System.out.println("❌ Expiration date cannot be in the past!");
                            } else break;
                        } catch (Exception e) {
                            System.out.println("❌ Invalid date format! Please use YYYY-MM-DD.");
                        }
                    }

                    String addQry = "INSERT INTO tbl_bread (b_name, b_type, price, stock_quantity, exp_date, status) VALUES (?, ?, ?, ?, ?, ?)";
                    db.addRecord(addQry, bname, btype, price, stock, expDate.toString(), "Available");

                    System.out.println("\n✅ Bread added successfully!");
                    System.out.println("📦 Product: " + bname + " (" + btype + ")");
                    System.out.println("💰 Price: " + price);
                    System.out.println("📅 Expiration: " + expDate);
                    break;

                case 3:
                    System.out.println("\n-- Update Bread Stock --");
                    System.out.print("Enter Bread ID: ");
                    int id = sc.nextInt();
                    System.out.print("Enter New Stock Quantity: ");
                    int newStock = sc.nextInt();

                    String updateQry = "UPDATE tbl_bread SET stock_quantity = ? WHERE b_id = ?";
                    db.updateRecord(updateQry, newStock, id);
                    System.out.println("✅ Bread stock updated successfully!");
                    break;

                case 4:
                    System.out.println("\n-- Mark Bread as Expired --");

                    String today = LocalDate.now().toString();

                    String autoExpireQry = "UPDATE tbl_bread SET status = 'Expired' WHERE exp_date <= ? AND status != 'Expired'";
                    db.updateRecord(autoExpireQry, today);

                    System.out.println("✅ All breads past their expiration date have been automatically marked as expired.");
                    break;

                case 5:
                    System.out.println("\n-- Low Stock Breads (Less than 10) --");
                    String lowQry = "SELECT * FROM tbl_bread WHERE stock_quantity < 10";
                    String[] headers5 = {"ID", "Product Name", "Type", "Price", "Stock Quantity", "Expiration Date", "Status"};
                    String[] columns5 = {"b_id", "b_name", "b_type", "price", "stock_quantity", "exp_date", "status"};
                    db.viewRecords(lowQry, headers5, columns5);
                    break;

                case 6:
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("❌ Invalid choice. Try again.");
            }

            System.out.print("Perform another action? (y/n): ");
            again = sc.next();
        } while (again.equalsIgnoreCase("y"));
    }
}