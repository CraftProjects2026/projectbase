package com.inventory;

import java.sql.*;
import java.util.Scanner;

public class InventoryManagement {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("       INVENTORY MANAGEMENT SYSTEM");
        System.out.println("==========================================");

        while (true) {

            System.out.println("\n============== MAIN MENU ==============");
            System.out.println("1. Add New Product");
            System.out.println("2. View All Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product");
            System.out.println("5. Delete Product");
            System.out.println("6. Add Stock");
            System.out.println("7. Record Product Sale");
            System.out.println("8. View Low Stock Products");
            System.out.println("9. View Inventory Value");
            System.out.println("10. View Sales History");
            System.out.println("11. Inventory Report");
            System.out.println("12. Exit");

            System.out.print("\nEnter your choice: ");

            int choice = readInt();

            switch (choice) {

                case 1:
                    addProduct();
                    break;

                case 2:
                    viewProducts();
                    break;

                case 3:
                    searchProduct();
                    break;

                case 4:
                    updateProduct();
                    break;

                case 5:
                    deleteProduct();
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
                    viewInventoryValue();
                    break;

                case 10:
                    viewSalesHistory();
                    break;

                case 11:
                    inventoryReport();
                    break;

                case 12:
                    System.out.println(
                            "\nThank you for using Inventory Management System!"
                    );

                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }

    // READ INTEGER
    private static int readInt() {

        while (true) {

            try {
                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.print("Enter a valid number: ");
            }
        }
    }

    // READ DECIMAL
    private static double readDouble() {

        while (true) {

            try {

                double value = Double.parseDouble(sc.nextLine().trim());

                if (Double.isFinite(value)) {
                    return value;
                }

            } catch (NumberFormatException e) {
                // Ask again
            }

            System.out.print("Enter a valid amount: ");
        }
    }

  // ADD PRODUCT
    public static void addProduct() {

        System.out.println("\n========== ADD NEW PRODUCT ==========");

        System.out.print("Enter Product Code: ");
        String code = sc.nextLine().trim();

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Category: ");
        String category = sc.nextLine().trim();

        System.out.print("Enter Supplier Name: ");
        String supplier = sc.nextLine().trim();

        System.out.print("Enter Purchase Price: ");
        double purchasePrice = readDouble();

        System.out.print("Enter Selling Price: ");
        double sellingPrice = readDouble();

        System.out.print("Enter Quantity: ");
        int quantity = readInt();

        System.out.print("Enter Reorder Level: ");
        int reorderLevel = readInt();

        if (code.isEmpty() || name.isEmpty()
                || purchasePrice < 0
                || sellingPrice < 0
                || quantity < 0
                || reorderLevel < 0) {

            System.out.println("Invalid product details.");
            return;
        }

        String sql =
                "INSERT INTO products "
                + "(product_code, product_name, category, supplier, "
                + "purchase_price, selling_price, quantity, reorder_level) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, category);
            ps.setString(4, supplier);
            ps.setDouble(5, purchasePrice);
            ps.setDouble(6, sellingPrice);
            ps.setInt(7, quantity);
            ps.setInt(8, reorderLevel);

            ps.executeUpdate();

            System.out.println("\nProduct added successfully!");

        } catch (SQLException e) {

            System.out.println("Unable to add product: " + e.getMessage());
        }
    }

    // VIEW ALL PRODUCTS
    public static void viewProducts() {

        System.out.println("\n========== ALL PRODUCTS ==========");

        String sql = "SELECT * FROM products ORDER BY product_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            printProducts(rs);

        } catch (SQLException e) {

            System.out.println("Unable to fetch products: " + e.getMessage());
        }
    }

    // DISPLAY PRODUCT DETAILS
    private static void printProducts(ResultSet rs)
            throws SQLException {

        boolean found = false;

        System.out.printf(
                "%-5s %-12s %-20s %-15s %-10s %-10s %-10s%n",
                "ID", "Code", "Product", "Category",
                "Purchase", "Selling", "Quantity"
        );

        System.out.println(
                "--------------------------------------------------------------------------------"
        );

        while (rs.next()) {

            found = true;

            System.out.printf(
                    "%-5d %-12s %-20s %-15s %-10.2f %-10.2f %-10d%n",
                    rs.getInt("product_id"),
                    rs.getString("product_code"),
                    rs.getString("product_name"),
                    rs.getString("category"),
                    rs.getDouble("purchase_price"),
                    rs.getDouble("selling_price"),
                    rs.getInt("quantity")
            );
        }

        if (!found) {
            System.out.println("No products found.");
        }
    }


