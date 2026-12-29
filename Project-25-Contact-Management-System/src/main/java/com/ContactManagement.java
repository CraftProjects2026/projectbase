package com.contact;

import java.sql.*;
import java.util.Scanner;

public class ContactManagement {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== CONTACT MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Contact");
            System.out.println("2. View All Contacts");
            System.out.println("3. Search Contact by ID");
            System.out.println("4. Search Contact by Name");
            System.out.println("5. Search Contact by Phone");
            System.out.println("6. Update Contact");
            System.out.println("7. Delete Contact");
            System.out.println("8. Exit");

            System.out.print("Enter your choice: ");
            choice = readInt();

            switch (choice) {
                case 1:
                    addContact();
                    break;

                case 2:
                    viewContacts();
                    break;

                case 3:
                    searchById();
                    break;

                case 4:
                    searchByName();
                    break;

                case 5:
                    searchByPhone();
                    break;

                case 6:
                    updateContact();
                    break;

                case 7:
                    deleteContact();
                    break;

                case 8:
                    System.out.println("Thank you for using Contact Management System!");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 8);

        sc.close();
    }

    static int readInt() {
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }

        int value = sc.nextInt();
        sc.nextLine();
        return value;
    }

    // 1. Add Contact
    static void addContact() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter Contact Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Phone Number: ");
            String phone = sc.nextLine();

            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            System.out.print("Enter Address: ");
            String address = sc.nextLine();

            String sql = "INSERT INTO contacts " +
                    "(contact_name, phone, email, address) VALUES (?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, address);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Contact added successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error adding contact: " + e.getMessage());
        }
    }

    // 2. View All Contacts
    static void viewContacts() {

        String sql = "SELECT * FROM contacts ORDER BY contact_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== CONTACT LIST =====");

            while (rs.next()) {
                displayContact(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error viewing contacts: " + e.getMessage());
        }
    }

    // 3. Search by ID
    static void searchById() {

        System.out.print("Enter Contact ID: ");
        int id = readInt();

        String sql = "SELECT * FROM contacts WHERE contact_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    displayContact(rs);
                } else {
                    System.out.println("Contact not found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching contact: " + e.getMessage());
        }
    }

    // 4. Search by Name
    static void searchByName() {

        System.out.print("Enter Contact Name: ");
        String name = sc.nextLine();

        String sql = "SELECT * FROM contacts WHERE contact_name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    displayContact(rs);
                    found = true;
                }

                if (!found) {
                    System.out.println("No matching contacts found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching contact: " + e.getMessage());
        }
    }
// 5. Search by Phone
    static void searchByPhone() {

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();

        String sql = "SELECT * FROM contacts WHERE phone = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    displayContact(rs);
                } else {
                    System.out.println("Contact not found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching contact: " + e.getMessage());
        }
    }

    // 6. Update Contact
    static void updateContact() {

        System.out.print("Enter Contact ID to update: ");
        int id = readInt();

        String checkSql = "SELECT * FROM contacts WHERE contact_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement check = con.prepareStatement(checkSql)) {

            check.setInt(1, id);

            try (ResultSet rs = check.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("Contact not found.");
                    return;
                }
            }

            System.out.print("Enter New Name: ");
            String name = sc.nextLine();

            System.out.print("Enter New Phone: ");
            String phone = sc.nextLine();

            System.out.print("Enter New Email: ");
            String email = sc.nextLine();

            System.out.print("Enter New Address: ");
            String address = sc.nextLine();

            String sql = "UPDATE contacts SET contact_name=?, phone=?, " +
                    "email=?, address=? WHERE contact_id=?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, phone);
                ps.setString(3, email);
                ps.setString(4, address);
                ps.setInt(5, id);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Contact updated successfully!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error updating contact: " + e.getMessage());
        }
    }

    // 7. Delete Contact
    static void deleteContact() {

        System.out.print("Enter Contact ID to delete: ");
        int id = readInt();

        String sql = "DELETE FROM contacts WHERE contact_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Contact deleted successfully!");
            } else {
                System.out.println("Contact not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error deleting contact: " + e.getMessage());
        }
    }

    // Display Contact
    static void displayContact(ResultSet rs) throws SQLException {

        System.out.println("\n------------------------------");
        System.out.println("Contact ID : " + rs.getInt("contact_id"));
        System.out.println("Name       : " + rs.getString("contact_name"));
        System.out.println("Phone      : " + rs.getString("phone"));
        System.out.println("Email      : " + rs.getString("email"));
        System.out.println("Address    : " + rs.getString("address"));
        System.out.println("------------------------------");
    }
}