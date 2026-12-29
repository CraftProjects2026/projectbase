package com.bookissue;

import java.sql.*;
import java.util.Scanner;

public class BookIssueReturnSystem {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("   BOOK ISSUE AND RETURN SYSTEM");
        System.out.println("================================");

        try (Connection con = DBConnection.getConnection()) {

            System.out.println("Database Connected Successfully!");

            while (true) {

                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. View Available Books");
                System.out.println("2. Issue Book");
                System.out.println("3. Return Book");
                System.out.println("4. View Issued Books");
                System.out.println("5. View Returned Books");
                System.out.println("6. Search Student Records");
                System.out.println("7. View All Issue Records");
                System.out.println("8. Exit");

                System.out.print("Enter Your Choice: ");

                int choice = readInt();

                switch (choice) {

                    case 1:
                        viewBooks(con);
                        break;

                    case 2:
                        issueBook(con);
                        break;

                    case 3:
                        returnBook(con);
                        break;

                    case 4:
                        viewIssuedBooks(con);
                        break;

                    case 5:
                        viewReturnedBooks(con);
                        break;

                    case 6:
                        searchStudent(con);
                        break;

                    case 7:
                        viewAllRecords(con);
                        break;

                    case 8:
                        System.out.println("Thank You!");
                        return;

                    default:
                        System.out.println("Invalid Choice!");
                }
            }

        } catch (SQLException e) {

            System.out.println("Database Error: " + e.getMessage());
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

    // View Available Books

    static void viewBooks(Connection con) throws SQLException {

        System.out.println("\n--- AVAILABLE BOOKS ---");

        String sql = "SELECT * FROM books WHERE available_copies > 0";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf(
                "%-8s %-30s %-22s %-15s %-10s%n",
                "ID", "BOOK NAME", "AUTHOR", "CATEGORY", "AVAILABLE"
            );

            while (rs.next()) {

                System.out.printf(
                    "%-8d %-30s %-22s %-15s %-10d%n",
                    rs.getInt("book_id"),
                    rs.getString("book_name"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getInt("available_copies")
                );
            }
        }
    }

    // Issue Book

    static void issueBook(Connection con) throws SQLException {

        System.out.println("\n--- ISSUE BOOK ---");

        System.out.print("Enter Book ID: ");
        int bookId = readInt();

        System.out.print("Enter Student Name: ");
        String studentName = sc.nextLine();

        System.out.print("Enter Register Number: ");
        String registerNumber = sc.nextLine();

        System.out.print("Enter Due Date (YYYY-MM-DD): ");
        String dueDate = sc.nextLine();

        Date due;

        try {

            due = Date.valueOf(dueDate);

        } catch (IllegalArgumentException e) {

            System.out.println("Invalid date format!");
            return;
        }

        if (!due.toLocalDate().isAfter(
                new java.sql.Date(System.currentTimeMillis()).toLocalDate()
        )) {

            System.out.println("Due date must be in the future.");
            return;
        }

        try {

            con.setAutoCommit(false);

            String checkSql =
                "SELECT available_copies FROM books " +
                "WHERE book_id=? FOR UPDATE";

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                ps.setInt(1, bookId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        System.out.println("Book Not Found!");

                        con.rollback();
                        return;
                    }

                    if (rs.getInt("available_copies") <= 0) {

                        System.out.println("Book Not Available!");

                        con.rollback();
                        return;
                    }
                }
            }

            String issueSql =
                "INSERT INTO book_issues " +
                "(book_id, student_name, register_number, " +
                "issue_date, due_date, status) " +
                "VALUES (?, ?, ?, CURDATE(), ?, 'ISSUED')";

            try (PreparedStatement ps = con.prepareStatement(issueSql)) {

                ps.setInt(1, bookId);
                ps.setString(2, studentName);
                ps.setString(3, registerNumber);
                ps.setDate(4, due);

                ps.executeUpdate();
            }

            String updateSql =
                "UPDATE books SET available_copies = available_copies - 1 " +
                "WHERE book_id=?";

            try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            con.commit();

            System.out.println("Book Issued Successfully!");

        } catch (SQLException e) {

            con.rollback();
            throw e;

        } finally {

            con.setAutoCommit(true);
        }
    }
