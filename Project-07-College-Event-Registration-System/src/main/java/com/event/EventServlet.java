package com.event;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet(urlPatterns = {"/events", "/register", "/admin"})
public class EventServlet extends HttpServlet {

    private String escape(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String path = request.getServletPath();

        try (PrintWriter out = response.getWriter();
             Connection con = DBConnection.getConnection()) {

            out.println("<html><head>");
            out.println("<title>College Event Registration</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            if (path.equals("/register")) {

                int eventId = Integer.parseInt(
                    request.getParameter("eventId")
                );

                out.println("<h1>Event Registration</h1>");

                out.println("<form action='register' method='post'>");

                out.println("<input type='hidden' name='eventId' value='" +
                    eventId + "'>");

                out.println("<label>Student Name</label>");
                out.println("<input name='studentName' required>");

                out.println("<label>Register Number</label>");
                out.println("<input name='registerNumber' required>");

                out.println("<label>Email</label>");
                out.println("<input type='email' name='email' required>");

                out.println("<label>Phone</label>");
                out.println("<input name='phone'>");

                out.println("<button type='submit'>Register</button>");

                out.println("</form>");

            } else if (path.equals("/admin")) {

                out.println("<h1>Registered Students</h1>");

                String sql =
                    "SELECT r.*, e.event_name FROM registrations r " +
                    "JOIN events e ON r.event_id=e.event_id " +
                    "ORDER BY r.registered_at DESC";

                try (PreparedStatement ps =
                         con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    out.println("<table border='1'>");
                    out.println("<tr><th>Student</th><th>Register Number</th>");
                    out.println("<th>Email</th><th>Event</th></tr>");

                    while (rs.next()) {

                        out.println("<tr>");

                        out.println("<td>" +
                            escape(rs.getString("student_name")) +
                            "</td>");

                        out.println("<td>" +
                            escape(rs.getString("register_number")) +
                            "</td>");

                        out.println("<td>" +
                            escape(rs.getString("email")) +
                            "</td>");

                        out.println("<td>" +
                            escape(rs.getString("event_name")) +
                            "</td>");

                        out.println("</tr>");
                    }

                    out.println("</table>");
                }

            } else {

                out.println("<h1>Upcoming College Events</h1>");

                String sql =
                    "SELECT * FROM events " +
                    "WHERE event_date >= CURDATE() ORDER BY event_date";

                try (PreparedStatement ps =
                         con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        out.println("<div class='card'>");

                        out.println("<h2>" +
                            escape(rs.getString("event_name")) +
                            "</h2>");

                        out.println("<p>" +
                            escape(rs.getString("description")) +
                            "</p>");

                        out.println("<p>Date: " +
                            rs.getDate("event_date") +
                            "</p>");

                        out.println("<p>Venue: " +
                            escape(rs.getString("venue")) +
                            "</p>");

                        out.println("<a href='register?eventId=" +
                            rs.getInt("event_id") +
                            "'>Register Now</a>");

                        out.println("</div>");
                    }
                }
            }

            out.println("</body></html>");

        } catch (SQLException | NumberFormatException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String sql =
            "INSERT INTO registrations " +
            "(event_id, student_name, register_number, email, phone) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(
                request.getParameter("eventId")
            ));

            ps.setString(2, request.getParameter("studentName"));
            ps.setString(3, request.getParameter("registerNumber"));
            ps.setString(4, request.getParameter("email"));
            ps.setString(5, request.getParameter("phone"));

            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/success.html"
            );

        } catch (SQLIntegrityConstraintViolationException e) {

            response.sendError(409,
                "You have already registered for this event.");

        } catch (SQLException | NumberFormatException e) {

            throw new ServletException(e);
        }
    }
}