// SEARCH PRODUCT
    public static void searchProduct() {

        System.out.println("\n========== SEARCH PRODUCT ==========");

        System.out.println("1. Search by Product ID");
        System.out.println("2. Search by Product Name");
        System.out.println("3. Search by Product Code");

        System.out.print("Enter choice: ");

        int choice = readInt();

        String sql;

        if (choice == 1) {

            System.out.print("Enter Product ID: ");
            int id = readInt();

            sql = "SELECT * FROM products WHERE product_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    printProducts(rs);
                }

            } catch (SQLException e) {

                System.out.println("Search failed: " + e.getMessage());
            }

        } else if (choice == 2 || choice == 3) {

            System.out.print(
                    choice == 2 ? "Enter Product Name: " : "Enter Product Code: "
            );

            String value = sc.nextLine().trim();

            sql = choice == 2
                    ? "SELECT * FROM products WHERE product_name LIKE ?"
                    : "SELECT * FROM products WHERE product_code = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                if (choice == 2) {
                    ps.setString(1, "%" + value + "%");
                } else {
                    ps.setString(1, value);
                }

                try (ResultSet rs = ps.executeQuery()) {
                    printProducts(rs);
                }

            } catch (SQLException e) {

                System.out.println("Search failed: " + e.getMessage());
            }

        } else {

            System.out.println("Invalid choice.");
        }
    }

    // UPDATE PRODUCT
    public static void updateProduct() {

        System.out.println("\n========== UPDATE PRODUCT ==========");

        System.out.print("Enter Product ID: ");

        int id = readInt();

        System.out.print("Enter New Product Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter New Category: ");
        String category = sc.nextLine().trim();

        System.out.print("Enter New Supplier: ");
        String supplier = sc.nextLine().trim();

        System.out.print("Enter New Purchase Price: ");
        double purchasePrice = readDouble();

        System.out.print("Enter New Selling Price: ");
        double sellingPrice = readDouble();

        System.out.print("Enter New Reorder Level: ");
        int reorderLevel = readInt();

        if (name.isEmpty() || purchasePrice < 0
                || sellingPrice < 0 || reorderLevel < 0) {

            System.out.println("Invalid product details.");
            return;
        }

        String sql =
                "UPDATE products SET product_name=?, category=?, "
                + "supplier=?, purchase_price=?, selling_price=?, "
                + "reorder_level=? WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, category);
            ps.setString(3, supplier);
            ps.setDouble(4, purchasePrice);
            ps.setDouble(5, sellingPrice);
            ps.setInt(6, reorderLevel);
            ps.setInt(7, id);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Product updated successfully!");
            } else {
                System.out.println("Product not found.");
            }

        } catch (SQLException e) {

            System.out.println("Update failed: " + e.getMessage());
        }
    }

    // DELETE PRODUCT
    public static void deleteProduct() {

        System.out.println("\n========== DELETE PRODUCT ==========");

        System.out.print("Enter Product ID: ");

        int id = readInt();

        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int result = ps.executeUpdate();

            if (result > 0) {

                System.out.println("Product deleted successfully!");

            } else {

                System.out.println("Product not found.");
            }

        } catch (SQLException e) {

            System.out.println(
                    "Unable to delete product. It may have sales records. "
                    + e.getMessage()
            );
        }
    }

    // ADD STOCK
    public static void addStock() {

        System.out.println("\n========== ADD STOCK ==========");

        System.out.print("Enter Product ID: ");

        int id = readInt();

        System.out.print("Enter Quantity to Add: ");

        int quantity = readInt();

        if (quantity <= 0) {

            System.out.println("Quantity must be greater than zero.");
            return;
        }

        String sql =
                "UPDATE products SET quantity = quantity + ? "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, id);

            int result = ps.executeUpdate();

            if (result > 0) {

                System.out.println("Stock added successfully!");

            } else {

                System.out.println("Product not found.");
            }

        } catch (SQLException e) {

            System.out.println("Stock update failed: " + e.getMessage());
        }
    }

    // RECORD PRODUCT SALE
    public static void recordSale() {

        System.out.println("\n========== RECORD PRODUCT SALE ==========");

        System.out.print("Enter Product ID: ");

        int id = readInt();

        System.out.print("Enter Quantity Sold: ");

        int quantity = readInt();

        if (quantity <= 0) {

            System.out.println("Quantity must be greater than zero.");
            return;
        }

        String selectSql =
                "SELECT selling_price, quantity FROM products "
                + "WHERE product_id = ? FOR UPDATE";

        String updateSql =
                "UPDATE products SET quantity = quantity - ? "
                + "WHERE product_id = ?";

        String insertSql =
                "INSERT INTO sales "
                + "(product_id, quantity_sold, selling_price, total_amount) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                double price;
                int availableQuantity;

                // Lock and read product
                try (PreparedStatement ps =
                             con.prepareStatement(selectSql)) {

                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            System.out.println("Product not found.");
                            con.rollback();
                            return;
                        }

                        price = rs.getDouble("selling_price");
                        availableQuantity = rs.getInt("quantity");
                    }
                }

                if (quantity > availableQuantity) {

                    System.out.println("Insufficient stock!");
                    System.out.println(
                            "Available quantity: " + availableQuantity
                    );

                    con.rollback();
                    return;
                }

                double total = price * quantity;

                // Update product stock
                try (PreparedStatement ps =
                             con.prepareStatement(updateSql)) {

                    ps.setInt(1, quantity);
                    ps.setInt(2, id);

                    ps.executeUpdate();
                }

                // Insert sales record
                try (PreparedStatement ps =
                             con.prepareStatement(insertSql)) {

                    ps.setInt(1, id);
                    ps.setInt(2, quantity);
                    ps.setDouble(3, price);
                    ps.setDouble(4, total);

                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("\nSale recorded successfully!");

                System.out.println("Quantity Sold: " + quantity);

                System.out.printf("Selling Price: ₹%.2f%n", price);

                System.out.printf("Total Amount: ₹%.2f%n", total);

            } catch (SQLException e) {

                con.rollback();

                throw e;

            } finally {

                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println("Sale failed: " + e.getMessage());
        }
    }

    // LOW STOCK PRODUCTS
    public static void viewLowStock() {

        System.out.println("\n========== LOW STOCK PRODUCTS ==========");

        String sql =
                "SELECT * FROM products "
                + "WHERE quantity <= reorder_level "
                + "ORDER BY quantity";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            printProducts(rs);

        } catch (SQLException e) {

            System.out.println("Unable to fetch products: " + e.getMessage());
        }
    }

    // INVENTORY VALUE
    public static void viewInventoryValue() {

        System.out.println("\n========== INVENTORY VALUE ==========");

        String sql =
                "SELECT "
                + "COUNT(*) AS total_products, "
                + "COALESCE(SUM(quantity), 0) AS total_quantity, "
                + "COALESCE(SUM(quantity * purchase_price), 0) "
                + "AS total_purchase_value, "
                + "COALESCE(SUM(quantity * selling_price), 0) "
                + "AS total_selling_value "
                + "FROM products";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {

                System.out.println(
                        "Total Products: "
                        + rs.getInt("total_products")
                );

                System.out.println(
                        "Total Stock Quantity: "
                        + rs.getInt("total_quantity")
                );

                System.out.printf(
                        "Purchase Value: ₹%.2f%n",
                        rs.getDouble("total_purchase_value")
                );

                System.out.printf(
                        "Selling Value: ₹%.2f%n",
                        rs.getDouble("total_selling_value")
                );
            }

        } catch (SQLException e) {

            System.out.println("Report failed: " + e.getMessage());
        }
    }
