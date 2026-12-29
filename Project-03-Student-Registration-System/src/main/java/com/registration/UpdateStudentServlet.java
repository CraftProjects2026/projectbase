package com.registration;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/edit")
public class UpdateStudentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        int id;

        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (Exception e) {
            response.sendError(400, "Invalid student ID.");
            return;
        }

        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    response.sendError(404, "Student not found.");
                    return;
                }

                String name = rs.getString("student_name");
                String email = rs.getString("email");
                String phone = rs.getString("phone_number");
                String gender = rs.getString("gender");
                String course = rs.getString("course");
                String registerNumber = rs.getString("register_number");
                int semester = rs.getInt("semester");

                response.setContentType("text/html;charset=UTF-8");

                var out = response.getWriter();

                out.println("""
                    <!DOCTYPE html>
                    <html>
                    <head>
                    <title>Edit Student</title>
                    <link rel='stylesheet' href='style.css'>
                    </head>
                    <body>
                    <div class='form-container'>
                    <h1>Update Student Details</h1>
                    """);

                out.println("<form method='post' action='edit'>");

                out.println("<input type='hidden' name='id' value='" + id + "'>");

                out.println("<label>Register Number</label>");
                out.println("<input name='registerNumber' required value='" + escape(registerNumber) + "'>");

                out.println("<label>Student Name</label>");
                out.println("<input name='studentName' required value='" + escape(name) + "'>");

                out.println("<label>Email</label>");
                out.println("<input type='email' name='email' required value='" + escape(email) + "'>");

                out.println("<label>Phone</label>");
                out.println("<input name='phone' required value='" + escape(phone) + "'>");

                out.println("<label>Gender</label>");
                out.println("<select name='gender' required>");

                out.println(option("Male", gender));
                out.println(option("Female", gender));
                out.println(option("Other", gender));

                out.println("</select>");

                out.println("<label>Course</label>");
                out.println("<input name='course' required value='" + escape(course) + "'>");

                out.println("<label>Semester</label>");
                out.println("<input type='number' name='semester' min='1' max='10' required value='" + semester + "'>");

                out.println("""
                    <button type='submit'>Update Student</button>
                    </form>
                    <br>
                    <a href='students'>Back to Students</a>
                    </div>
                    </body>
                    </html>
                    """);
            }

    } catch (Exception e) {
            throw new ServletException("Unable to load student.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            int semester = Integer.parseInt(request.getParameter("semester"));

            if (semester < 1 || semester > 10) {
                response.sendError(400, "Invalid semester.");
                return;
            }

            String sql = """
                    UPDATE students
                    SET register_number = ?, student_name = ?,
                        email = ?, phone_number = ?, gender = ?,
                        course = ?, semester = ?
                    WHERE student_id = ?
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, request.getParameter("registerNumber").trim());
                ps.setString(2, request.getParameter("studentName").trim());
                ps.setString(3, request.getParameter("email").trim());
                ps.setString(4, request.getParameter("phone").trim());
                ps.setString(5, request.getParameter("gender"));
                ps.setString(6, request.getParameter("course").trim());
                ps.setInt(7, semester);
                ps.setInt(8, id);

                ps.executeUpdate();
            }

            response.sendRedirect(request.getContextPath() + "/students");

        } catch (Exception e) {
            throw new ServletException("Unable to update student.", e);
        }
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    private String option(String value, String selected) {
        return "<option value='" + value + "' " +
                (value.equals(selected) ? "selected" : "") +
                ">" + value + "</option>";
    }
}