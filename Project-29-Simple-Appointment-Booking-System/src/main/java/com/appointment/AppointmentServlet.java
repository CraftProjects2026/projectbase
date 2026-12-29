package com.appointment;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;

@WebServlet("/appointments/*")
public class AppointmentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if (path == null || path.equals("/") || path.equals("/list")) {
            showAppointments(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if ("/book".equals(path)) {
            bookAppointment(request, response);

        } else if ("/cancel".equals(path)) {
            cancelAppointment(request, response);

        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // Book Appointment
    private void bookAppointment(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        String name = request.getParameter("customerName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String date = request.getParameter("appointmentDate");
        String time = request.getParameter("appointmentTime");
        String purpose = request.getParameter("purpose");

        try {

            if (name == null || name.isBlank()
                    || email == null || email.isBlank()
                    || phone == null || phone.isBlank()
                    || date == null || date.isBlank()
                    || time == null || time.isBlank()
                    || purpose == null || purpose.isBlank()) {

                sendMessage(response, "Please fill all fields.");
                return;
            }

            name = name.trim();
            email = email.trim();
            phone = phone.trim();
            purpose = purpose.trim();

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                sendMessage(response, "Please enter a valid email address.");
                return;
            }

            if (!phone.matches("[6-9][0-9]{9}")) {
                sendMessage(response, "Enter a valid 10-digit Indian phone number.");
                return;
            }

            LocalDate appointmentDate = LocalDate.parse(date);
            LocalTime appointmentTime = LocalTime.parse(time);

            if (appointmentDate.isBefore(LocalDate.now())) {
                sendMessage(response, "Please select a future date.");
                return;
            }

            if (appointmentDate.equals(LocalDate.now())
                    && !appointmentTime.isAfter(LocalTime.now())) {

                sendMessage(response, "Please select a future time.");
                return;
            }

            String sql = """
                    INSERT INTO appointments
                    (customer_name, email, phone,
                     appointment_date, appointment_time, purpose)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql,
                         Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, name);
ps.setString(2, email);
                ps.setString(3, phone);
                ps.setDate(4, Date.valueOf(appointmentDate));
                ps.setTime(5, Time.valueOf(appointmentTime));
                ps.setString(6, purpose);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        int id = rs.getInt(1);

                        response.sendRedirect(
                                request.getContextPath()
                                + "/index.html?success=1&id=" + id);
                    }
                }
            }

        } catch (IllegalArgumentException e) {

            sendMessage(response, "Invalid appointment date or time.");

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                sendMessage(response,
                        "This appointment date and time is already booked.");
            } else {
                throw new IOException("Unable to book appointment: "
                        + e.getMessage(), e);
            }
        }
    }
// Display Appointments
    private void showAppointments(HttpServletRequest request,
                                  HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        String sql = """
                SELECT * FROM appointments
                ORDER BY appointment_date DESC, appointment_time DESC
                """;

        try (PrintWriter out = response.getWriter();
             Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            out.println("""
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>Appointment List</title>
                        <link rel='stylesheet' href='../style.css'>
                    </head>
                    <body>
                    <div class='container list-container'>

                    <h1>Appointment Management</h1>

                    <a href='../index.html' class='back-btn'>
                        Book New Appointment
                    </a>

                    <div class='table-wrapper'>
                    <table>
                    <tr>
                        <th>ID</th>
                        <th>Customer Name</th>
                        <th>Email</th>
                        <th>Phone</th>
                        <th>Date</th>
                        <th>Time</th>
                        <th>Purpose</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                    """);

            boolean found = false;

            while (rs.next()) {

                found = true;

                int id = rs.getInt("appointment_id");

                String status = rs.getString("status");

                out.println("<tr>");

                out.println("<td>" + id + "</td>");

                out.println("<td>" +
                        escape(rs.getString("customer_name")) + "</td>");

                out.println("<td>" +
                        escape(rs.getString("email")) + "</td>");

                out.println("<td>" +
                        escape(rs.getString("phone")) + "</td>");

                out.println("<td>" +
                        rs.getDate("appointment_date") + "</td>");

                out.println("<td>" +
                        rs.getTime("appointment_time") + "</td>");

                out.println("<td>" +
                        escape(rs.getString("purpose")) + "</td>");

                out.println("<td>" + escape(status) + "</td>");

                out.println("<td>");

                if ("Booked".equals(status)) {


out.println("""
                            <form method='post' action='cancel'
                            onsubmit="return confirm('Cancel this appointment?')">
                            """);

                    out.println("<input type='hidden' name='id' value='"
                            + id + "'>");

                    out.println("""
                            <button type='submit' class='cancel-btn'>
                            Cancel
                            </button>
                            </form>
                            """);

                } else {

                    out.println("<span>Cancelled</span>");
                }

                out.println("</td>");

                out.println("</tr>");
            }

            if (!found) {
                out.println("""
                        <tr>
                            <td colspan='9'>No appointments found.</td>
                        </tr>
                        """);
            }

            out.println("""
                    </table>
                    </div>
                    </div>
                    </body>
                    </html>
                    """);

        } catch (SQLException e) {

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().println(
                    "Database error: " + escape(e.getMessage()));
        }
    }
// Cancel Appointment
    private void cancelAppointment(HttpServletRequest request,
                                   HttpServletResponse response)
            throws IOException {

        try {

            int id = Integer.parseInt(request.getParameter("id"));

            String sql = """
                    UPDATE appointments
                    SET status = 'Cancelled'
                    WHERE appointment_id = ?
                    AND status = 'Booked'
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                ps.executeUpdate();
            }

            response.sendRedirect(
                    request.getContextPath() + "/appointments/list");

        } catch (NumberFormatException e) {

            response.sendError(400, "Invalid appointment ID.");

        } catch (SQLException e) {

            throw new IOException("Unable to cancel appointment.", e);
        }
    }
// Display message
    private void sendMessage(HttpServletResponse response,
                             String message) throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            out.println("<html><head><title>Appointment Message</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<div class='container'>");

            out.println("<h2>" + escape(message) + "</h2>");

            out.println("<a href='index.html' class='back-btn'>Go Back</a>");

            out.println("</div></body></html>");
        }
    }

    // HTML escaping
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