// Return Book

    static void returnBook(Connection con) throws SQLException {

        System.out.println("\n--- RETURN BOOK ---");

        System.out.print("Enter Issue ID: ");
        int issueId = readInt();

        try {

            con.setAutoCommit(false);

            int bookId;

            String checkSql =
                "SELECT book_id FROM book_issues " +
                "WHERE issue_id=? AND status='ISSUED' FOR UPDATE";

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                ps.setInt(1, issueId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        System.out.println("Active Issue Record Not Found!");

                        con.rollback();
                        return;
                    }

                    bookId = rs.getInt("book_id");
                }
            }

            String returnSql =
                "UPDATE book_issues SET status='RETURNED', " +
                "actual_return_date=CURDATE() WHERE issue_id=?";

            try (PreparedStatement ps = con.prepareStatement(returnSql)) {

                ps.setInt(1, issueId);
                ps.executeUpdate();
            }

            String updateBook =
                "UPDATE books SET available_copies = available_copies + 1 " +
                "WHERE book_id=?";

            try (PreparedStatement ps = con.prepareStatement(updateBook)) {

                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            con.commit();

            System.out.println("Book Returned Successfully!");

        } catch (SQLException e) {

            con.rollback();
            throw e;

        } finally {

            con.setAutoCommit(true);
        }
    }
// View Issued Books

    static void viewIssuedBooks(Connection con) throws SQLException {

        System.out.println("\n--- ISSUED BOOKS ---");

        String sql =
            "SELECT i.issue_id, b.book_name, i.student_name, " +
            "i.register_number, i.issue_date, i.due_date " +
            "FROM book_issues i " +
            "JOIN books b ON i.book_id=b.book_id " +
            "WHERE i.status='ISSUED' " +
            "ORDER BY i.issue_date DESC";

        displayRecords(con, sql);
    }

    // View Returned Books

    static void viewReturnedBooks(Connection con) throws SQLException {

        System.out.println("\n--- RETURNED BOOKS ---");

        String sql =
            "SELECT i.issue_id, b.book_name, i.student_name, " +
            "i.register_number, i.issue_date, i.due_date, " +
            "i.actual_return_date " +
            "FROM book_issues i " +
            "JOIN books b ON i.book_id=b.book_id " +
            "WHERE i.status='RETURNED' " +
            "ORDER BY i.actual_return_date DESC";

        displayRecords(con, sql);
    }

    // Search Student Records

    static void searchStudent(Connection con) throws SQLException {

        System.out.println("\n--- SEARCH STUDENT RECORDS ---");

        System.out.print("Enter Register Number: ");

        String registerNumber = sc.nextLine();

        String sql =
            "SELECT i.issue_id, b.book_name, i.student_name, " +
            "i.register_number, i.issue_date, i.due_date, " +
            "i.actual_return_date, i.status " +
            "FROM book_issues i " +
            "JOIN books b ON i.book_id=b.book_id " +
            "WHERE i.register_number=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, registerNumber);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("\nIssue ID: " +
                        rs.getInt("issue_id"));

                    System.out.println("Book: " +
                        rs.getString("book_name"));

                    System.out.println("Student: " +
                        rs.getString("student_name"));

                    System.out.println("Issue Date: " +
                        rs.getDate("issue_date"));

                    System.out.println("Due Date: " +
                        rs.getDate("due_date"));

                    System.out.println("Return Date: " +
                        rs.getDate("actual_return_date"));

                    System.out.println("Status: " +
                        rs.getString("status"));
                }

                if (!found) {

                    System.out.println("No Records Found!");
                }
            }
        }
    }

    // View All Records

    static void viewAllRecords(Connection con) throws SQLException {

        System.out.println("\n--- ALL ISSUE RECORDS ---");

        String sql =
            "SELECT i.issue_id, b.book_name, i.student_name, " +
            "i.register_number, i.issue_date, i.due_date, " +
            "i.actual_return_date, i.status " +
            "FROM book_issues i " +
            "JOIN books b ON i.book_id=b.book_id " +
            "ORDER BY i.issue_id DESC";

        displayRecords(con, sql);
    }

    // Common Record Display Method

    static void displayRecords(Connection con, String sql)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf(
                "%-8s %-25s %-20s %-15s %-12s %-12s %-12s %-12s%n",
                "ISSUE ID", "BOOK", "STUDENT",
                "REGISTER NO", "ISSUE DATE", "DUE DATE",
                "RETURN DATE", "STATUS"
            );

            while (rs.next()) {

                System.out.printf(
                    "%-8d %-25s %-20s %-15s %-12s %-12s %-12s %-12s%n",
                    rs.getInt("issue_id"),
                    rs.getString("book_name"),
                    rs.getString("student_name"),
                    rs.getString("register_number"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date"),
                    rs.getDate("actual_return_date"),
                    rs.getString("status")
                );
            }
        }
    }
}