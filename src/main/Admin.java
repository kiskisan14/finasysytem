package main;

import config.*;
import java.util.*;
import static main.Cashier.capitalizeWords;

public class Admin {

    public static void adminMenu() {
        Scanner sc = new Scanner(System.in);
        config db = new config();
        int choice;
        String again;

        do {
            System.out.println("\n==========================================");
            System.out.println("           🧑‍💼 ADMIN MENU 🧑‍💼");
            System.out.println("==========================================");
            System.out.println("| 1. View All Users                     |");
            System.out.println("| 2. Approve Pending Accounts           |");
            System.out.println("| 3. View Bread Products                |");
            System.out.println("| 4. Add New Bread Product              |");
            System.out.println("| 5. Update Bread Status                |");
            System.out.println("| 6. Delete User Account                |");
            System.out.println("| 7. Logout                             |");
            System.out.println("==========================================");
            
            while (true) {
            System.out.print("👉 Enter your action (1–7): ");
            if (sc.hasNextInt()) {
                choice = sc.nextInt();
                if (choice >= 1 && choice <= 7) {
                    break;
                } else {
                    System.out.println("❌ Invalid choice! Please enter a number between 1 and 7.");
                }
            } else {
                System.out.println("❌ Invalid input! Please enter a number between 1 and 7.");
                sc.next();
            }
        }

            switch (choice) {
                case 1:
                    System.out.println("\n-- Registered Users --");
                    String qry = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user";
                    String[] headers = {"ID", "Name", "Email", "Type", "Status"};
                    String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
                    db.viewRecords(qry, headers, columns);
                    break;

                case 2:
                    System.out.println("\n-- Pending Accounts --");
                    String pendingQry = "SELECT u_id, u_name, u_email, u_type FROM tbl_user WHERE u_status = 'Pending'";
                    String[] pHeaders = {"ID", "Name", "Email", "Type"};
                    String[] pCols = {"u_id", "u_name", "u_email", "u_type"};
                    db.viewRecords(pendingQry, pHeaders, pCols);

                    System.out.print("Enter User ID to Approve: ");
                    int id = sc.nextInt();
                    String updateQry = "UPDATE tbl_user SET u_status = 'Approved' WHERE u_id = ?";
                    db.updateRecord(updateQry, id);
                    System.out.println("✅ Account Approved Successfully!");
                    break;

                case 3:
                    System.out.println("\n-- Bread Products --");
                    String breadQry = "SELECT * FROM tbl_bread";
                    String[] bHeaders = {"ID", "Product Name", "Type", "Price", "Stock Quantity", "Expiration Date", "Status"};
                    String[] bCols = {"b_id", "b_name", "b_type", "price", "stock_quantity", "exp_date", "status"};
                    db.viewRecords(breadQry, bHeaders, bCols);
                    break;

                case 4:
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

                case 5:
                    System.out.println("\n-- Update Bread Status --");
                    System.out.print("Enter Bread ID: ");
                    int bid = sc.nextInt();
                    System.out.print("Enter New Status (Available/Unavailable): ");
                    String status = sc.next();
                    String statQry = "UPDATE tbl_bread SET status = ? WHERE b_id = ?";
                    db.updateRecord(statQry, status, bid);
                    System.out.println("✅ Bread status updated successfully!");
                    break;

                case 6:
                    System.out.println("\n-- 🗑️ Delete User Accounts --");
                    String userQry = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user";
                    String[] delHeaders = {"ID", "Name", "Email", "Type", "Status"};
                    String[] delCols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
                    db.viewRecords(userQry, delHeaders, delCols);

                    sc.nextLine();
                    System.out.print("Enter User IDs to Delete (comma-separated, e.g., 2,5,7): ");
                    String idsInput = sc.nextLine();

                    String[] idsArray = idsInput.split(",");
                    List<Integer> idsToDelete = new ArrayList<>();
                    for (String idStr : idsArray) {
                        try {
                            idsToDelete.add(Integer.parseInt(idStr.trim()));
                        } catch (NumberFormatException e) {
                            System.out.println("⚠️ Invalid ID: " + idStr);
                        }
                    }

                    if (idsToDelete.isEmpty()) {
                        System.out.println("❌ No valid user IDs entered.");
                        break;
                    }

                    System.out.print("⚠️ Are you sure you want to delete " + idsToDelete.size() + " users? (y/n): ");
                    String confirm = sc.next();

                    if (confirm.equalsIgnoreCase("y")) {
                        for (int delId : idsToDelete) {
                            String delQry = "DELETE FROM tbl_user WHERE u_id = ?";
                            db.deleteRecord(delQry, delId);
                            System.out.println("✅ User with ID " + delId + " deleted.");
                        }
                    } else {
                        System.out.println("❌ Deletion cancelled.");
                    }
                    break;


                case 7:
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