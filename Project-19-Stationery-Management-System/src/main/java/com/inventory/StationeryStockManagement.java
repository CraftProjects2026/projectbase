package com.stationery;

import java.sql.*;
import java.util.Scanner;

public class StationeryStockManagement {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("  STATIONERY STOCK MANAGEMENT SYSTEM");
        System.out.println("======================================");

        try (Connection con = DBConnection.getConnection()) {
            System.out.println("Database Connected Successfully!");

        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            System.out.println(e.getMessage());
            return;
        }

        while (true) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Add New Stationery Item");
            System.out.println("2. View All Items");
            System.out.println("3. Search Item");
            System.out.println("4. Update Item");
            System.out.println("5. Delete Item");
            System.out.println("6. Add Stock");
            System.out.println("7. Record Item Sale");
            System.out.println("8. View Low Stock Items");
            System.out.println("9. View Available Stock");
            System.out.println("10. View Sales History");
            System.out.println("11. Generate Stock Report");
            System.out.println("12. Exit");

            System.out.print("Enter Your Choice: ");

            int choice = readInt();

            switch (choice) {

                case 1:
                    addItem();
                    break;

                case 2:
                    viewAllItems();
                    break;

                case 3:
                    searchItem();
                    break;

                case 4:
                    updateItem();
                    break;

                case 5:
                    deleteItem();
                    break;

                case 6:
                    addStock();
                    break;

                case 7:
                    recordSale();
                    break;

                case 8:
                    viewLowStock();
                    break;

                case 9:
                    viewAvailableStock();
                    break;

                case 10:
                    viewSalesHistory();
                    break;

                case 11:
                    generateStockReport();
                    break;

                case 12:
                    System.out.println("Thank You!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }

    // Read Integer
    static int readInt() {

        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }

    // Read Decimal
    static double readDouble() {

        while (true) {
            try {
                double value = Double.parseDouble(sc.nextLine().trim());

                if (!Double.isFinite(value)) {
                    throw new NumberFormatException();
                }

                return value;

            } catch (NumberFormatException e) {
                System.out.print("Enter a valid amount: ");
            }
        }
    }

// Add New Item
    static void addItem() {

        String sql = "INSERT INTO stationery_items "
                + "(item_code, item_name, category, brand, "
                + "purchase_price, selling_price, quantity, reorder_level) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Enter Item Code: ");
            String code = sc.nextLine();

            System.out.print("Enter Item Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Category: ");
            String category = sc.nextLine();

            System.out.print("Enter Brand: ");
            String brand = sc.nextLine();

            System.out.print("Enter Purchase Price: ");
            double purchase = readDouble();

            System.out.print("Enter Selling Price: ");
            double selling = readDouble();

            System.out.print("Enter Quantity: ");
            int quantity = readInt();

            System.out.print("Enter Reorder Level: ");
            int reorder = readInt();

            if (code.isBlank() || name.isBlank()
                    || purchase < 0 || selling < 0
                    || quantity < 0 || reorder < 0) {

                System.out.println("Invalid item details!");
                return;
            }

            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, category);
            ps.setString(4, brand);
            ps.setDouble(5, purchase);
            ps.setDouble(6, selling);
            ps.setInt(7, quantity);
            ps.setInt(8, reorder);

            ps.executeUpdate();

            System.out.println("Stationery Item Added Successfully!");

        } catch (SQLException e) {
            System.out.println("Error Adding Item: " + e.getMessage());
        }
    }
