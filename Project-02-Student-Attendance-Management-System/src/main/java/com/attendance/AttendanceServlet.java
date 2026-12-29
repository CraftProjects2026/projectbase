package com.attendance;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/attendance")

public class AttendanceServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html");

        PrintWriter out = response.getWriter();

        String registerNumber =
                request.getParameter("registerNumber");

        String status =
                request.getParameter("status");

        String sql = "INSERT INTO attendance " +
                "(student_id, attendance_date, status) " +
                "SELECT student_id, CURRENT_DATE, ? " +
                "FROM students WHERE register_number = ?";

        try (
            Connection connection = DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            if (connection == null) {
                throw new SQLException("Database connection unavailable.");
            }

            statement.setString(1, status);
            statement.setString(2, registerNumber);

            int result = statement.executeUpdate();

            if (result > 0) {

                out.println("<h2>Attendance Marked Successfully!</h2>");

            } else {

                out.println("<h2>Student Not Found!</h2>");

            }

        } catch (SQLException e) {

            out.println("<h2>Error: " + e.getMessage() + "</h2>");

            e.printStackTrace();

        }

        out.println("<br><a href='index.html'>Go Back</a>");
    }
}