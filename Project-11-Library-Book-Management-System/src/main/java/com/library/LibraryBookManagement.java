package com.library;

import java.sql.*;
import java.util.Scanner;

public class LibraryBookManagement {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("=================================");
        System.out.println("  LIBRARY BOOK MANAGEMENT SYSTEM");
        System.out.println("=================================");

        try (Connection con = DBConnection.getConnection()) {

            System.out.println("Database Connected Successfully!");

            while (true) {

                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Add Book");
                System.out.println("2. View All Books");
                System.out.println("3. Search Book");
                System.out.println("4. Update Book");
                System.out.println("5. Delete Book");
                System.out.println("6. Issue Book");
                System.out.println("7. Return Book");
                System.out.println("8. View Issued Books");
                System.out.println("9. Exit");

                System.out.print("Enter your choice: ");

                int choice = readInt();

                switch (choice) {

                    case 1:
                        addBook(con);
                        break;

                    case 2:
                        viewBooks(con);
                        break;

                    case 3:
                        searchBook(con);
                        break;

                    case 4:
                        updateBook(con);
                        break;

                    case 5:
                        deleteBook(con);
                        break;

                    case 6:
                        issueBook(con);
                        break;

                    case 7:
                        returnBook(con);
                        break;

                    case 8:
                        viewIssuedBooks(con);
                        break;

                    case 9:
                        System.out.println("Thank you!");
                        return;

                    default:
                        System.out.println("Invalid choice!");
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

    // Add Book

    static void addBook(Connection con) throws SQLException {

        System.out.println("\n--- ADD NEW BOOK ---");

        System.out.print("Enter Book Title: ");
        String title = sc.nextLine();

        System.out.print("Enter Author Name: ");
        String author = sc.nextLine();

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        System.out.print("Enter Publisher: ");
        String publisher = sc.nextLine();

        System.out.print("Enter Total Copies: ");
        int copies = readInt();

        if (copies <= 0) {
            System.out.println("Copies must be greater than zero.");
            return;
        }

        String sql = "INSERT INTO books " +
            "(title, author, category, publisher, total_copies, available_copies) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setString(4, publisher);
            ps.setInt(5, copies);
            ps.setInt(6, copies);

            ps.executeUpdate();

            System.out.println("Book Added Successfully!");
        }
    }

    // View All

static void viewBooks(Connection con) throws SQLException {

        System.out.println("\n--- ALL BOOKS ---");

        String sql = "SELECT * FROM books ORDER BY book_id";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf(
                "%-8s %-25s %-20s %-15s %-10s %-10s%n",
                "ID", "TITLE", "AUTHOR", "CATEGORY",
                "TOTAL", "AVAILABLE"
            );

            System.out.println(
                "--------------------------------------------------------------------------"
            );

            while (rs.next()) {

                System.out.printf(
                    "%-8d %-25s %-20s %-15s %-10d %-10d%n",
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getInt("total_copies"),
                    rs.getInt("available_copies")
                );
            }
        }
    }

    // Search Book

    static void searchBook(Connection con) throws SQLException {

        System.out.println("\n--- SEARCH BOOK ---");

        System.out.print("Enter Book Title or Author: ");

        String keyword = "%" + sc.nextLine() + "%";

        String sql = "SELECT * FROM books " +
            "WHERE title LIKE ? OR author LIKE ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, keyword);
            ps.setString(2, keyword);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("\nBook ID: " +
                        rs.getInt("book_id"));

                    System.out.println("Title: " +
                        rs.getString("title"));

                    System.out.println("Author: " +
                        rs.getString("author"));

                    System.out.println("Category: " +
                        rs.getString("category"));

                    System.out.println("Available Copies: " +
                        rs.getInt("available_copies"));
                }

                if (!found) {
                    System.out.println("No Books Found!");
                }
            }
        }
    }