// View All Items
    static void viewAllItems() {

        String sql = "SELECT * FROM stationery_items ORDER BY item_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n========== STATIONERY ITEMS ==========");

            System.out.printf(
                    "%-5s %-10s %-20s %-15s %-10s %-10s %-10s%n",
                    "ID", "Code", "Name", "Category",
                    "Brand", "Price", "Quantity"
            );

            while (rs.next()) {

                System.out.printf(
                        "%-5d %-10s %-20s %-15s %-10s %-10.2f %-10d%n",
                        rs.getInt("item_id"),
                        rs.getString("item_code"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getString("brand"),
                        rs.getDouble("selling_price"),
                        rs.getInt("quantity")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
// Search Item
    static void searchItem() {

        System.out.print("Enter Item ID, Name or Code: ");
        String search = sc.nextLine();

        String sql = "SELECT * FROM stationery_items "
                + "WHERE item_id = ? OR item_name LIKE ? "
                + "OR item_code LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            Integer id = null;

            try {
                id = Integer.parseInt(search);
            } catch (NumberFormatException ignored) {
            }

            if (id == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, id);
            }

            ps.setString(2, "%" + search + "%");
            ps.setString(3, "%" + search + "%");

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.isBeforeFirst()) {
                    System.out.println("No Item Found!");
                    return;
                }

                while (rs.next()) {
                    displayItem(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Search Error: " + e.getMessage());
        }
    }
// Display Item Details
    static void displayItem(ResultSet rs) throws SQLException {

        System.out.println("\n---------- ITEM DETAILS ----------");
        System.out.println("Item ID       : " + rs.getInt("item_id"));
        System.out.println("Item Code     : " + rs.getString("item_code"));
        System.out.println("Item Name     : " + rs.getString("item_name"));
        System.out.println("Category      : " + rs.getString("category"));
        System.out.println("Brand         : " + rs.getString("brand"));
        System.out.println("Purchase Price: " + rs.getDouble("purchase_price"));
        System.out.println("Selling Price : " + rs.getDouble("selling_price"));
        System.out.println("Quantity      : " + rs.getInt("quantity"));
        System.out.println("Reorder Level : " + rs.getInt("reorder_level"));
    }

    // Update Item
    static void updateItem() {

        System.out.print("Enter Item ID to Update: ");
        int id = readInt();

        String sql = "UPDATE stationery_items SET "
                + "item_name=?, category=?, brand=?, "
                + "purchase_price=?, selling_price=?, reorder_level=? "
                + "WHERE item_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Enter New Item Name: ");
            String name = sc.nextLine();

            System.out.print("Enter New Category: ");
            String category = sc.nextLine();

            System.out.print("Enter New Brand: ");
            String brand = sc.nextLine();

            System.out.print("Enter New Purchase Price: ");
            double purchase = readDouble();

            System.out.print("Enter New Selling Price: ");
            double selling = readDouble();

            System.out.print("Enter New Reorder Level: ");
            int reorder = readInt();

            if (name.isBlank() || purchase < 0
                    || selling < 0 || reorder < 0) {

                System.out.println("Invalid Details!");
                return;
            }

            ps.setString(1, name);
            ps.setString(2, category);
            ps.setString(3, brand);
            ps.setDouble(4, purchase);
            ps.setDouble(5, selling);
            ps.setInt(6, reorder);
            ps.setInt(7, id);

            int rows = ps.executeUpdate();

            System.out.println(rows > 0
                    ? "Item Updated Successfully!"
                    : "Item Not Found!");

        } catch (SQLException e) {
            System.out.println("Update Error: " + e.getMessage());
        }
    }

    // Delete Item
    static void deleteItem() {

        System.out.print("Enter Item ID to Delete: ");
        int id = readInt();

        System.out.print("Are you sure? (Y/N): ");
        String confirm = sc.nextLine();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Delete Cancelled!");
            return;
        }

        String sql = "DELETE FROM stationery_items WHERE item_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            System.out.println(rows > 0
                    ? "Item Deleted Successfully!"
                    : "Item Not Found!");

        } catch (SQLException e) {
            System.out.println(
                    "Cannot delete this item. It may have sales history."
            );
        }
    }

    // Add Stock
    static void addStock() {

        System.out.print("Enter Item ID: ");
        int id = readInt();

        System.out.print("Enter Quantity to Add: ");
        int quantity = readInt();

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero!");
            return;
        }

        String sql = "UPDATE stationery_items "
                + "SET quantity = quantity + ? WHERE item_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            System.out.println(rows > 0
                    ? "Stock Updated Successfully!"
                    : "Item Not Found!");

        } catch (SQLException e) {
            System.out.println("Stock Error: " + e.getMessage());
        }
    }
