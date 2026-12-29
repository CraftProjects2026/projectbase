
package com.complaint;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/complaint")
public class ComplaintServlet extends HttpServlet {

    // Register Complaint
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String category = request.getParameter("category");
        String subject = request.getParameter("subject");
        String description = request.getParameter("description");

        if (name == null || email == null || phone == null ||
            category == null || subject == null || description == null ||
            name.isBlank() || email.isBlank() || phone.isBlank() ||
            category.isBlank() || subject.isBlank() ||
            description.isBlank()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "All fields are required."
            );

            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$") ||
            !phone.matches("[0-9]{10}")) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Enter a valid email and 10-digit phone number."
            );

            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Check whether user already exists
                int userId = -1;

                String checkUser =
                        "SELECT user_id FROM users WHERE email=?";

                try (PreparedStatement ps =
                             con.prepareStatement(checkUser)) {

                    ps.setString(1, email);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            userId = rs.getInt("user_id");
                        }

                    }
                }

                // Insert new user
                if (userId == -1) {

                    String insertUser =
                            "INSERT INTO users(full_name,email,phone) " +
                            "VALUES(?,?,?)";

                    try (PreparedStatement ps =
                                 con.prepareStatement(
                                         insertUser,
                                         Statement.RETURN_GENERATED_KEYS)) {

                        ps.setString(1, name);
                        ps.setString(2, email);
                        ps.setString(3, phone);

                        ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {

                            if (rs.next()) {
                                userId = rs.getInt(1);
                            }

                        }
                    }

                } else {

                    // Update existing user's latest details
                    String updateUser =
                            "UPDATE users SET full_name=?, phone=? " +
                            "WHERE user_id=?";

                    try (PreparedStatement ps =
                                 con.prepareStatement(updateUser)) {

                        ps.setString(1, name);
                        ps.setString(2, phone);
                        ps.setInt(3, userId);

                        ps.executeUpdate();

                    }
                }

                // Insert Complaint
                String insertComplaint =
                        "INSERT INTO complaints " +
                        "(user_id,category,subject,description) " +
                        "VALUES(?,?,?,?)";

                int complaintId;

                try (PreparedStatement ps =
                             con.prepareStatement(
                                     insertComplaint,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, userId);
                    ps.setString(2, category);
                    ps.setString(3, subject);
                    ps.setString(4, description);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            complaintId = rs.getInt(1);
                        } else {
                            throw new Exception(
                                    "Complaint ID could not be generated."
                            );
                        }

                    }
                }

                con.commit();

                PrintWriter out = response.getWriter();

                out.println("<html><head>");
                out.println("<title>Complaint Registered</title>");
                out.println("<link rel='stylesheet' href='style.css'>");
                out.println("</head><body>");

                out.println("<div class='success-box'>");
                out.println("<h1>Complaint Registered Successfully!</h1>");

                out.println("<h2>Your Complaint ID: " +
                        complaintId + "</h2>");

                out.println("<p>Your complaint has been submitted.</p>");

                out.println("<p>Status: Pending</p>");

                out.println("<a href='index.html'>Back to Home</a>");

                out.println("</div></body></html>");

            } catch (Exception e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);

            }

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to register complaint. Please check server logs."
            );

        }
    }

    // Track Complaint and View History
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String email = request.getParameter("email");

        String complaintId = request.getParameter("complaintId");

        if (email == null || email.isBlank()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Email is required."
            );

            return;
        }

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT c.*, u.full_name, u.email " +
                        "FROM complaints c " +
                        "JOIN users u ON c.user_id = u.user_id " +
                        "WHERE u.email = ? " +
                        "AND (? IS NULL OR c.complaint_id = ?) " +
                        "ORDER BY c.complaint_date DESC"
                )
        ) {

            ps.setString(1, email);

            if (complaintId == null || complaintId.isBlank()) {

                ps.setNull(2, java.sql.Types.INTEGER);
                ps.setNull(3, java.sql.Types.INTEGER);

            } else {

                try {

                    int id = Integer.parseInt(complaintId);

                    ps.setInt(2, id);
                    ps.setInt(3, id);

                } catch (NumberFormatException e) {

                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid complaint ID."
                    );

                    return;

                }
            }

            try (ResultSet rs = ps.executeQuery()) {

                PrintWriter out = response.getWriter();

                out.println("<html><head>");
                out.println("<title>Complaint History</title>");
                out.println("<link rel='stylesheet' href='style.css'>");
                out.println("</head><body>");

                out.println("<div class='container'>");

                out.println("<h1>Complaint Details</h1>");

                out.println("<table>");

                out.println("<tr>");
                out.println("<th>ID</th>");
                out.println("<th>Subject</th>");
                out.println("<th>Category</th>");
                out.println("<th>Status</th>");
                out.println("<th>Admin Remarks</th>");
                out.println("<th>Date</th>");
                out.println("</tr>");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    out.println("<tr>");

                    out.println("<td>" +
                            rs.getInt("complaint_id") + "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("subject")) + "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("category")) + "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("status")) + "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("admin_remarks")) + "</td>");

                    out.println("<td>" +
                            rs.getTimestamp("complaint_date") + "</td>");

                    out.println("</tr>");

                }

                out.println("</table>");

                if (!found) {
                    out.println("<p>No complaints found.</p>");
                }

                out.println("<br><a href='index.html'>Back to Home</a>");

                out.println("</div></body></html>");

            }

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to retrieve complaint details."
            );

        }

    }

    // Escape HTML output
    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