// SALES HISTORY
    public static void viewSalesHistory() {

        System.out.println("\n========== SALES HISTORY ==========");

        String sql =
                "SELECT s.sale_id, p.product_code, p.product_name, "
                + "s.quantity_sold, s.selling_price, "
                + "s.total_amount, s.sale_date "
                + "FROM sales s "
                + "JOIN products p ON s.product_id = p.product_id "
                + "ORDER BY s.sale_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            System.out.printf(
                    "%-8s %-12s %-20s %-10s %-12s %-12s %-20s%n",
                    "Sale ID", "Code", "Product",
                    "Quantity", "Price", "Total", "Date"
            );

            while (rs.next()) {

                found = true;

                System.out.printf(
                        "%-8d %-12s %-20s %-10d %-12.2f %-12.2f %-20s%n",
                        rs.getInt("sale_id"),
                        rs.getString("product_code"),
                        rs.getString("product_name"),
                        rs.getInt("quantity_sold"),
                        rs.getDouble("selling_price"),
                        rs.getDouble("total_amount"),
                        rs.getTimestamp("sale_date")
                );
            }

            if (!found) {
                System.out.println("No sales records found.");
            }

        } catch (SQLException e) {

            System.out.println("Unable to fetch sales: " + e.getMessage());
        }
    }

    // INVENTORY REPORT
    public static void inventoryReport() {

        System.out.println("\n========== INVENTORY REPORT ==========");

        String sql =
                "SELECT category, COUNT(*) AS product_count, "
                + "SUM(quantity) AS total_quantity, "
                + "SUM(quantity * purchase_price) AS stock_value "
                + "FROM products GROUP BY category";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf(
                    "%-20s %-15s %-15s %-15s%n",
                    "Category", "Products", "Quantity", "Stock Value"
            );

            while (rs.next()) {

                System.out.printf(
                        "%-20s %-15d %-15d ₹%-14.2f%n",
                        rs.getString("category"),
                        rs.getInt("product_count"),
                        rs.getInt("total_quantity"),
                        rs.getDouble("stock_value")
                );
            }

        } catch (SQLException e) {

            System.out.println("Report failed: " + e.getMessage());
        }
    }
}

