package com.feedback;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet(urlPatterns = {"/login", "/logout", "/app/*"})
public class FeedbackServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if ("/login".equals(request.getServletPath())) {
            login(request, response);
            return;
        }

        if (!isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String action = request.getPathInfo();

        if ("/student/add".equals(action)) {
            addStudent(request, response);
        }
        else if ("/subject/add".equals(action)) {
            addSubject(request, response);
        }
        else if ("/feedback/save".equals(action)) {
            saveFeedback(request, response);
        }
        else {
            response.sendError(404);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if ("/logout".equals(request.getServletPath())) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        if (!isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String action = request.getPathInfo();

        if (action == null || "/".equals(action)) {
            dashboard(request, response);
        }
        else if ("/students".equals(action)) {
            students(request, response);
        }
        else if ("/subjects".equals(action)) {
            subjects(request, response);
        }
        else if ("/feedback".equals(action)) {
            feedbackForm(request, response);
        }
        else if ("/reports".equals(action)) {
            reports(request, response);
        }
        else {
            response.sendError(404);
        }
    }

    // ADMIN LOGIN

    private void login(HttpServletRequest request,
                       HttpServletResponse response)
            throws IOException {

        String sql =
            "SELECT * FROM admin WHERE username=? AND password=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.getParameter("username"));
            ps.setString(2, request.getParameter("password"));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    HttpSession session = request.getSession();
                    session.setAttribute(
                        "admin",
                        request.getParameter("username")
                    );

                    response.sendRedirect(
                        request.getContextPath() + "/app/"
                    );

                } else {

                    response.sendRedirect(
                        request.getContextPath() + "/?error=1"
                    );
                }
            }

        } catch (SQLException e) {
            throw new IOException("Login failed", e);
        }
    }

    // SESSION CHECK

    private boolean isLoggedIn(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null
            && session.getAttribute("admin") != null;
    }

    // COMMON HEADER

    private void header(HttpServletResponse response,
                        String title) throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String context = getServletContext().getContextPath();

        out.println("<html><head><title>" + title + "</title>");
        out.println("<link rel='stylesheet' href='" +
                context + "/style.css'>");
        out.println("</head><body>");

        out.println("<header>");
        out.println("<h2>Student Feedback System</h2>");

        out.println("<nav>");
        out.println("<a href='" + context + "/app/'>Dashboard</a>");
        out.println("<a href='" + context + "/app/students'>Students</a>");
        out.println("<a href='" + context + "/app/subjects'>Subjects</a>");
        out.println("<a href='" + context + "/app/feedback'>Feedback</a>");
        out.println("<a href='" + context + "/app/reports'>Reports</a>");
        out.println("<a href='" + context + "/logout'>Logout</a>");
        out.println("</nav>");

        out.println("</header><main>");
        out.println("<h1>" + title + "</h1>");
    }

    private void footer(HttpServletResponse response)
            throws IOException {

        response.getWriter().println("</main></body></html>");
    }

    // DASHBOARD

    private void dashboard(HttpServletRequest request,
                           HttpServletResponse response)
            throws IOException {

        header(response, "Admin Dashboard");

        PrintWriter out = response.getWriter();

        out.println("<section class='card'>");
        out.println("<h2>Welcome Admin!</h2>");
        out.println("<p>Student Feedback Management System</p>");
        out.println("</section>");

        out.println("<section class='card'>");
        out.println("<h3>Student Management</h3>");
        out.println("<a href='students'>Manage Students</a>");
        out.println("</section>");

        out.println("<section class='card'>");
        out.println("<h3>Subject Management</h3>");
        out.println("<a href='subjects'>Manage Subjects</a>");
        out.println("</section>");

        out.println("<section class='card'>");
        out.println("<h3>Submit Feedback</h3>");
        out.println("<a href='feedback'>Submit Feedback</a>");
        out.println("</section>");

        out.println("<section class='card'>");
        out.println("<h3>Feedback Reports</h3>");
        out.println("<a href='reports'>View Reports</a>");
        out.println("</section>");

        footer(response);
    }

    // ADD STUDENT

    private void addStudent(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        String sql = "INSERT INTO students "
            + "(register_number, student_name, course, semester, email) "
            + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.getParameter("register_number"));
            ps.setString(2, request.getParameter("student_name"));
            ps.setString(3, request.getParameter("course"));
            ps.setInt(4, Integer.parseInt(
                request.getParameter("semester")));
            ps.setString(5, request.getParameter("email"));

            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/app/students"
            );

        } catch (Exception e) {
            throw new IOException("Unable to add student", e);
        }
    }

    // DISPLAY STUDENTS

    private void students(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        header(response, "Student Management");

        PrintWriter out = response.getWriter();

        String context = getServletContext().getContextPath();

        out.println("<section class='card'>");
        out.println("<h2>Add Student</h2>");

        out.println("<form method='post' action='" +
            context + "/app/student/add'>");

        out.println("<label>Register Number</label>");
        out.println("<input name='register_number' required>");

        out.println("<label>Student Name</label>");
        out.println("<input name='student_name' required>");

        out.println("<label>Course</label>");
        out.println("<input name='course' required>");

        out.println("<label>Semester</label>");
        out.println("<input type='number' name='semester' required>");

        out.println("<label>Email</label>");
        out.println("<input type='email' name='email'>");

        out.println("<button type='submit'>Add Student</button>");
        out.println("</form></section>");

        out.println("<section class='card'>");
        out.println("<h2>Student List</h2>");

        out.println("<table>");
        out.println("<tr><th>Register Number</th>"
            + "<th>Name</th><th>Course</th>"
            + "<th>Semester</th><th>Email</th></tr>");

        String sql = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                out.println("<tr>");
                out.println("<td>" + escape(rs.getString("register_number")) + "</td>");
                out.println("<td>" + escape(rs.getString("student_name")) + "</td>");
                out.println("<td>" + escape(rs.getString("course")) + "</td>");
                out.println("<td>" + rs.getInt("semester") + "</td>");
                out.println("<td>" + escape(rs.getString("email")) + "</td>");
                out.println("</tr>");
            }

        } catch (SQLException e) {
            throw new IOException(e);
        }

        out.println("</table></section>");

        footer(response);
    }

    // ADD SUBJECT

    private void addSubject(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        String sql = "INSERT INTO subjects "
            + "(subject_code, subject_name) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.getParameter("subject_code"));
            ps.setString(2, request.getParameter("subject_name"));

            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/app/subjects"
            );

        } catch (SQLException e) {
            throw new IOException("Unable to add subject", e);
        }
    }

    // DISPLAY SUBJECTS

    private void subjects(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        header(response, "Subject Management");

        PrintWriter out = response.getWriter();

        String context = getServletContext().getContextPath();

        out.println("<section class='card'>");
        out.println("<h2>Add Subject</h2>");

        out.println("<form method='post' action='" +
            context + "/app/subject/add'>");

        out.println("<label>Subject Code</label>");
        out.println("<input name='subject_code' required>");

        out.println("<label>Subject Name</label>");
        out.println("<input name='subject_name' required>");

        out.println("<button type='submit'>Add Subject</button>");
        out.println("</form></section>");

        out.println("<section class='card'>");
        out.println("<h2>Subject List</h2>");

        out.println("<table>");
        out.println("<tr><th>Subject Code</th><th>Subject Name</th></tr>");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM subjects");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                out.println("<tr>");
                out.println("<td>" + escape(rs.getString("subject_code")) + "</td>");
                out.println("<td>" + escape(rs.getString("subject_name")) + "</td>");
                out.println("</tr>");
            }

        } catch (SQLException e) {
            throw new IOException(e);
        }

        out.println("</table></section>");

        footer(response);
    }

    // FEEDBACK FORM

    private void feedbackForm(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        header(response, "Submit Feedback");

        PrintWriter out = response.getWriter();

        String context = getServletContext().getContextPath();

        out.println("<section class='card'>");

        out.println("<form method='post' action='" +
            context + "/app/feedback/save'>");

        out.println("<label>Select Student</label>");
        out.println("<select name='student_id' required>");
        out.println("<option value=''>Select Student</option>");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM students");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.println("<option value='" + rs.getInt("student_id") +
                    "'>" + escape(rs.getString("register_number")) +
                    " - " + escape(rs.getString("student_name")) +
                    "</option>");
            }

        } catch (SQLException e) {
            throw new IOException(e);
        }

        out.println("</select>");

        out.println("<label>Select Subject</label>");
        out.println("<select name='subject_id' required>");
        out.println("<option value=''>Select Subject</option>");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM subjects");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.println("<option value='" + rs.getInt("subject_id") +
                    "'>" + escape(rs.getString("subject_name")) +
                    "</option>");
            }

        } catch (SQLException e) {
            throw new IOException(e);
        }

        out.println("</select>");

        out.println("<label>Rating</label>");
        out.println("<select name='rating' required>");
        out.println("<option value=''>Select Rating</option>");
        out.println("<option value='1'>1 - Poor</option>");
        out.println("<option value='2'>2 - Fair</option>");
        out.println("<option value='3'>3 - Good</option>");
        out.println("<option value='4'>4 - Very Good</option>");
        out.println("<option value='5'>5 - Excellent</option>");
        out.println("</select>");

        out.println("<label>Comments</label>");
        out.println("<textarea name='comments' rows='4'></textarea>");

        out.println("<button type='submit'>Submit Feedback</button>");

        out.println("</form></section>");

        footer(response);
    }

    // SAVE FEEDBACK

    private void saveFeedback(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        String sql = "INSERT INTO feedback "
            + "(student_id, subject_id, rating, comments) "
            + "VALUES (?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE "
            + "rating=VALUES(rating), comments=VALUES(comments), "
            + "submitted_at=CURRENT_TIMESTAMP";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int rating = Integer.parseInt(
                request.getParameter("rating"));

            if (rating < 1 || rating > 5) {
                throw new IOException("Rating must be between 1 and 5");
            }

            ps.setInt(1, Integer.parseInt(
                request.getParameter("student_id")));

            ps.setInt(2, Integer.parseInt(
                request.getParameter("subject_id")));

            ps.setInt(3, rating);

            ps.setString(4, request.getParameter("comments"));

            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/app/reports"
            );

        } catch (SQLException | NumberFormatException e) {
            throw new IOException("Unable to save feedback", e);
        }
    }

    // FEEDBACK REPORTS

    private void reports(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        header(response, "Feedback Reports");

        PrintWriter out = response.getWriter();

        out.println("<section class='card'>");

        out.println("<table>");
        out.println("<tr><th>Register Number</th>"
            + "<th>Student</th><th>Subject</th>"
            + "<th>Rating</th><th>Comments</th>"
            + "<th>Date</th></tr>");

        String sql = "SELECT s.register_number, s.student_name, "
            + "sub.subject_name, f.rating, f.comments, f.submitted_at "
            + "FROM feedback f "
            + "JOIN students s ON f.student_id=s.student_id "
            + "JOIN subjects sub ON f.subject_id=sub.subject_id "
            + "ORDER BY f.submitted_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                out.println("<tr>");

                out.println("<td>" + escape(rs.getString("register_number")) + "</td>");
                out.println("<td>" + escape(rs.getString("student_name")) + "</td>");
                out.println("<td>" + escape(rs.getString("subject_name")) + "</td>");
                out.println("<td>" + rs.getInt("rating") + "/5</td>");
                out.println("<td>" + escape(rs.getString("comments")) + "</td>");
                out.println("<td>" + rs.getTimestamp("submitted_at") + "</td>");

                out.println("</tr>");
            }

        } catch (SQLException e) {
            throw new IOException(e);
        }

        out.println("</table></section>");

        footer(response);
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