// Update Book

    static void updateBook(Connection con) throws SQLException {

        System.out.println("\n--- UPDATE BOOK ---");

        System.out.print("Enter Book ID: ");
        int id = readInt();

        System.out.print("Enter New Book Title: ");
        String title = sc.nextLine();

        System.out.print("Enter New Author: ");
        String author = sc.nextLine();

        System.out.print("Enter New Category: ");
        String category = sc.nextLine();

        System.out.print("Enter New Publisher: ");
        String publisher = sc.nextLine();

        System.out.print("Enter New Total Copies: ");
        int total = readInt();

        if (total < 0) {
            System.out.println("Total copies cannot be negative.");
            return;
        }

        String sql = "UPDATE books SET title=?, author=?, " +
            "category=?, publisher=?, total_copies=?, " +
            "available_copies=available_copies + ? " +
            "WHERE book_id=? AND available_copies + ? >= 0";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setString(4, publisher);

            ps.setInt(5, total);

            ps.setInt(6, total);

            ps.setInt(7, id);

            ps.setInt(8, total);

            int result = ps.executeUpdate();

            if (result > 0) {

                System.out.println("Book Updated Successfully!");

            } else {

                System.out.println(
                    "Book not found or total copies cannot be less than issued copies."
                );
            }
        }
    }
// Delete Book

    static void deleteBook(Connection con) throws SQLException {

        System.out.println("\n--- DELETE BOOK ---");

        System.out.print("Enter Book ID: ");
        int id = readInt();

        String sql = "DELETE FROM books " +
            "WHERE book_id=? AND available_copies=total_copies";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int result = ps.executeUpdate();

            if (result > 0) {

                System.out.println("Book Deleted Successfully!");

            } else {

                System.out.println(
                    "Book not found or some copies are currently issued."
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

        try {

            con.setAutoCommit(false);

            String checkSql =
                "SELECT available_copies FROM books " +
                "WHERE book_id=? FOR UPDATE";

            int available;

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                ps.setInt(1, bookId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        System.out.println("Book Not Found!");

                        con.rollback();
                        return;
                    }

                    available = rs.getInt("available_copies");
                }
            }

            if (available <= 0) {

                System.out.println("No Copies Available!");

                con.rollback();
                return;
            }

            String issueSql =
                "INSERT INTO issue_records " +
                "(book_id, student_name, register_number, issue_date, status) " +
                "VALUES (?, ?, ?, CURDATE(), 'ISSUED')";

            try (PreparedStatement ps =
                     con.prepareStatement(issueSql)) {

                ps.setInt(1, bookId);
                ps.setString(2, studentName);
                ps.setString(3, registerNumber);

                ps.executeUpdate();
            }

            String updateSql =
                "UPDATE books SET available_copies=available_copies-1 " +
                "WHERE book_id=?";

            try (PreparedStatement ps =
                     con.prepareStatement(updateSql)) {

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

            String sql =
                "SELECT book_id FROM issue_records " +
                "WHERE issue_id=? AND status='ISSUED' FOR UPDATE";

            int bookId;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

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
                "UPDATE issue_records SET status='RETURNED', " +
                "return_date=CURDATE() WHERE issue_id=?";

            try (PreparedStatement ps =
                     con.prepareStatement(returnSql)) {

                ps.setInt(1, issueId);
                ps.executeUpdate();
            }

            String bookSql =
                "UPDATE books SET available_copies=available_copies+1 " +
                "WHERE book_id=?";

            try (PreparedStatement ps =
                     con.prepareStatement(bookSql)) {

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
            "SELECT i.issue_id, b.title, i.student_name, " +
            "i.register_number, i.issue_date, i.return_date, i.status " +
            "FROM issue_records i " +
            "JOIN books b ON i.book_id=b.book_id " +
            "ORDER BY i.issue_id DESC";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf(
                "%-8s %-25s %-20s %-15s %-15s %-12s%n",
                "ISSUE ID", "BOOK", "STUDENT",
                "REGISTER NO", "ISSUE DATE", "STATUS"
            );

            while (rs.next()) {

                System.out.printf(
                    "%-8d %-25s %-20s %-15s %-15s %-12s%n",
                    rs.getInt("issue_id"),
                    rs.getString("title"),
                    rs.getString("student_name"),
                    rs.getString("register_number"),
                    rs.getDate("issue_date"),
                    rs.getString("status")
                );
            }
        }
    }
}