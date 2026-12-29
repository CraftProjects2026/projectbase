package com.feedback;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/feedback/*")
public class FeedbackServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if ("/admin".equals(path)) {
            showAdminDashboard(request, response);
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

        if ("/submit".equals(path)) {
            submitFeedback(request, response);
        } else if ("/delete".equals(path)) {
            deleteFeedback(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // Submit Feedback
    private void submitFeedback(HttpServletRequest request,
                                HttpServletResponse response)
            throws IOException {

        String name = request.getParameter("studentName");
        String registerNumber = request.getParameter("registerNumber");
        String email = request.getParameter("email");
        String category = request.getParameter("category");
        String faculty = request.getParameter("facultyName");
        String comments = request.getParameter("comments");

        try {
            int rating = Integer.parseInt(request.getParameter("rating"));

            if (name == null || name.isBlank()
                    || registerNumber == null || registerNumber.isBlank()
                    || email == null || email.isBlank()
                    || category == null || category.isBlank()
                    || comments == null || comments.isBlank()
                    || rating < 1 || rating > 5) {

                response.sendError(400, "Please provide valid feedback details.");
                return;
            }

            if (faculty == null) {
                faculty = "";
            }

            String sql = """
                    INSERT INTO feedback
                    (student_name, register_number, email, category,
                     faculty_name, rating, comments)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name.trim());
                ps.setString(2, registerNumber.trim());
                ps.setString(3, email.trim());
                ps.setString(4, category);
                ps.setString(5, faculty.trim());
                ps.setInt(6, rating);
                ps.setString(7, comments.trim());

                ps.executeUpdate();
            }

            response.sendRedirect(
                    request.getContextPath() + "/index.html?success=1");

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid rating.");
        } catch (SQLException e) {
            throw new IOException("Unable to save feedback: " + e.getMessage(), e);
        }
    }

// Admin Dashboard
    private void showAdminDashboard(HttpServletRequest request,
                                    HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        String search = request.getParameter("registerNumber");
        String category = request.getParameter("category");

        try (PrintWriter out = response.getWriter();
             Connection con = DBConnection.getConnection()) {

            String summarySql = """
                    SELECT COUNT(*) AS total,
                           ROUND(AVG(rating), 2) AS average_rating
                    FROM feedback
                    """;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(summarySql)) {

                rs.next();

                out.println("""
                        <!DOCTYPE html>
                        <html>
                        <head>
                            <title>Feedback Admin Dashboard</title>
                            <link rel='stylesheet' href='../style.css'>
                        </head>
                        <body>
                        <div class='container admin-container'>
                            <h1>Feedback Admin Dashboard</h1>
                        """);

                out.println("<div class='summary'>");
                out.println("<div class='summary-card'><h2>"
                        + rs.getInt("total")
                        + "</h2><p>Total Feedback</p></div>");

                out.println("<div class='summary-card'><h2>"
                        + (rs.getObject("average_rating") == null
                        ? "0" : rs.getBigDecimal("average_rating"))
                        + "</h2><p>Average Rating</p></div>");
                out.println("</div>");
            }

            out.println("""
                    <form method='get' action='admin' class='search-form'>
                        <input type='text' name='registerNumber'
                               placeholder='Search register number'
                               value='""" + escape(search == null ? "" : search) + """
                               '>

                        <select name='category'>
                            <option value=''>All Categories</option>
                    """);

            String[] categories = {
                    "Faculty", "Course", "Facilities", "Other"
            };

            for (String c : categories) {
                out.println("<option value='" + c + "' "
                        + (c.equals(category) ? "selected" : "")
                        + ">" + c + "</option>");
            }


out.println("""
                        </select>
                        <button type='submit'>Search</button>
                        <a href='admin'>Reset</a>
                    </form>

                    <div class='table-wrapper'>
                    <table>
                        <tr>
                            <th>ID</th>
                            <th>Student</th>
                            <th>Register No.</th>
                            <th>Email</th>
                            <th>Category</th>
                            <th>Faculty</th>
                            <th>Rating</th>
                            <th>Comments</th>
                            <th>Date</th>
                            <th>Action</th>
                        </tr>
                    """);

            StringBuilder sql = new StringBuilder(
                    "SELECT * FROM feedback WHERE 1=1");

            if (search != null && !search.isBlank()) {
                sql.append(" AND register_number LIKE ?");
            }

            if (category != null && !category.isBlank()) {
                sql.append(" AND category = ?");
            }

            sql.append(" ORDER BY submitted_at DESC");

            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {

                int index = 1;

                if (search != null && !search.isBlank()) {
                    ps.setString(index++, "%" + search.trim() + "%");
                }

                if (category != null && !category.isBlank()) {
                    ps.setString(index, category);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        out.println("<tr>");

                        out.println("<td>" + rs.getInt("feedback_id") + "</td>");
                        out.println("<td>" + escape(rs.getString("student_name")) + "</td>");
                        out.println("<td>" + escape(rs.getString("register_number")) + "</td>");
                        out.println("<td>" + escape(rs.getString("email")) + "</td>");
                        out.println("<td>" + escape(rs.getString("category")) + "</td>");
                        out.println("<td>" + escape(rs.getString("faculty_name")) + "</td>");
                        out.println("<td>" + rs.getInt("rating") + "/5</td>");
                        out.println("<td>" + escape(rs.getString("comments")) + "</td>");
                        out.println("<td>" + rs.getTimestamp("submitted_at") + "</td>");

                        out.println("""
                                <td>
                                    <form method='post' action='delete'
                                          onsubmit="return confirm('Delete this feedback?')">
                                """);

                        out.println("<input type='hidden' name='id' value='"
                                + rs.getInt("feedback_id") + "'>");
out.println("""
                                        <button class='delete-btn' type='submit'>
                                            Delete
                                        </button>
                                    </form>
                                </td>
                                """);

                        out.println("</tr>");
                    }
                }
            }

            out.println("""
                    </table>
                    </div>
                    </div>
                    </body>
                    </html>
                    """);

        } catch (SQLException e) {
            response.setStatus(500);
            response.getWriter().println(
                    "Database error: " + escape(e.getMessage()));
        }
    }

    // Delete Feedback
    private void deleteFeedback(HttpServletRequest request,
                                HttpServletResponse response)
            throws IOException {

        try {
            int id = Integer.parseInt(request.getParameter("id"));

            String sql = "DELETE FROM feedback WHERE feedback_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);
                ps.executeUpdate();
            }

            response.sendRedirect(
                    request.getContextPath() + "/feedback/admin");

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid feedback ID.");
        } catch (SQLException e) {
            throw new IOException("Unable to delete feedback.", e);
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