// Record Sale
    static void recordSale() {

        System.out.print("Enter Item ID: ");
        int id = readInt();

        System.out.print("Enter Quantity Sold: ");
        int quantity = readInt();

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero!");
            return;
        }

        String selectSql =
                "SELECT quantity, selling_price FROM stationery_items "
                + "WHERE item_id=? FOR UPDATE";

        String updateSql =
                "UPDATE stationery_items SET quantity=quantity-? "
                + "WHERE item_id=?";

        String insertSql =
                "INSERT INTO stationery_sales "
                + "(item_id, quantity_sold, selling_price, total_amount) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int available;
                double price;

                try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            System.out.println("Item Not Found!");
                            con.rollback();
                            return;
                        }

                        available = rs.getInt("quantity");
                        price = rs.getDouble("selling_price");
                    }
                }

                if (available < quantity) {
                    System.out.println("Insufficient Stock!");
                    con.rollback();
                    return;
                }

                double total = price * quantity;

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, id);
                    ps.setInt(2, quantity);
                    ps.setDouble(3, price);
                    ps.setDouble(4, total);
                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("\nSale Recorded Successfully!");
                System.out.println("Quantity Sold: " + quantity);
                System.out.println("Price Per Item: " + price);
                System.out.println("Total Amount: " + total);

            } catch (SQLException e) {
                con.rollback();
                System.out.println("Sale Error: " + e.getMessage());

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
// View Low Stock
    static void viewLowStock() {

        String sql = "SELECT * FROM stationery_items "
                + "WHERE quantity <= reorder_level "
                + "ORDER BY quantity";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n========== LOW STOCK ITEMS ==========");

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayItem(rs);
                System.out.println("WARNING: Stock is Low!");
            }

            if (!found) {
                System.out.println("No Low Stock Items Found.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // View Available Stock
    static void viewAvailableStock() {

        String sql = "SELECT item_code, item_name, quantity "
                + "FROM stationery_items WHERE quantity > 0";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n========== AVAILABLE STOCK ==========");

            while (rs.next()) {

                System.out.println(
                        rs.getString("item_code") + " | "
                        + rs.getString("item_name") + " | Quantity: "
                        + rs.getInt("quantity")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
// View Sales History
    static void viewSalesHistory() {

        String sql = "SELECT s.sale_id, i.item_name, "
                + "s.quantity_sold, s.selling_price, "
                + "s.total_amount, s.sale_date "
                + "FROM stationery_sales s "
                + "JOIN stationery_items i ON s.item_id=i.item_id "
                + "ORDER BY s.sale_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n========== SALES HISTORY ==========");

            while (rs.next()) {

                System.out.println("-----------------------------------");
                System.out.println("Sale ID      : " + rs.getInt("sale_id"));
                System.out.println("Item Name    : " + rs.getString("item_name"));
                System.out.println("Quantity Sold: " + rs.getInt("quantity_sold"));
                System.out.println("Selling Price: " + rs.getDouble("selling_price"));
                System.out.println("Total Amount : " + rs.getDouble("total_amount"));
                System.out.println("Sale Date    : " + rs.getTimestamp("sale_date"));
            }

        } catch (SQLException e) {
            System.out.println("Sales History Error: " + e.getMessage());
        }
    }

    // Generate Stock Report
    static void generateStockReport() {

        String sql = "SELECT COUNT(*) AS total_items, "
                + "SUM(quantity) AS total_quantity, "
                + "SUM(quantity * purchase_price) AS purchase_value, "
                + "SUM(quantity * selling_price) AS selling_value "
                + "FROM stationery_items";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {

                System.out.println("\n========== STOCK REPORT ==========");

                System.out.println(
                        "Total Different Items: "
                        + rs.getInt("total_items")
                );

                System.out.println(
                        "Total Available Quantity: "
                        + rs.getInt("total_quantity")
                );

                System.out.println(
                        "Total Purchase Value: Rs. "
                        + rs.getDouble("purchase_value")
                );

                System.out.println(
                        "Potential Selling Value: Rs. "
                        + rs.getDouble("selling_value")
                );
            }

        } catch (SQLException e) {
            System.out.println("Report Error: " + e.getMessage());
        }
    }
}