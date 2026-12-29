
package com.leave;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;

@WebServlet(urlPatterns = {"/register", "/login", "/logout"})
public class AuthServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/register".equals(path)) {

            registerStudent(request, response);

        } else if ("/login".equals(path)) {

            loginUser(request, response);

        } else {

            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // STUDENT REGISTRATION
    private void registerStudent(HttpServletRequest request,
                                 HttpServletResponse response)
            throws ServletException, IOException {

        String sql = "INSERT INTO students " +
                "(register_number, student_name, email, password, course, semester) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.getParameter("registerNumber"));
            ps.setString(2, request.getParameter("studentName"));
            ps.setString(3, request.getParameter("email"));
            ps.setString(4, request.getParameter("password"));
            ps.setString(5, request.getParameter("course"));
            ps.setInt(6, Integer.parseInt(
                    request.getParameter("semester")));

            ps.executeUpdate();

            response.sendRedirect(
                    request.getContextPath() + "/index.html?registered=1"
            );

        } catch (SQLIntegrityConstraintViolationException e) {

            response.sendError(
                    HttpServletResponse.SC_CONFLICT,
                    "Register number or email already exists."
            );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid semester value."
            );

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

    // STUDENT AND ADMIN LOGIN
    private void loginUser(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        String role = request.getParameter("role");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String sql;

        if ("admin".equals(role)) {

            sql = "SELECT username FROM admin " +
                    "WHERE username=? AND password=?";

        } else if ("student".equals(role)) {

            sql = "SELECT student_id, student_name FROM students " +
                    "WHERE register_number=? AND password=?";

        } else {

            response.sendRedirect(
                    request.getContextPath() + "/index.html?error=1"
            );
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    // Create a fresh session after authentication
                    HttpSession oldSession = request.getSession(false);

                    if (oldSession != null) {
                        oldSession.invalidate();
                    }

                    HttpSession session = request.getSession(true);

                    if ("admin".equals(role)) {

                        session.setAttribute("role", "admin");
                        session.setAttribute("adminUsername", username);

                        response.sendRedirect(
                                request.getContextPath() + "/admin"
                        );

                    } else {

                        session.setAttribute("role", "student");

                        session.setAttribute(
                                "studentId",
                                rs.getInt("student_id")
                        );

                        session.setAttribute(
                                "studentName",
                                rs.getString("student_name")
                        );

                        response.sendRedirect(
                                request.getContextPath() + "/apply-leave.html"
                        );
                    }

                } else {

                    response.sendRedirect(
                            request.getContextPath() + "/index.html?error=1"
                    );
                }
            }

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

    // LOGOUT
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/logout".equals(path)) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            response.sendRedirect(
                    request.getContextPath() + "/index.html"
            );

        } else {

            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
