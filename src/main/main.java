package main;

import config.*;
import java.util.*;

public class main {

    public static void viewProducts() {
        String Query = "SELECT * FROM tbl_bread";
        String[] headers = {"ID", "Product Name", "Type", "Price", "Stock Quantity", "Expiration Date", "Status"};
        String[] columns = {"b_id", "b_name", "b_type", "price", "stock_quantity", "exp_date", "status"};
        config conf = new config();
        conf.viewRecords(Query, headers, columns);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        config db = new config();

        db.connectDB();
        String resp;
        int action;

        do {
            System.out.println("\n==========================================");
            System.out.println("         🍞 BREAD SALES TRACKER 🍞");
            System.out.println("==========================================");
            System.out.println("| 1. Register                           |");
            System.out.println("| 2. Login                              |");
            System.out.println("| 3. Exit                               |");
            System.out.println("==========================================");
            
            while (true) {
            System.out.print("👉 Enter your action (1–3): ");
            if (sc.hasNextInt()) {
                action = sc.nextInt();
                if (action >= 1 && action <= 3) {
                    break;
                } else {
                    System.out.println("❌ Invalid choice! Please enter a number between 1 and 3.");
                }
            } else {
                System.out.println("❌ Invalid input! Please enter a number between 1 and 3.");
                sc.next();
            }
        }

            switch (action) {
                case 1:
                    System.out.print("Enter User Name: ");
                    String name = sc.next();
                    System.out.print("Enter Email Address: ");
                    String email = sc.next();

                    while (true) {
                        String qry = "SELECT * FROM tbl_user WHERE u_email = ?";
                        List<Map<String, Object>> result = db.fetchRecords(qry, email);

                        if (result.isEmpty()) {
                            break;
                        } else {
                            System.out.print("Email already exists, Enter another Email: ");
                            email = sc.next();
                        }
                    }

                    System.out.print("Enter user Type (1 - Admin / 2 - Cashier / 3 - HeadBaker): ");
                    int type = sc.nextInt();
                    while (type > 3 || type < 1) {
                        System.out.print("Invalid. Choose 1, 2, or 3 only: ");
                        type = sc.nextInt();
                    }

                    String tp = (type == 1) ? "Admin" : (type == 2) ? "Cashier" : "HeadBaker";

                    System.out.print("Enter Password: ");
                    String pass = sc.next();
                    
                    String hashedPass = config.hashPassword(pass);

                    String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    db.addRecord(sql, name, email, tp, "Pending", hashedPass);

                    break;

                case 2:
                    System.out.print("Enter Email Address: ");
                    String eadd = sc.next();
                    System.out.print("Enter Password: ");
                    String password = sc.next();
                    
                    String hashedpass = config.hashPassword(password);

                    String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = db.fetchRecords(qry, eadd, hashedpass);

                    if (result.isEmpty()) {
                        System.out.println("Invalid Credentials.");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String stat = user.get("u_status").toString();
                        String role = user.get("u_type").toString();

                        if (stat.equalsIgnoreCase("Pending")) {
                            System.out.println("Account is Pending, Contact the Admin.");
                        } else {
                            System.out.println("Login Successfully.");

                            
                            if (role.equalsIgnoreCase("HeadBaker")) {
                                System.out.println("Redirecting to Head Baker Menu...");
                                Head_Baker.headbakerMenu();
                            } else if (role.equalsIgnoreCase("Cashier")) {
                                System.out.println("Redirecting to Cashier Menu...");
                                Cashier.cashierMenu();
                            } else if (role.equalsIgnoreCase("Admin")) {
                                System.out.println("Redirecting to Admin Menu...");
                                Admin.adminMenu();
                            } else {
                                System.out.println("Unknown user role. Contact admin.");
                            }
                        }
                    }
                    break;

                case 3:
                    System.exit(0);
                    break;
            }

            System.out.print("Continue? (y/n): ");
            resp = sc.next();
        } while (resp.equalsIgnoreCase("y"));
        System.out.println("Thank You!");
    }

}