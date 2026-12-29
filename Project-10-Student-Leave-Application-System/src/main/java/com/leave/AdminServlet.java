package com.leave;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private boolean checkAdmin(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"admin".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath() + "/index.html"
            );

            return false;
        }

        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!checkAdmin(request, response)) {
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        String sql = "SELECT l.*, s.student_name, s.register_number " +
            "FROM leave_applications l " +
            "JOIN students s ON l.student_id=s.student_id " +
            "ORDER BY l.applied_date DESC";

        try (PrintWriter out = response.getWriter();
             Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            out.println("<html><head>");
            out.println("<title>Admin Dashboard</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<h1>Student Leave Applications</h1>");

            out.println("<table>");

            out.println("<tr><th>Student</th><th>Register Number</th>");
            out.println("<th>Leave Type</th><th>From</th><th>To</th>");
            out.println("<th>Reason</th><th>Status</th><th>Action</th></tr>");

            while (rs.next()) {

                int id = rs.getInt("leave_id");

                out.println("<tr>");

                out.println("<td>" + rs.getString("student_name") + "</td>");

                out.println("<td>" + rs.getString("register_number") + "</td>");

                out.println("<td>" + rs.getString("leave_type") + "</td>");

                out.println("<td>" + rs.getDate("from_date") + "</td>");

                out.println("<td>" + rs.getDate("to_date") + "</td>");

                out.println("<td>" + rs.getString("reason") + "</td>");

                out.println("<td>" + rs.getString("status") + "</td>");

                out.println("<td>");

                if ("PENDING".equals(rs.getString("status"))) {

                    out.println("<a href='admin?action=approve&id=" +
                        id + "'>Approve</a>");

                    out.println(" | ");

                    out.println("<a href='admin?action=reject&id=" +
                        id + "'>Reject</a>");
                }

                out.println("</td></tr>");
            }

            out.println("</table>");

            out.println("<a href='logout'>Logout</a>");

            out.println("</body></html>");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        if (!checkAdmin(request, response)) {
            return;
        }

        String action = request.getParameter("action");

        String status;

        if ("approve".equals(action)) {
            status = "APPROVED";
        } else if ("reject".equals(action)) {
            status = "REJECTED";
            
        } else {
            response.sendError(400, "Invalid action");
            return;
        }

        String sql = "UPDATE leave_applications SET status=? WHERE leave_id=? AND status='PENDING'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, Integer.parseInt(request.getParameter("id")));

            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/admin"
            );

        } catch (SQLException | NumberFormatException e) {

            throw new ServletException(e);
        }
    }
}