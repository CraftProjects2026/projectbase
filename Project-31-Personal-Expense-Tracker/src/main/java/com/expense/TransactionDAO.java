package com.expense;

import java.sql.*;
import java.util.Scanner;

public class TransactionDAO {

    Scanner sc = new Scanner(System.in);

    // Add Income or Expense
    public void addTransaction(String type) {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter title: ");
            String title = sc.nextLine();

            System.out.print("Enter amount: ");
            double amount = Double.parseDouble(sc.nextLine());

            if (amount <= 0) {
                System.out.println("Amount must be greater than zero.");
                return;
            }

            System.out.print("Enter category: ");
            String category = sc.nextLine();

            System.out.print("Enter description: ");
            String description = sc.nextLine();

            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = sc.nextLine();

            String sql = "INSERT INTO transactions "
                    + "(title, amount, type, category, description, transaction_date) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, title);
            ps.setDouble(2, amount);
            ps.setString(3, type);
            ps.setString(4, category);
            ps.setString(5, description);
            ps.setDate(6, Date.valueOf(date));

            ps.executeUpdate();

            System.out.println("Transaction added successfully!");

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid amount or date format.");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // View All Transactions
    public void viewTransactions() {

        String sql = "SELECT * FROM transactions ORDER BY transaction_date DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n========== ALL TRANSACTIONS ==========");

            System.out.printf("%-5s %-20s %-12s %-10s %-15s %-12s%n",
                    "ID", "Title", "Amount", "Type", "Category", "Date");

            while (rs.next()) {

                System.out.printf("%-5d %-20s %-12.2f %-10s %-15s %-12s%n",
                        rs.getInt("transaction_id"),
                        rs.getString("title"),
                        rs.getDouble("amount"),
                        rs.getString("type"),
                        rs.getString("category"),
                        rs.getDate("transaction_date"));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Update Transaction
    public void updateTransaction() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter transaction ID: ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("Enter new title: ");
            String title = sc.nextLine();

            System.out.print("Enter new amount: ");
            double amount = Double.parseDouble(sc.nextLine());

            if (amount <= 0) {
                System.out.println("Amount must be greater than zero.");
                return;
            }

            System.out.print("Enter new category: ");
            String category = sc.nextLine();

            System.out.print("Enter new description: ");
            String description = sc.nextLine();

            System.out.print("Enter new date (YYYY-MM-DD): ");
            Date date = Date.valueOf(sc.nextLine());

            String sql = "UPDATE transactions SET title=?, amount=?, "
                    + "category=?, description=?, transaction_date=? "
                    + "WHERE transaction_id=?";

PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, title);
            ps.setDouble(2, amount);
            ps.setString(3, category);
            ps.setString(4, description);
            ps.setDate(5, date);
            ps.setInt(6, id);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Transaction updated successfully!");
            else
                System.out.println("Transaction ID not found.");

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid amount or date format.");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Delete Transaction
    public void deleteTransaction() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter transaction ID: ");
            int id = Integer.parseInt(sc.nextLine());

            String sql = "DELETE FROM transactions WHERE transaction_id=?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();
if (rows > 0)
                System.out.println("Transaction deleted successfully!");
            else
                System.out.println("Transaction not found.");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Search by Category
    public void searchByCategory() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter category: ");
            String category = sc.nextLine();

            String sql = "SELECT * FROM transactions WHERE category LIKE ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + category + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {


System.out.println(
                        rs.getInt("transaction_id") + " | " +
                        rs.getString("title") + " | Rs." +
                        rs.getDouble("amount") + " | " +
                        rs.getString("type") + " | " +
                        rs.getString("category") + " | " +
                        rs.getDate("transaction_date"));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Monthly Expense Report
    public void monthlyReport() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter year (YYYY): ");
            int year = Integer.parseInt(sc.nextLine());

            System.out.print("Enter month (1-12): ");
            int month = Integer.parseInt(sc.nextLine());

            if (month < 1 || month > 12) {
                System.out.println("Invalid month.");
                return;
            }

            String sql = "SELECT SUM(amount) AS total FROM transactions "
                    + "WHERE type='Expense' "
                    + "AND YEAR(transaction_date)=? "
                    + "AND MONTH(transaction_date)=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, year);
            ps.setInt(2, month);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Monthly Expense: Rs. "
                        + rs.getDouble("total"));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numbers.");
        }
    }
// Category-wise Expense Report
    public void categoryReport() {

        String sql = "SELECT category, SUM(amount) AS total "
                + "FROM transactions WHERE type='Expense' "
                + "GROUP BY category";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== CATEGORY-WISE EXPENSE =====");

            while (rs.next()) {

                System.out.println(
                        rs.getString("category") +
                        " : Rs. " + rs.getDouble("total"));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Financial Summary
    public void financialSummary() {

        String sql = "SELECT "
                + "SUM(CASE WHEN type='Income' THEN amount ELSE 0 END) AS income, "
                + "SUM(CASE WHEN type='Expense' THEN amount ELSE 0 END) AS expense "
                + "FROM transactions";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {

                double income = rs.getDouble("income");
                double expense = rs.getDouble("expense");

                System.out.println("\n========== FINANCIAL SUMMARY ==========");
                System.out.println("Total Income      : Rs. " + income);
                System.out.println("Total Expenses    : Rs. " + expense);
                System.out.println("Remaining Balance : Rs. " + (income - expense));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}