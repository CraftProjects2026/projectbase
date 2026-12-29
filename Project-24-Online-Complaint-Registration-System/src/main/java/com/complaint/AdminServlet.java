
package com.complaint;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    // Admin Login
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("login".equals(action)) {

            String username = request.getParameter("username");
            String password = request.getParameter("password");

            try (Connection con = DBConnection.getConnection()) {

                String sql =
                        "SELECT * FROM admin WHERE username=? AND password=?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);
                    ps.setString(2, password);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            HttpSession session = request.getSession();

                            session.setAttribute("admin", username);

                            response.sendRedirect(
                                    "admin?action=dashboard"
                            );

                        } else {

                            response.sendRedirect(
                                    "admin.html?error=invalid"
                            );

                        }

                    }
                }

            } catch (Exception e) {

                e.printStackTrace();

                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Admin login failed."
                );

            }

        } else if ("update".equals(action)) {

            HttpSession session = request.getSession(false);

            if (session == null ||
                session.getAttribute("admin") == null) {

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Please login as administrator."
                );

                return;
            }

            String id = request.getParameter("complaintId");
            String status = request.getParameter("status");
            String remarks = request.getParameter("remarks");

            if (id == null || status == null ||
                remarks == null || remarks.length() > 2000) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid complaint details."
                );

                return;
            }

            if (!status.equals("Pending") &&
                !status.equals("In Progress") &&
                !status.equals("Resolved") &&
                !status.equals("Rejected")) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid complaint status."
                );

                return;
            }

            try {

                int complaintId = Integer.parseInt(id);

                String sql =
                        "UPDATE complaints SET status=?, admin_remarks=? " +
                        "WHERE complaint_id=?";

                try (
                        Connection con = DBConnection.getConnection();
                        PreparedStatement ps = con.prepareStatement(sql)
                ) {

                    ps.setString(1, status);
                    ps.setString(2, remarks);
                    ps.setInt(3, complaintId);

                    int rows = ps.executeUpdate();

                    if (rows == 0) {

                        response.sendError(
                                HttpServletResponse.SC_NOT_FOUND,
                                "Complaint not found."
                        );

                        return;
                    }

                }

                response.sendRedirect("admin?action=dashboard");

            } catch (NumberFormatException e) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid complaint ID."
                );

            } catch (Exception e) {

                e.printStackTrace();

                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to update complaint."
                );

            }

        }

    }


    // Admin Dashboard
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("admin") == null) {

            response.sendRedirect("admin.html");

            return;
        }

        String action = request.getParameter("action");

        if ("logout".equals(action)) {

            session.invalidate();

            response.sendRedirect("admin.html");

            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT c.*, u.full_name, u.email, u.phone " +
                        "FROM complaints c " +
                        "JOIN users u ON c.user_id = u.user_id " +
                        "ORDER BY c.complaint_date DESC"
                );
                ResultSet rs = ps.executeQuery()
        ) {

            PrintWriter out = response.getWriter();

            out.println("<html><head>");
            out.println("<title>Admin Dashboard</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<div class='container'>");

            out.println("<h1>Admin Dashboard</h1>");

            out.println("<p>Welcome, " +
                    escapeHtml((String) session.getAttribute("admin")) +
                    "</p>");

            out.println("<a href='admin?action=logout'>Logout</a>");

            out.println("<h2>All Registered Complaints</h2>");

            out.println("<table>");

            out.println("<tr>");
            out.println("<th>ID</th>");
            out.println("<th>User</th>");
            out.println("<th>Email</th>");
            out.println("<th>Phone</th>");
            out.println("<th>Subject</th>");
            out.println("<th>Category</th>");
            out.println("<th>Description</th>");
            out.println("<th>Status</th>");
            out.println("<th>Update</th>");
            out.println("</tr>");

            while (rs.next()) {

                int id = rs.getInt("complaint_id");

                out.println("<tr>");

                out.println("<td>" + id + "</td>");

                out.println("<td>" +
                        escapeHtml(rs.getString("full_name")) + "</td>");

                out.println("<td>" +
                        escapeHtml(rs.getString("email")) + "</td>");

                out.println("<td>" +
                        escapeHtml(rs.getString("phone")) + "</td>");

                out.println("<td>" +
                        escapeHtml(rs.getString("subject")) + "</td>");

                out.println("<td>" +
                        escapeHtml(rs.getString("category")) + "</td>");

                out.println("<td>" +
                        escapeHtml(rs.getString("description")) + "</td>");

                out.println("<td>" +
                        escapeHtml(rs.getString("status")) + "</td>");

                out.println("<td>");

                out.println("<form method='post' action='admin'>");

                out.println("<input type='hidden' name='action' value='update'>");

                out.println("<input type='hidden' name='complaintId' value='" +
                        id + "'>");

                out.println("<select name='status'>");
                out.println("<option value='Pending'>Pending</option>");
                out.println("<option value='In Progress'>In Progress</option>");
                out.println("<option value='Resolved'>Resolved</option>");
                out.println("<option value='Rejected'>Rejected</option>");
                out.println("</select>");

                out.println("<textarea name='remarks' placeholder='Admin Remarks'></textarea>");

                out.println("<button type='submit'>Update</button>");

                out.println("</form>");

                out.println("</td>");

                out.println("</tr>");

            }

            out.println("</table>");

            out.println("</div></body></html>");

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load admin dashboard."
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
