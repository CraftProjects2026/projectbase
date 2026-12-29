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

@WebServlet("/students")
public class ViewStudentsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String search = request.getParameter("search");

        String sql = """
                SELECT * FROM students
                WHERE register_number LIKE ?
                OR student_name LIKE ?
                ORDER BY student_id DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String keyword = "%" + (search == null ? "" : search.trim()) + "%";

            ps.setString(1, keyword);
            ps.setString(2, keyword);

            try (ResultSet rs = ps.executeQuery();
                 var out = response.getWriter()) {

                out.println("""
                    <!DOCTYPE html>
                    <html>
                    <head>
                    <title>Student Records</title>
                    <link rel='stylesheet' href='style.css'>
                    </head>
                    <body>
                    <div class='container'>
                    <h1>Registered Students</h1>
                    <a class='btn' href='index.html'>Dashboard</a>
                    <a class='btn' href='register.html'>Add Student</a>

                    <form method='get' action='students' class='search-form'>
                    <input type='text' name='search'
                    placeholder='Search name or register number'>
                    <button type='submit'>Search</button>
                    </form>

                    <table>
                    <tr>
                    <th>ID</th>
                    <th>Register No.</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Gender</th>
                    <th>Course</th>
                    <th>Semester</th>
                    <th>Actions</th>
                    </tr>
                    """);

                while (rs.next()) {

                    int id = rs.getInt("student_id");

                    out.println("<tr>");
                    out.println("<td>" + id + "</td>");
                    out.println("<td>" + escape(rs.getString("register_number")) + "</td>");
                    out.println("<td>" + escape(rs.getString("student_name")) + "</td>");
                    out.println("<td>" + escape(rs.getString("email")) + "</td>");
                    out.println("<td>" + escape(rs.getString("phone_number")) + "</td>");
                    out.println("<td>" + escape(rs.getString("gender")) + "</td>");
                    out.println("<td>" + escape(rs.getString("course")) + "</td>");
                    out.println("<td>" + rs.getInt("semester") + "</td>");

                    out.println("<td>");
                    out.println("<a href='edit?id=" + id + "'>Edit</a> | ");

                    out.println("""
                        <form method='post' action='delete'
                        style='display:inline'
                        onsubmit="return confirm('Delete this student?')">
                        """);

                    out.println("<input type='hidden' name='id' value='" + id + "'>");
                    out.println("<button type='submit'>Delete</button>");
                    out.println("</form>");

                    out.println("</td>");
                    out.println("</tr>");
                }

                out.println("""
                    </table>
                    </div>
                    </body>
                    </html>
                    """);
            }

        } catch (Exception e) {

            throw new ServletException("Unable to retrieve student records.", e);
        }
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