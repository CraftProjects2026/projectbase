package com.empleave;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;

@WebServlet("/leave")
public class LeaveServlet extends HttpServlet {

    // APPLY FOR LEAVE
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String employeeCode =
                request.getParameter("employeeCode");

        String leaveType =
                request.getParameter("leaveType");

        String fromDate =
                request.getParameter("fromDate");

        String toDate =
                request.getParameter("toDate");

        String reason =
                request.getParameter("reason");

        if (employeeCode == null || employeeCode.isBlank()
                || leaveType == null || leaveType.isBlank()
                || fromDate == null || fromDate.isBlank()
                || toDate == null || toDate.isBlank()
                || reason == null || reason.isBlank()) {

            redirect(request, response, "Please fill all fields.");
            return;
        }

        if (!leaveType.equals("Casual Leave")
                && !leaveType.equals("Sick Leave")
                && !leaveType.equals("Earned Leave")
                && !leaveType.equals("Emergency Leave")) {

            redirect(request, response, "Invalid leave type.");
            return;
        }

        LocalDate start;
        LocalDate end;

        try {

            start = LocalDate.parse(fromDate);
            end = LocalDate.parse(toDate);

            if (end.isBefore(start)) {
                redirect(request, response,
                        "End date cannot be before start date.");
                return;
            }

            if (start.isBefore(LocalDate.now())) {
                redirect(request, response,
                        "Past leave dates are not allowed.");
                return;
            }

        } catch (Exception e) {

            redirect(request, response, "Invalid leave dates.");
            return;
        }

        String employeeSql =
                "SELECT employee_id FROM employees WHERE employee_code=?";

        String insertSql =
                "INSERT INTO leave_applications "
                + "(employee_id, leave_type, from_date, to_date, reason) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            int employeeId;

            // Find employee
            try (PreparedStatement ps =
                         con.prepareStatement(employeeSql)) {

                ps.setString(1, employeeCode.trim());

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        redirect(request, response,
                                "Employee code not found.");

                        return;
                    }

                    employeeId = rs.getInt("employee_id");
                }
            }

            // Insert leave application
            try (PreparedStatement ps =
                         con.prepareStatement(insertSql)) {

                ps.setInt(1, employeeId);
                ps.setString(2, leaveType);
                ps.setDate(3, Date.valueOf(start));
                ps.setDate(4, Date.valueOf(end));
                ps.setString(5, reason.trim());

                ps.executeUpdate();
            }

            redirect(request, response,
                    "Leave application submitted successfully.");

        } catch (SQLException e) {

            e.printStackTrace();

            response.setContentType("text/html;charset=UTF-8");

            PrintWriter out = response.getWriter();

            out.println("<h2>Database Error</h2>");
            out.println("<p>" + escape(e.getMessage()) + "</p>");
            out.println("<p>SQL State: "
                    + escape(e.getSQLState()) + "</p>");
        }
    }

    // VIEW LEAVE HISTORY
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String employeeCode =
                request.getParameter("employeeCode");

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Leave History</title>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head>");

        out.println("<body>");
        out.println("<div class='container'>");

        out.println("<h1>Employee Leave History</h1>");

        out.println("<a href='index.html'>Dashboard</a>");

        out.println("<form method='get' action='leave'>");

        out.println("<label>Employee Code</label>");

        out.println("<input type='text' name='employeeCode' "
                + "placeholder='Enter EMP101' required>");

        out.println("<button type='submit'>Search</button>");

        out.println("</form>");

        if (employeeCode != null && !employeeCode.isBlank()) {

            String sql =
                    "SELECT l.leave_id, e.employee_code, "
                    + "e.employee_name, l.leave_type, "
                    + "l.from_date, l.to_date, l.reason, "
                    + "l.status, l.admin_remark "
                    + "FROM leave_applications l "
                    + "JOIN employees e "
                    + "ON l.employee_id=e.employee_id "
                    + "WHERE e.employee_code=? "
                    + "ORDER BY l.applied_date DESC";
                    try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, employeeCode.trim());

                try (ResultSet rs = ps.executeQuery()) {

                    out.println("<table>");

                    out.println("<tr>");
                    out.println("<th>ID</th>");
                    out.println("<th>Employee</th>");
                    out.println("<th>Leave Type</th>");
                    out.println("<th>From</th>");
                    out.println("<th>To</th>");
                    out.println("<th>Reason</th>");
                    out.println("<th>Status</th>");
                    out.println("<th>Admin Remark</th>");
                    out.println("</tr>");

                    boolean found = false;

                    while (rs.next()) {

                        found = true;

                        out.println("<tr>");

                        out.println("<td>" + rs.getInt("leave_id") + "</td>");
                        out.println("<td>" + escape(rs.getString("employee_name")) + "</td>");
                        out.println("<td>" + escape(rs.getString("leave_type")) + "</td>");
                        out.println("<td>" + rs.getDate("from_date") + "</td>");
                        out.println("<td>" + rs.getDate("to_date") + "</td>");
                        out.println("<td>" + escape(rs.getString("reason")) + "</td>");
                        out.println("<td>" + escape(rs.getString("status")) + "</td>");
                        out.println("<td>" + escape(rs.getString("admin_remark")) + "</td>");

                        out.println("</tr>");
                    }

                    if (!found) {
                        out.println("<tr><td colspan='8'>"
                                + "No leave applications found."
                                + "</td></tr>");
                    }

                    out.println("</table>");
                }

            } catch (SQLException e) {

                e.printStackTrace();

                out.println("<p class='error'>"
                        + "Database error: "
                        + escape(e.getMessage())
                        + "</p>");
            }
        }

out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    private void redirect(
            HttpServletRequest request,
            HttpServletResponse response,
            String message
    ) throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/index.html?message="
                + java.net.URLEncoder.encode(
                        message,
                        java.nio.charset.StandardCharsets.UTF_8
                )
        );
    }

    private String escape(String value) {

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

