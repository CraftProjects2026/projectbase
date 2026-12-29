package com.result;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/login", "/logout", "/app/*"})
public class ResultServlet extends HttpServlet {

    // ================= LOGIN =================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String path = request.getServletPath();

        if ("/login".equals(path)) {
            login(request, response);
            return;
        }

        if (!isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String action = request.getPathInfo();

        if (action == null) {
            action = "/";
        }

        switch (action) {

            case "/student/add":
                addStudent(request, response);
                break;

            case "/subject/add":
                addSubject(request, response);
                break;

            case "/marks/save":
                saveMarks(request, response);
                break;

            default:
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ================= GET REQUEST =================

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

            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        if ("/login".equals(path)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        if (!isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String action = request.getPathInfo();

        if (action == null || "/".equals(action)) {
            showDashboard(request, response);
            return;
        }

        switch (action) {

            case "/students":
                showStudents(request, response);
                break;

            case "/subjects":
                showSubjects(request, response);
                break;

            case "/marks":
                showMarksForm(request, response);
                break;

            case "/results":
                showResults(request, response);
                break;

            case "/student/delete":
                deleteStudent(request, response);
                break;

            case "/subject/delete":
                deleteSubject(request, response);
                break;

            default:
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ================= LOGIN METHOD =================

    private void login(HttpServletRequest request,
                       HttpServletResponse response)
            throws IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String sql = "SELECT * FROM admin WHERE username=? AND password=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    HttpSession session = request.getSession();
                    session.setAttribute("admin", username);

                    response.sendRedirect(
                        request.getContextPath() + "/app/");

                } else {

                    response.setContentType("text/html");

                    PrintWriter out = response.getWriter();

                    out.println("<script>");
                    out.println("alert('Invalid username or password');");
                    out.println("window.location='"
                            + request.getContextPath() + "/';");
                    out.println("</script>");
                }
            }

        } catch (SQLException e) {
            throw new IOException("Login failed", e);
        }
    }

    // ================= SESSION CHECK =================

    private boolean isLoggedIn(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null
                && session.getAttribute("admin") != null;
    }

    // ================= PAGE HEADER =================

    private void pageHeader(HttpServletResponse response,
                            String title)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>" + title + "</title>");
        out.println("<link rel='stylesheet' href='"
                + getServletContext().getContextPath()
                + "/style.css'>");

        out.println("<style>");
        out.println("body{font-family:Arial;background:#f3f6fb;margin:0;}");
        out.println("nav{background:#173b67;padding:18px;}");
        out.println("nav a{color:white;margin-right:20px;text-decoration:none;}");
        out.println(".container{max-width:1100px;margin:30px auto;padding:20px;}");
        out.println(".card{background:white;padding:20px;margin:15px 0;border-radius:8px;}");
        out.println("input,select{padding:10px;margin:7px;width:95%;}");
        out.println("button{padding:10px 20px;background:#1769aa;color:white;border:0;cursor:pointer;}");
        out.println("table{width:100%;border-collapse:collapse;background:white;}");
        out.println("th,td{padding:12px;border:1px solid #ddd;text-align:left;}");
        out.println("th{background:#173b67;color:white;}");
        out.println("</style>");

        out.println("</head>");
        out.println("<body>");

        out.println("<nav>");
        out.println("<a href='" + getServletContext().getContextPath()
                + "/app/'>Dashboard</a>");

        out.println("<a href='" + getServletContext().getContextPath()
                + "/app/students'>Students</a>");

        out.println("<a href='" + getServletContext().getContextPath()
                + "/app/subjects'>Subjects</a>");

        out.println("<a href='" + getServletContext().getContextPath()
                + "/app/marks'>Enter Marks</a>");

        out.println("<a href='" + getServletContext().getContextPath()
                + "/app/results'>Results</a>");

        out.println("<a href='" + getServletContext().getContextPath()
                + "/logout'>Logout</a>");

        out.println("</nav>");

        out.println("<div class='container'>");
        out.println("<h1>" + title + "</h1>");
    }

    private void pageFooter(HttpServletResponse response)
            throws IOException {

        PrintWriter out = response.getWriter();

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    // ================= DASHBOARD =================

    private void showDashboard(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        pageHeader(response, "Admin Dashboard");

        PrintWriter out = response.getWriter();

        out.println("<div class='card'>");
        out.println("<h2>Welcome Admin!</h2>");
        out.println("<p>Student Result Management System</p>");
        out.println("</div>");

        out.println("<div class='card'>");
        out.println("<h3>Manage Students</h3>");
        out.println("<a href='students'>View Students</a>");
        out.println("</div>");

        out.println("<div class='card'>");
        out.println("<h3>Manage Subjects</h3>");
        out.println("<a href='subjects'>View Subjects</a>");
        out.println("</div>");

        out.println("<div class='card'>");
        out.println("<h3>Enter Student Marks</h3>");
        out.println("<a href='marks'>Enter Marks</a>");
        out.println("</div>");

        out.println("<div class='card'>");
        out.println("<h3>View Student Results</h3>");
        out.println("<a href='results'>Check Results</a>");
        out.println("</div>");

        pageFooter(response);
    }

    // ================= ADD STUDENT =================

    private void addStudent(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        String sql = "INSERT INTO students "
                + "(register_number, student_name, email, course, semester) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.getParameter("register_number"));
            ps.setString(2, request.getParameter("student_name"));
            ps.setString(3, request.getParameter("email"));
            ps.setString(4, request.getParameter("course"));
            ps.setInt(5, Integer.parseInt(
                    request.getParameter("semester")));

            ps.executeUpdate();

            redirect(request, response, "/app/students");

        } catch (SQLException | NumberFormatException e) {
            throw new IOException("Unable to add student", e);
        }
    }

    // ================= DISPLAY STUDENTS =================

    private void showStudents(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        pageHeader(response, "Student Management");

        PrintWriter out = response.getWriter();

        out.println("<div class='card'>");
        out.println("<h2>Add New Student</h2>");

        out.println("<form method='post' action='"
                + getServletContext().getContextPath()
                + "/app/student/add'>");

        out.println("<input name='register_number' placeholder='Register Number' required>");

        out.println("<input name='student_name' placeholder='Student Name' required>");

        out.println("<input name='email' type='email' placeholder='Email'>");

        out.println("<input name='course' placeholder='Course (BCA/BSc/MSc)' required>");

        out.println("<input name='semester' type='number' min='1' max='12' placeholder='Semester' required>");

        out.println("<button type='submit'>Add Student</button>");

        out.println("</form>");
        out.println("</div>");

        out.println("<h2>Student List</h2>");

        out.println("<table>");
        out.println("<tr><th>ID</th><th>Register Number</th>"
                + "<th>Name</th><th>Email</th>"
                + "<th>Course</th><th>Semester</th><th>Action</th></tr>");

        String sql = "SELECT * FROM students ORDER BY student_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                out.println("<tr>");

                out.println("<td>" + rs.getInt("student_id") + "</td>");

                out.println("<td>" + escape(rs.getString("register_number")) + "</td>");

                out.println("<td>" + escape(rs.getString("student_name")) + "</td>");

                out.println("<td>" + escape(rs.getString("email")) + "</td>");

                out.println("<td>" + escape(rs.getString("course")) + "</td>");

                out.println("<td>" + rs.getInt("semester") + "</td>");

                out.println("<td><a href='"
                        + getServletContext().getContextPath()
                        + "/app/student/delete?id="
                        + rs.getInt("student_id")
                        + "' onclick=\"return confirm('Delete student?')\">Delete</a></td>");

                out.println("</tr>");
            }

        } catch (SQLException e) {
            throw new IOException("Unable to load students", e);
        }

        out.println("</table>");

        pageFooter(response);
    }

    // ================= DELETE STUDENT =================

    private void deleteStudent(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        String sql = "DELETE FROM students WHERE student_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(request.getParameter("id")));

            ps.executeUpdate();

            redirect(request, response, "/app/students");

        } catch (SQLException | NumberFormatException e) {
            throw new IOException("Unable to delete student", e);
        }
    }

    // ================= ADD SUBJECT =================

    private void addSubject(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        String sql = "INSERT INTO subjects "
                + "(subject_code, subject_name, max_marks) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.getParameter("subject_code"));
            ps.setString(2, request.getParameter("subject_name"));
            ps.setInt(3, Integer.parseInt(
                    request.getParameter("max_marks")));

            ps.executeUpdate();

            redirect(request, response, "/app/subjects");

        } catch (SQLException | NumberFormatException e) {
            throw new IOException("Unable to add subject", e);
        }
    }

    // ================= DISPLAY SUBJECTS =================

    private void showSubjects(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        pageHeader(response, "Subject Management");

        PrintWriter out = response.getWriter();

        out.println("<div class='card'>");
        out.println("<h2>Add Subject</h2>");

        out.println("<form method='post' action='"
                + getServletContext().getContextPath()
                + "/app/subject/add'>");

        out.println("<input name='subject_code' placeholder='Subject Code' required>");

        out.println("<input name='subject_name' placeholder='Subject Name' required>");

        out.println("<input name='max_marks' type='number' min='1' placeholder='Maximum Marks' required>");

        out.println("<button type='submit'>Add Subject</button>");

        out.println("</form>");
        out.println("</div>");

        out.println("<h2>Subject List</h2>");

        out.println("<table>");
        out.println("<tr><th>ID</th><th>Code</th>"
                + "<th>Subject Name</th><th>Maximum Marks</th><th>Action</th></tr>");

        String sql = "SELECT * FROM subjects ORDER BY subject_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                out.println("<tr>");

                out.println("<td>" + rs.getInt("subject_id") + "</td>");

                out.println("<td>" + escape(rs.getString("subject_code")) + "</td>");

                out.println("<td>" + escape(rs.getString("subject_name")) + "</td>");

                out.println("<td>" + rs.getInt("max_marks") + "</td>");

                out.println("<td><a href='"
                        + getServletContext().getContextPath()
                        + "/app/subject/delete?id="
                        + rs.getInt("subject_id")
                        + "' onclick=\"return confirm('Delete subject?')\">Delete</a></td>");

                out.println("</tr>");
            }

        } catch (SQLException e) {
            throw new IOException("Unable to load subjects", e);
        }

        out.println("</table>");

        pageFooter(response);
    }

    // ================= DELETE SUBJECT =================

    private void deleteSubject(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        String sql = "DELETE FROM subjects WHERE subject_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(request.getParameter("id")));

            ps.executeUpdate();

            redirect(request, response, "/app/subjects");

        } catch (SQLException | NumberFormatException e) {
            throw new IOException("Unable to delete subject", e);
        }
    }

    // ================= MARKS ENTRY FORM =================

    private void showMarksForm(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        pageHeader(response, "Student Marks Entry");

        PrintWriter out = response.getWriter();

        out.println("<div class='card'>");

        out.println("<form method='post' action='"
                + getServletContext().getContextPath()
                + "/app/marks/save'>");

        out.println("<label>Select Student</label>");
        out.println("<select name='student_id' required>");
        out.println("<option value=''>Select Student</option>");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT student_id, register_number, student_name FROM students");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                out.println("<option value='" + rs.getInt("student_id") + "'>"
                        + escape(rs.getString("register_number"))
                        + " - "
                        + escape(rs.getString("student_name"))
                        + "</option>");
            }

        } catch (SQLException e) {
            throw new IOException("Unable to load students", e);
        }

        out.println("</select>");

        out.println("<label>Select Subject</label>");
        out.println("<select name='subject_id' required>");
        out.println("<option value=''>Select Subject</option>");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT subject_id, subject_code, subject_name FROM subjects");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                out.println("<option value='" + rs.getInt("subject_id") + "'>"
                        + escape(rs.getString("subject_code"))
                        + " - "
                        + escape(rs.getString("subject_name"))
                        + "</option>");
            }

        } catch (SQLException e) {
            throw new IOException("Unable to load subjects", e);
        }

        out.println("</select>");

        out.println("<label>Marks Obtained</label>");
        out.println("<input type='number' name='marks_obtained' "
                + "min='0' step='0.01' required>");

        out.println("<button type='submit'>Save Marks</button>");

        out.println("</form>");

        out.println("</div>");

        pageFooter(response);
    }

    // ================= SAVE MARKS =================

    private void saveMarks(HttpServletRequest request,
                           HttpServletResponse response)
            throws IOException {

        String checkSql = "SELECT max_marks FROM subjects WHERE subject_id=?";

        try (Connection con = DBConnection.getConnection()) {

            int maxMarks;

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                ps.setInt(1, Integer.parseInt(
                        request.getParameter("subject_id")));

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new IOException("Subject not found");
                    }

                    maxMarks = rs.getInt("max_marks");
                }
            }

            double obtainedMarks = Double.parseDouble(
                    request.getParameter("marks_obtained"));

            if (obtainedMarks < 0 || obtainedMarks > maxMarks) {
                throw new IOException(
                        "Marks must be between 0 and " + maxMarks);
            }

            String sql = "INSERT INTO marks "
                    + "(student_id, subject_id, marks_obtained) "
                    + "VALUES (?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "marks_obtained=VALUES(marks_obtained)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, Integer.parseInt(
                        request.getParameter("student_id")));

                ps.setInt(2, Integer.parseInt(
                        request.getParameter("subject_id")));

                ps.setDouble(3, obtainedMarks);

                ps.executeUpdate();
            }

            redirect(request, response, "/app/results");

        } catch (SQLException | NumberFormatException e) {
            throw new IOException("Unable to save marks", e);
        }
    }

    // ================= DISPLAY RESULTS =================

    private void showResults(HttpServletRequest request,
                             HttpServletResponse response)
            throws IOException {

        pageHeader(response, "Student Results");

        PrintWriter out = response.getWriter();

        out.println("<div class='card'>");

        out.println("<form method='get' action='"
                + getServletContext().getContextPath()
                + "/app/results'>");

        out.println("<input name='register_number' "
                + "placeholder='Enter Register Number' required>");

        out.println("<button type='submit'>Search Result</button>");

        out.println("</form>");
        out.println("</div>");

        String registerNumber = request.getParameter("register_number");

        if (registerNumber != null && !registerNumber.trim().isEmpty()) {

            String sql = "SELECT s.student_name, s.register_number, "
                    + "s.course, s.semester, sub.subject_name, "
                    + "sub.max_marks, m.marks_obtained "
                    + "FROM students s "
                    + "JOIN marks m ON s.student_id=m.student_id "
                    + "JOIN subjects sub ON m.subject_id=sub.subject_id "
                    + "WHERE s.register_number=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, registerNumber);

                try (ResultSet rs = ps.executeQuery()) {

                    double totalObtained = 0;
                    double totalMaximum = 0;
                    boolean found = false;

                    out.println("<div class='card'>");
                    out.println("<h2>Result Details</h2>");

                    out.println("<table>");
                    out.println("<tr><th>Student</th><th>Register Number</th>"
                            + "<th>Course</th><th>Semester</th></tr>");

                    out.println("<tr>");
                    out.println("<td>");

                    // Student details are shown on the first result row.
                    out.println("</td>");
                    out.println("</tr>");

                    while (rs.next()) {

                        if (!found) {

                            out.println("<tr>");
                            out.println("<td>" + escape(rs.getString("student_name")) + "</td>");
                            out.println("<td>" + escape(rs.getString("register_number")) + "</td>");
                            out.println("<td>" + escape(rs.getString("course")) + "</td>");
                            out.println("<td>" + rs.getInt("semester") + "</td>");
                            out.println("</tr>");

                            out.println("</table>");

                            out.println("<h3>Subject-wise Marks</h3>");
                            out.println("<table>");
                            out.println("<tr><th>Subject</th><th>Maximum Marks</th>"
                                    + "<th>Marks Obtained</th></tr>");

                            found = true;
                        }

                        double obtained = rs.getDouble("marks_obtained");
                        double maximum = rs.getDouble("max_marks");

                        totalObtained += obtained;
                        totalMaximum += maximum;

                        out.println("<tr>");
                        out.println("<td>" + escape(rs.getString("subject_name")) + "</td>");
                        out.println("<td>" + maximum + "</td>");
                        out.println("<td>" + obtained + "</td>");
                        out.println("</tr>");
                    }

                    out.println("</table>");

                    if (found) {

                        double percentage = totalMaximum > 0
                                ? (totalObtained / totalMaximum) * 100
                                : 0;

                        String grade = calculateGrade(percentage);

                        out.println("<h3>Total Marks: "
                                + totalObtained + " / " + totalMaximum + "</h3>");

                        out.println("<h3>Percentage: "
                                + String.format("%.2f", percentage) + "%</h3>");

                        out.println("<h3>Grade: " + grade + "</h3>");

                        out.println("<h3>Result: "
                                + (percentage >= 35 ? "PASS" : "FAIL")
                                + "</h3>");

                    } else {

                        out.println("<p>No marks found for this register number.</p>");
                    }

                    out.println("</div>");
                }

            } catch (SQLException e) {
                throw new IOException("Unable to display results", e);
            }
        }

        pageFooter(response);
    }

    // ================= GRADE CALCULATION =================

    private String calculateGrade(double percentage) {

        if (percentage >= 90) {
            return "A+";
        } else if (percentage >= 80) {
            return "A";
        } else if (percentage >= 70) {
            return "B+";
        } else if (percentage >= 60) {
            return "B";
        } else if (percentage >= 50) {
            return "C";
        } else if (percentage >= 35) {
            return "D";
        } else {
            return "F";
        }
    }

    // ================= HTML ESCAPING =================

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

    // ================= REDIRECT =================

    private void redirect(HttpServletRequest request,
                          HttpServletResponse response,
                          String path)
            throws IOException {

        response.sendRedirect(request.getContextPath() + path);
    }
}
