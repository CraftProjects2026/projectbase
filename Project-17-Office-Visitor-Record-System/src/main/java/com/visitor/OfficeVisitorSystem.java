package com.visitor;

import java.sql.*;
import java.util.Scanner;

public class OfficeVisitorSystem {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       OFFICE VISITOR RECORD SYSTEM");
        System.out.println("========================================");

        while (true) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Register New Visitor");
            System.out.println("2. View All Visitors");
            System.out.println("3. Search Visitor");
            System.out.println("4. Check Out Visitor");
            System.out.println("5. View Currently Inside Visitors");
            System.out.println("6. View Visitor History");
            System.out.println("7. Exit");

            System.out.print("\nEnter your choice: ");

            int choice = readInt();

            switch (choice) {

                case 1:
                    registerVisitor();
                    break;

                case 2:
                    viewAllVisitors();
                    break;

                case 3:
                    searchVisitor();
                    break;

                case 4:
                    checkOutVisitor();
                    break;

                case 5:
                    viewInsideVisitors();
                    break;

                case 6:
                    viewVisitorHistory();
                    break;

                case 7:
                    System.out.println(
                            "\nThank you for using Office Visitor Record System!"
                    );
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }

    // Read integer safely
    private static int readInt() {

        while (true) {

            try {

                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.print("Enter a valid number: ");
            }
        }
    }

    // REGISTER NEW VISITOR
    public static void registerVisitor() {

        System.out.println("\n========== REGISTER VISITOR ==========");

        System.out.print("Enter Visitor Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine().trim();

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Enter Address: ");
        String address = sc.nextLine().trim();

        System.out.print("Enter Purpose of Visit: ");
        String purpose = sc.nextLine().trim();

        System.out.print("Enter Employee Name to Meet: ");
        String employee = sc.nextLine().trim();

        System.out.print("Enter Department: ");
        String department = sc.nextLine().trim();

        if (name.isEmpty() || phone.isEmpty()
                || purpose.isEmpty() || employee.isEmpty()) {

            System.out.println(
                    "Name, phone, purpose and employee are required."
            );
            return;
        }

        if (!phone.matches("[0-9]{10}")) {

            System.out.println("Enter a valid 10-digit phone number.");
            return;
        }

        String sql =
                "INSERT INTO visitors "
                + "(visitor_name, phone, email, address, purpose, "
                + "employee_to_meet, department, check_in, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), 'IN')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, address);
            ps.setString(5, purpose);
            ps.setString(6, employee);
            ps.setString(7, department);

            int result = ps.executeUpdate();

            if (result > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {

                        System.out.println(
                                "\nVisitor registered successfully!"
                        );

                        System.out.println(
                                "Generated Visitor ID: "
                                + rs.getInt(1)
                        );
                    }
                }

                System.out.println("Status: IN");
            }

        } catch (SQLException e) {

            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    // VIEW ALL VISITORS
    public static void viewAllVisitors() {

        System.out.println("\n========== ALL VISITOR RECORDS ==========");

        String sql = "SELECT * FROM visitors ORDER BY visitor_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            while (rs.next()) {

                found = true;
                displayVisitor(rs);
            }

            if (!found) {
                System.out.println("No visitor records found.");
            }

        } catch (SQLException e) {

            System.out.println("Unable to fetch records: " + e.getMessage());
        }
    }

    // SEARCH VISITOR
    public static void searchVisitor() {

        System.out.println("\n========== SEARCH VISITOR ==========");

        System.out.println("1. Search by Visitor ID");
        System.out.println("2. Search by Visitor Name");

        System.out.print("Enter choice: ");

        int choice = readInt();

        String sql;

        if (choice == 1) {

            System.out.print("Enter Visitor ID: ");

            int id = readInt();

            sql = "SELECT * FROM visitors WHERE visitor_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        displayVisitor(rs);
                    } else {
                        System.out.println("Visitor not found.");
                    }
                }

            } catch (SQLException e) {

                System.out.println("Search failed: " + e.getMessage());
            }

        } else if (choice == 2) {

            System.out.print("Enter Visitor Name: ");

            String name = sc.nextLine().trim();

            sql = "SELECT * FROM visitors "
                    + "WHERE visitor_name LIKE ? "
                    + "ORDER BY visitor_id DESC";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, "%" + name + "%");

                try (ResultSet rs = ps.executeQuery()) {

                    boolean found = false;

                    while (rs.next()) {

                        found = true;
                        displayVisitor(rs);
                    }

                    if (!found) {
                        System.out.println("Visitor not found.");
                    }
                }

            } catch (SQLException e) {

                System.out.println("Search failed: " + e.getMessage());
            }

        } else {

            System.out.println("Invalid choice.");
        }
    }

    // CHECK OUT VISITOR
    public static void checkOutVisitor() {

        System.out.println("\n========== VISITOR CHECK OUT ==========");

        System.out.print("Enter Visitor ID: ");

        int id = readInt();

        String sql =
                "UPDATE visitors "
                + "SET check_out = NOW(), status = 'OUT' "
                + "WHERE visitor_id = ? AND status = 'IN'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int result = ps.executeUpdate();

            if (result > 0) {

                System.out.println(
                        "Visitor checked out successfully!"
                );

            } else {

                System.out.println(
                        "Visitor not found or already checked out."
                );
            }

        } catch (SQLException e) {

            System.out.println("Checkout failed: " + e.getMessage());
        }
    }

    // VIEW CURRENTLY INSIDE VISITORS
    public static void viewInsideVisitors() {

        System.out.println("\n========== CURRENTLY INSIDE VISITORS ==========");

        String sql =
                "SELECT * FROM visitors "
                + "WHERE status = 'IN' "
                + "ORDER BY check_in DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            while (rs.next()) {

                found = true;
                displayVisitor(rs);
            }

            if (!found) {
                System.out.println("No visitors are currently inside.");
            }

        } catch (SQLException e) {

            System.out.println("Unable to fetch records: " + e.getMessage());
        }
    }

    // VIEW VISITOR HISTORY
    public static void viewVisitorHistory() {

        System.out.println("\n========== VISITOR HISTORY ==========");

        String sql =
                "SELECT * FROM visitors "
                + "WHERE status = 'OUT' "
                + "ORDER BY check_out DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            while (rs.next()) {

                found = true;
                displayVisitor(rs);
            }

            if (!found) {
                System.out.println("No visitor history available.");
            }

        } catch (SQLException e) {

            System.out.println("Unable to fetch history: " + e.getMessage());
        }
    }

    // DISPLAY VISITOR DETAILS
    private static void displayVisitor(ResultSet rs)
            throws SQLException {

        System.out.println("\n----------------------------------------");

        System.out.println("Visitor ID       : "
                + rs.getInt("visitor_id"));

        System.out.println("Visitor Name     : "
                + rs.getString("visitor_name"));

        System.out.println("Phone            : "
                + rs.getString("phone"));

        System.out.println("Email            : "
                + rs.getString("email"));

        System.out.println("Address          : "
                + rs.getString("address"));

        System.out.println("Purpose          : "
                + rs.getString("purpose"));

        System.out.println("Employee to Meet : "
                + rs.getString("employee_to_meet"));

        System.out.println("Department       : "
                + rs.getString("department"));

        System.out.println("Check In         : "
                + rs.getTimestamp("check_in"));

        System.out.println("Check Out        : "
                + rs.getTimestamp("check_out"));

        System.out.println("Status           : "
                + rs.getString("status"));

        System.out.println("----------------------------------------");
    }
}