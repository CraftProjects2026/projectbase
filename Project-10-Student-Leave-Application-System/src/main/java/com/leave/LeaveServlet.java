package com.leave;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet(urlPatterns = {"/leave", "/leave-history"})
public class LeaveServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"student".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath() + "/index.html"
            );

            return;
        }

        String sql = "INSERT INTO leave_applications " +
            "(student_id, leave_type, from_date, to_date, reason) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, (Integer) session.getAttribute("studentId"));

            ps.setString(2, request.getParameter("leaveType"));

            ps.setDate(3, Date.valueOf(
                request.getParameter("fromDate")
            ));

            ps.setDate(4, Date.valueOf(
                request.getParameter("toDate")
            ));

            ps.setString(5, request.getParameter("reason"));

            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/leave-history"
            );

        } catch (SQLException | IllegalArgumentException e) {

            throw new ServletException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"student".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath() + "/index.html"
            );

            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        String sql = "SELECT * FROM leave_applications " +
            "WHERE student_id=? ORDER BY applied_date DESC";

        try (PrintWriter out = response.getWriter();
             Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, (Integer) session.getAttribute("studentId"));

            out.println("<html><head>");
            out.println("<title>Leave History</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<h1>My Leave Applications</h1>");

            out.println("<table>");
            out.println("<tr><th>Type</th><th>From</th>");
            out.println("<th>To</th><th>Reason</th><th>Status</th></tr>");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    out.println("<tr>");

                    out.println("<td>" + rs.getString("leave_type") + "</td>");

                    out.println("<td>" + rs.getDate("from_date") + "</td>");

                    out.println("<td>" + rs.getDate("to_date") + "</td>");

                    out.println("<td>" + rs.getString("reason") + "</td>");

                    out.println("<td>" + rs.getString("status") + "</td>");

                    out.println("</tr>");
                }
            }

            out.println("</table>");

            out.println("<a href='apply-leave.html'>Apply Another Leave</a>");
            out.println("</body></html>");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}