package com.attendance;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;
import java.sql.*;

@WebServlet("/employees")
public class EmployeeServlet extends HttpServlet {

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
        out.println("<title>Employee Records</title>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head>");
        out.println("<body>");

        out.println("<div class='container'>");

        out.println("<h1>Employee Records</h1>");

        out.println("<a href='index.html'>Dashboard</a>");

        out.println("<table>");

        out.println("<tr>");
        out.println("<th>ID</th>");
        out.println("<th>Employee Code</th>");
        out.println("<th>Name</th>");
        out.println("<th>Email</th>");
        out.println("<th>Department</th>");
        out.println("<th>Designation</th>");
        out.println("</tr>");

        String sql = "SELECT * FROM employees ORDER BY employee_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                out.println("<tr>");

                out.println("<td>" + rs.getInt("employee_id") + "</td>");

                out.println("<td>" + escape(rs.getString("employee_code")) + "</td>");

                out.println("<td>" + escape(rs.getString("employee_name")) + "</td>");

                out.println("<td>" + escape(rs.getString("email")) + "</td>");

                out.println("<td>" + escape(rs.getString("department")) + "</td>");

                out.println("<td>" + escape(rs.getString("designation")) + "</td>");

                out.println("</tr>");
            }

        } catch (SQLException e) {

            out.println("<tr><td colspan='6'>Unable to load employees.</td></tr>");

            log("Employee loading failed", e);
        }

        out.println("</table>");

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