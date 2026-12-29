package com.registration;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String registerNumber =
                request.getParameter("registerNumber");

        String studentName =
                request.getParameter("studentName");

        String email =
                request.getParameter("email");

        String phone =
                request.getParameter("phone");

        String gender =
                request.getParameter("gender");

        String course =
                request.getParameter("course");

        String semesterValue =
                request.getParameter("semester");

        if (registerNumber == null || studentName == null ||
            email == null || phone == null || gender == null ||
            course == null || semesterValue == null ||
            registerNumber.isBlank() || studentName.isBlank() ||
            email.isBlank() || phone.isBlank() || gender.isBlank() ||
            course.isBlank() || semesterValue.isBlank()) {

            response.sendError(400, "All fields are required.");
            return;
        }

        try {
            int semester = Integer.parseInt(semesterValue);

            if (semester < 1 || semester > 10) {
                response.sendError(400, "Invalid semester.");
                return;
            }

            String sql = """
                    INSERT INTO students
                    (register_number, student_name, email,
                     phone_number, gender, course, semester)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, registerNumber.trim());
                ps.setString(2, studentName.trim());
                ps.setString(3, email.trim());
                ps.setString(4, phone.trim());
                ps.setString(5, gender);
                ps.setString(6, course);
                ps.setInt(7, semester);

                ps.executeUpdate();
            }

            response.sendRedirect(
                    request.getContextPath() + "/students?success=registered");

        } catch (NumberFormatException e) {

            response.sendError(400, "Semester must be a number.");

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {

            response.sendError(409,
                    "Register number already exists. Please use another.");

        } catch (Exception e) {

            throw new ServletException("Unable to register student.", e);
        }
    }
}