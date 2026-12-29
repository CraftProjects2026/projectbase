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

@WebServlet("/students")

public class StudentServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html");

        PrintWriter out = response.getWriter();

        String registerNumber =
                request.getParameter("registerNumber");

        String studentName =
                request.getParameter("studentName");

        String course =
                request.getParameter("course");

        String sql = "INSERT INTO students " +
                "(register_number, student_name, course) " +
                "VALUES (?, ?, ?)";

        try (
            Connection connection = DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            if (connection == null) {
                throw new SQLException("Database connection unavailable.");
            }

            statement.setString(1, registerNumber);
            statement.setString(2, studentName);
            statement.setString(3, course);

            int result = statement.executeUpdate();

            if (result > 0) {

                out.println("<h2>Student Registered Successfully!</h2>");

            } else {

                out.println("<h2>Student Registration Failed!</h2>");

            }

        } catch (SQLException e) {

            out.println("<h2>Error: " + e.getMessage() + "</h2>");

            e.printStackTrace();

        }

        out.println("<br><a href='index.html'>Go Back</a>");
    }
}