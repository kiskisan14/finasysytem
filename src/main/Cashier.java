package main;

import config.*;
import java.util.*;
import java.time.LocalDate;

public class Cashier {
    
    public static String capitalizeWords(String str) {
        String[] words = str.toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                sb.append(Character.toUpperCase(word.charAt(0)))
                  .append(word.substring(1))
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }


    public static void viewProducts(config db) {
        String Query = "SELECT * FROM tbl_bread";
        String[] headers = {"ID", "Product Name", "Type", "Price", "Stock Quantity", "Expiration Date", "Status"};
        String[] columns = {"b_id", "b_name", "b_type", "price", "stock_quantity", "exp_date", "status"};
        db.viewRecords(Query, headers, columns);
    }

    public static void cashierMenu() {
        Scanner sc = new Scanner(System.in);
        config db = new config();

        db.connectDB();
        String resp;
        int action;

        do {
            System.out.println("\n==========================================");
            System.out.println("             💵 CASHIER MENU 💵");
            System.out.println("==========================================");
            System.out.println("| 1. Add Product                        |");
            System.out.println("| 2. Update Product                     |");
            System.out.println("| 3. View Product                       |");
            System.out.println("| 4. Delete Product                     |");
            System.out.println("| 5. Process Sale                       |");
            System.out.println("| 6. View Sales                         |");
            System.out.println("| 7. Logout                             |");
            System.out.println("==========================================");
               
            while (true) {
            System.out.print("👉 Enter your action (1–7): ");
            if (sc.hasNextInt()) {
                action = sc.nextInt();
                if (action >= 1 && action <= 7) {
                    break;
                } else {
                    System.out.println("❌ Invalid choice! Please enter a number between 1 and 7.");
                }
            } else {
                System.out.println("❌ Invalid input! Please enter a number between 1 and 7.");
                sc.next();
            }
        }
            

            switch (action) {
                case 1:
                    System.out.println("\n-- 🥖 ADD NEW BREAD PRODUCT --");

                    sc.nextLine(); // clear leftover newline

                    // 🟤 Bread Name
                    String bname;
                    do {
                        System.out.print("Enter Bread Name: ");
                        bname = sc.nextLine().trim();
                        if (bname.isEmpty()) {
                            System.out.println("❌ Bread name cannot be empty!");
                        }
                    } while (bname.isEmpty());
                    bname = capitalizeWords(bname);

                    // 🟤 Bread Type
                    String btype;
                    do {
                        System.out.print("Enter Bread Type: ");
                        btype = sc.nextLine().trim();
                        if (btype.isEmpty()) {
                            System.out.println("❌ Bread type cannot be empty!");
                        }
                    } while (btype.isEmpty());
                    btype = capitalizeWords(btype);

                    // 🟤 Price Validation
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
                            sc.next(); // clear invalid input
                        }
                    }

                    // 🟤 Stock Validation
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


                case 2:
                    viewProducts(db);
                    System.out.print("Enter ID to Update: ");
                    int id = sc.nextInt();

                    System.out.print("Enter New Name: ");
                    bname = sc.next();
                    System.out.print("Enter New Bread Type: ");
                    btype = sc.next();
                    System.out.print("Enter New Price: ");
                    price = sc.nextDouble();
                    System.out.print("Enter New Quantity: ");
                    stock = sc.nextInt();
                    System.out.print("Enter New Exp. Date (YYYY-MM-DD): ");
                    exp = sc.next();
                    System.out.print("Enter New Status: ");
                    String sts = sc.next();

                    String qry = "UPDATE tbl_bread SET b_name = ?, b_type = ?, price = ?, stock_quantity = ?, exp_date = ?, status = ? WHERE b_id = ?";
                    db.updateRecord(qry, bname, btype, price, stock, exp, sts, id);

                    viewProducts(db);
                    break;

                case 3:
                    viewProducts(db);
                    break;

                case 4:
                    viewProducts(db);
                    System.out.print("Enter ID to Delete: ");
                    id = sc.nextInt();

                    qry = "DELETE FROM tbl_bread WHERE b_id = ?";
                    db.deleteRecord(qry, id);

                    viewProducts(db);
                    break;

                case 5:
                    System.out.println("\n🧾 PROCESS SALES");
                    double grandTotal = 0;
                    List<Map<String, Object>> saleItems = new ArrayList<>();

                    while (true) {
                        viewProducts(db);

                        System.out.print("Enter Bread ID to Sell (or 0 to finish): ");
                        int b_id = sc.nextInt();
                        if (b_id == 0) break;

                        String getQry = "SELECT b_name, price, stock_quantity, exp_date FROM tbl_bread WHERE b_id = ?";
                        List<Map<String, Object>> result = db.fetchRecords(getQry, b_id);

                        if (result.isEmpty()) {
                            System.out.println("❌ Bread not found!");
                            continue;
                        }

                        String b_name = result.get(0).get("b_name").toString();
                        double price1 = Double.parseDouble(result.get(0).get("price").toString());
                        int stock1 = Integer.parseInt(result.get(0).get("stock_quantity").toString());
                        String expDateStr = result.get(0).get("exp_date").toString();

                        java.time.LocalDate expDate1 = java.time.LocalDate.parse(expDateStr);
                        java.time.LocalDate today = java.time.LocalDate.now();

                        if (expDate1.isBefore(today)) {
                            System.out.println("⚠️ Cannot sell '" + b_name + "' — product expired (" + expDate1 + ")");
                            continue;
                        }

                        System.out.print("Enter Quantity Sold for " + b_name + ": ");
                        int quan_sold = sc.nextInt();

                        if (quan_sold > stock1) {
                            System.out.println("❌ Not enough stock available for " + b_name);
                            continue;
                        }

                        double total_price = price1 * quan_sold;
                        grandTotal += total_price;

                        Map<String, Object> item = new HashMap<>();
                        item.put("b_id", b_id);
                        item.put("b_name", b_name);
                        item.put("quan_sold", quan_sold);
                        item.put("price", price1);
                        item.put("total_price", total_price);
                        item.put("stock", stock1);
                        saleItems.add(item);

                        System.out.println("✅ Added " + quan_sold + " x " + b_name + " (₱" + total_price + ")");
                    }

                    if (saleItems.isEmpty()) {
                        System.out.println("❌ No items selected for sale.");
                        break;
                    }

                    System.out.println("\n🧮 GRAND TOTAL: ₱" + grandTotal);
                    System.out.print("Enter Amount Paid: ");
                    double amount_paid = sc.nextDouble();

                    if (amount_paid < grandTotal) {
                        System.out.println("❌ Insufficient payment!");
                        break;
                    }

                    double change = amount_paid - grandTotal;
                    String sale_date = java.time.LocalDate.now().toString();
                    System.out.print("Enter Remarks (e.g., Completed, Pending): ");
                    String remarks = sc.next();

                    int u_id = 1;

                    for (Map<String, Object> item : saleItems) {
                        int b_id = (int) item.get("b_id");
                        int quan_sold = (int) item.get("quan_sold");
                        double total_price = (double) item.get("total_price");
                        int newStock = (int) item.get("stock") - quan_sold;

                        String insertQry = "INSERT INTO tbl_sale (b_id, u_id, quan_sold, total_price, amount_paid, change, sale_date, remarks) " +
                                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                        db.addRecord(insertQry, b_id, u_id, quan_sold, total_price, amount_paid, change, sale_date, remarks);

                        String updateStockQry = "UPDATE tbl_bread SET stock_quantity = ? WHERE b_id = ?";
                        db.updateRecord(updateStockQry, newStock, b_id);
                    }

                    System.out.println("\n✅ All items sold successfully!");
                    System.out.println("💰 Change: ₱" + change);
                    System.out.println("📅 Sale Date: " + sale_date);
                    break;


                case 6:
                    
                    String salesQuery = "SELECT * FROM tbl_sale";
                    String[] salesHeaders = {
                        "Sale ID", "Bread ID", "User ID", "Quantity Sold", 
                        "Total Price", "Amount Paid", "Change", 
                        "Sale Date", "Remarks"
                    };
                    String[] salesColumns = {
                        "s_id", "b_id", "u_id", "quan_sold", 
                        "total_price", "amount_paid", "change", 
                        "sale_date", "remarks"
                    };
                    db.viewRecords(salesQuery, salesHeaders, salesColumns);

                    break;

                case 7:
                    break;
            }

            System.out.print("Continue in Cashier Menu? (y/n): ");
            resp = sc.next();
        } while (resp.equalsIgnoreCase("y"));
        System.out.println("Exiting Cashier Menu...");
    }
}