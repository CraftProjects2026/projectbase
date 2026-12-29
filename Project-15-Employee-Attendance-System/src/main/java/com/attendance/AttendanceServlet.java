
package com.attendance;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

@WebServlet("/attendance")
public class AttendanceServlet extends HttpServlet {

    // MARK ATTENDANCE
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String employeeCode =
                request.getParameter("employeeCode");

        String attendanceDate =
                request.getParameter("attendanceDate");

        String status =
                request.getParameter("status");

        String remarks =
                request.getParameter("remarks");

        // Validate required fields
        if (employeeCode == null || employeeCode.trim().isEmpty()
                || attendanceDate == null || attendanceDate.trim().isEmpty()
                || status == null || status.trim().isEmpty()) {

            redirectWithMessage(
                    response,
                    "Please fill all required fields."
            );
            return;
        }

        employeeCode = employeeCode.trim();
        status = status.trim();

        // Validate attendance status
        if (!status.equals("Present")
                && !status.equals("Absent")
                && !status.equals("Leave")) {

            redirectWithMessage(
                    response,
                    "Invalid attendance status."
            );
            return;
        }

        // Validate attendance date
        LocalDate date;

        try {
            date = LocalDate.parse(attendanceDate);

        } catch (Exception e) {

            redirectWithMessage(
                    response,
                    "Invalid attendance date."
            );
            return;
        }

        if (date.isAfter(LocalDate.now())) {

            redirectWithMessage(
                    response,
                    "Future attendance date is not allowed."
            );
            return;
        }

        String employeeSql =
                "SELECT employee_id FROM employees "
                + "WHERE employee_code = ?";

        String attendanceSql =
                "INSERT INTO attendance "
                + "(employee_id, attendance_date, status, remarks) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            // Find employee
            int employeeId;

            try (PreparedStatement ps =
                         con.prepareStatement(employeeSql)) {

                ps.setString(1, employeeCode);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        redirectWithMessage(
                                response,
                                "Employee code not found."
                        );

                        return;
                    }

                    employeeId = rs.getInt("employee_id");
                }
            }

            // Insert attendance
            try (PreparedStatement ps =
                         con.prepareStatement(attendanceSql)) {

                ps.setInt(1, employeeId);
                ps.setDate(2, Date.valueOf(date));
                ps.setString(3, status);

                ps.setString(
                        4,
                        remarks == null ? "" : remarks.trim()
                );

                int result = ps.executeUpdate();

                if (result > 0) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/attendance?message="
                            + encode("Attendance marked successfully!")
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            System.out.println("DATABASE ERROR: " + e.getMessage());
            System.out.println("SQL STATE: " + e.getSQLState());
            System.out.println("ERROR CODE: " + e.getErrorCode());

            if ("23000".equals(e.getSQLState())) {

                redirectWithMessage(
                        response,
                        "Attendance already exists for this employee and date."
                );

            } else {

                showDatabaseError(response, e);
            }
        }
    }

    // DISPLAY ATTENDANCE RECORDS
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String employeeCode =
                request.getParameter("employeeCode");

        String message =
                request.getParameter("message");

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");

        out.println("<title>Attendance Records</title>");

        out.println(
                "<link rel='stylesheet' href='style.css'>"
        );

        out.println("</head>");
        out.println("<body>");

        out.println("<div class='container'>");

        out.println("<h1>Employee Attendance Records</h1>");

        out.println("<a href='index.html'>Dashboard</a> | ");
        out.println("<a href='employees'>View Employees</a>");

        // Display success message
        if (message != null && !message.trim().isEmpty()) {

            out.println(
                    "<p class='success'>"
                    + escape(message)
                    + "</p>"
            );
        }

        // Search form
        out.println("<form method='get' action='attendance'>");

        out.println("<label>Search Employee Code:</label>");

        out.println(
                "<input type='text' name='employeeCode' "
                + "placeholder='Enter EMP101' "
                + "value='"
                + escape(employeeCode)
                + "'>"
        );

        out.println("<button type='submit'>Search</button>");

        out.println("</form>");

        // Attendance table
        out.println("<table>");

        out.println("<tr>");
        out.println("<th>Attendance ID</th>");
        out.println("<th>Employee Code</th>");
        out.println("<th>Employee Name</th>");
        out.println("<th>Department</th>");
        out.println("<th>Date</th>");
        out.println("<th>Status</th>");
        out.println("<th>Remarks</th>");
        out.println("</tr>");

        String sql =
                "SELECT a.attendance_id, e.employee_code, "
                + "e.employee_name, e.department, "
                + "a.attendance_date, a.status, a.remarks "
                + "FROM attendance a "
                + "JOIN employees e "
                + "ON a.employee_id = e.employee_id ";

        if (employeeCode != null
                && !employeeCode.trim().isEmpty()) {

            sql += "WHERE e.employee_code = ? ";
        }

        sql += "ORDER BY a.attendance_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Set search parameter
            if (employeeCode != null
                    && !employeeCode.trim().isEmpty()) {

                ps.setString(1, employeeCode.trim());
            }

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    out.println("<tr>");

                    out.println(
                            "<td>"
                            + rs.getInt("attendance_id")
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + escape(rs.getString("employee_code"))
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + escape(rs.getString("employee_name"))
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + escape(rs.getString("department"))
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + rs.getDate("attendance_date")
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + escape(rs.getString("status"))
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + escape(rs.getString("remarks"))
                            + "</td>"
                    );

                    out.println("</tr>");
                }

                // No records found
                if (!found) {

                    out.println(
                            "<tr><td colspan='7'>"
                            + "No attendance records found."
                            + "</td></tr>"
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showDatabaseError(response, e);
            return;
        }

        out.println("</table>");

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    // DISPLAY DATABASE ERROR
    private void showDatabaseError(
            HttpServletResponse response,
            SQLException e
    ) throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("<html>");
        out.println("<body>");

        out.println("<h2>Attendance Database Error</h2>");

        out.println(
                "<p>Error: "
                + escape(e.getMessage())
                + "</p>"
        );

        out.println(
                "<p>SQL State: "
                + escape(e.getSQLState())
                + "</p>"
        );

        out.println(
                "<p>Error Code: "
                + e.getErrorCode()
                + "</p>"
        );

        out.println("<a href='index.html'>Go Back</a>");

        out.println("</body>");
        out.println("</html>");
    }

    // REDIRECT WITH MESSAGE
    private void redirectWithMessage(
            HttpServletResponse response,
            String message
    ) throws IOException {

        response.sendRedirect(
                "attendance?message=" + encode(message)
        );
    }

    // URL ENCODING
    private String encode(String value) {

        return URLEncoder.encode(
                value,
                StandardCharsets.UTF_8
        );
    }

    // HTML ESCAPING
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
