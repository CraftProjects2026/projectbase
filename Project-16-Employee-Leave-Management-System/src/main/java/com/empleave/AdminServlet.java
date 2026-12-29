package com.empleave;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    // APPROVE OR REJECT LEAVE
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String leaveId = request.getParameter("leaveId");
        String status = request.getParameter("status");
        String remark = request.getParameter("remark");

        if (leaveId == null || status == null
                || (!status.equals("Approved")
                && !status.equals("Rejected"))) {

            response.sendRedirect("admin?error=Invalid+request");
            return;
        }

        String sql =
                "UPDATE leave_applications "
                + "SET status=?, admin_remark=? "
                + "WHERE leave_id=? AND status='Pending'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, remark == null ? "" : remark.trim());
            ps.setInt(3, Integer.parseInt(leaveId));

            int result = ps.executeUpdate();

            if (result > 0) {

                response.sendRedirect(
                        "admin?message=Application+updated+successfully"
                );

            } else {

                response.sendRedirect(
                        "admin?error=Application+not+found+or+already+processed"
                );
            }

        } catch (SQLException | NumberFormatException e) {

            e.printStackTrace();

            response.sendRedirect("admin?error=Database+error");
        }
    }

    // DISPLAY ALL APPLICATIONS
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Admin Dashboard</title>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head>");

        out.println("<body>");
        out.println("<div class='container'>");

        out.println("<h1>Admin Dashboard</h1>");

        out.println("<a href='index.html'>Employee Dashboard</a>");

        String message = request.getParameter("message");
        String error = request.getParameter("error");

        if (message != null) {
            out.println("<p class='success'>"
                    + escape(message) + "</p>");
        }

        if (error != null) {
            out.println("<p class='error'>"
                    + escape(error) + "</p>");
        }

        String sql =
                "SELECT l.leave_id, e.employee_code, "
                + "e.employee_name, e.department, "
                + "l.leave_type, l.from_date, l.to_date, "
                + "l.reason, l.status, l.admin_remark "
                + "FROM leave_applications l "
                + "JOIN employees e "
                + "ON l.employee_id=e.employee_id "
                + "ORDER BY l.applied_date DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            out.println("<table>");

            out.println("<tr>");
            out.println("<th>ID</th>");
            out.println("<th>Employee</th>");
            out.println("<th>Department</th>");
            out.println("<th>Leave Type</th>");
            out.println("<th>From</th>");
            out.println("<th>To</th>");

out.println("<th>To</th>");
            out.println("<th>Reason</th>");
            out.println("<th>Status</th>");
            out.println("<th>Admin Action</th>");
            out.println("</tr>");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int id = rs.getInt("leave_id");

                String status = rs.getString("status");

                out.println("<tr>");

                out.println("<td>" + id + "</td>");
                out.println("<td>" + escape(rs.getString("employee_name"))
                        + "<br>" + escape(rs.getString("employee_code"))
                        + "</td>");

                out.println("<td>" + escape(rs.getString("department")) + "</td>");
                out.println("<td>" + escape(rs.getString("leave_type")) + "</td>");
                out.println("<td>" + rs.getDate("from_date") + "</td>");
                out.println("<td>" + rs.getDate("to_date") + "</td>");
                out.println("<td>" + escape(rs.getString("reason")) + "</td>");
                out.println("<td>" + escape(status) + "</td>");

                out.println("<td>");

                if ("Pending".equals(status)) {

                    out.println("<form method='post' action='admin'>");

                    out.println("<input type='hidden' name='leaveId' value='"
                            + id + "'>");

                    out.println("<input type='text' name='remark' "
                            + "placeholder='Admin remark'>");

                    out.println("<button type='submit' name='status' "
                            + "value='Approved'>Approve</button>");

                    out.println("<button type='submit' name='status' "
                            + "value='Rejected'>Reject</button>");

                    out.println("</form>");

                } else {

                    out.println(escape(rs.getString("admin_remark")));
                }

                out.println("</td>");

                out.println("</tr>");
            }

            if (!found) {
                out.println("<tr><td colspan='9'>"
                        + "No leave applications available."
                        + "</td></tr>");
            }
out.println("</table>");

        } catch (SQLException e) {

            e.printStackTrace();

            out.println("<p class='error'>Database error: "
                    + escape(e.getMessage()) + "</p>");
        }

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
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