package com.notice;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet(urlPatterns = {
    "/notices",
    "/notice-form",
    "/notice-save",
    "/notice-delete"
})
public class NoticeServlet extends HttpServlet {

    private boolean checkLogin(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("adminUsername") == null) {

            response.sendRedirect(
                request.getContextPath() + "/index.html"
            );

            return false;
        }

        return true;
    }

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        if (!checkLogin(request, response)) {
            return;
        }

        String path = request.getServletPath();

        if (path.equals("/notice-form")) {
            showForm(request, response);
        }

        else if (path.equals("/notice-delete")) {
            deleteNotice(request, response);
        }

        else {
            listNotices(request, response);
        }
    }

    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        if (!checkLogin(request, response)) {
            return;
        }

        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String category = request.getParameter("categoryId");
        String expiry = request.getParameter("expiryDate");

        if (title == null || title.isBlank() ||
            description == null || description.isBlank()) {

            response.sendError(400, "Title and description are required.");
            return;
        }

        String sql =
            "INSERT INTO notices(title,description,category_id,expiry_date) " +
            "VALUES(?,?,?,?)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, title.trim());
            ps.setString(2, description.trim());
            ps.setInt(3, Integer.parseInt(category));

            if (expiry == null || expiry.isBlank()) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(expiry));
            }

            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/notices"
            );

        } catch (SQLException | IllegalArgumentException e) {

            throw new ServletException("Unable to save notice.", e);
        }
    }

    private void showForm(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (
            PrintWriter out = response.getWriter();
            Connection con = DBConnection.getConnection()
        ) {

            out.println("<html><head>");
            out.println("<title>Add Notice</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<header><h1>College Notice Board</h1>");
            out.println("<nav><a href='admin'>Dashboard</a>");
            out.println("<a href='notices'>Manage Notices</a>");
            out.println("<a href='logout'>Logout</a></nav></header>");

            out.println("<main class='container'>");
            out.println("<section class='card'>");
            out.println("<h2>Publish New Notice</h2>");

         out.println("<form action='notice-save' method='post'>");

            out.println("<label>Notice Title</label>");
            out.println("<input type='text' name='title' required>");

            out.println("<label>Description</label>");
            out.println("<textarea name='description' required></textarea>");

            out.println("<label>Category</label>");
            out.println("<select name='categoryId' required>");

            String sql =
                "SELECT * FROM categories ORDER BY category_name";

            try (
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
            ) {

                while (rs.next()) {

                    out.println(
                        "<option value='" +
                        rs.getInt("category_id") +
                        "'>" +
                        HtmlUtil.escape(rs.getString("category_name")) +
                        "</option>"
                    );
                }
            }

            out.println("</select>");

            out.println("<label>Expiry Date</label>");
            out.println("<input type='date' name='expiryDate'>");

            out.println("<button type='submit'>Publish Notice</button>");

            out.println("</form>");
            out.println("</section></main></body></html>");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

    private void listNotices(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String search = request.getParameter("q");

        String sql =
            "SELECT n.*, c.category_name " +
            "FROM notices n LEFT JOIN categories c " +
            "ON n.category_id=c.category_id " +
            "WHERE (? IS NULL OR n.title LIKE ? OR n.description LIKE ?) " +
            "ORDER BY n.published_date DESC";

        try (
            PrintWriter out = response.getWriter();
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            String term =
                (search == null || search.isBlank())
                ? null : "%" + search.trim() + "%";

            ps.setString(1, term);
            ps.setString(2, term);
            ps.setString(3, term);

            out.println("<html><head>");
            out.println("<title>Manage Notices</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<header><h1>College Notice Board</h1>");
            out.println("<nav><a href='admin'>Dashboard</a>");
            out.println("<a href='notice-form'>Add Notice</a>");
            out.println("<a href='logout'>Logout</a></nav></header>");

            out.println("<main class='container'>");
            out.println("<section class='card'>");

            out.println("<h2>Manage Notices</h2>");

            out.println("<form class='search' method='get' action='notices'>");
            out.println("<input name='q' placeholder='Search notices' value='" +
                HtmlUtil.escape(search) + "'>");
            out.println("<button>Search</button></form>");

            out.println("<div class='table-wrap'><table>");
            out.println("<tr><th>Title</th><th>Category</th>");
            out.println("<th>Published Date</th><th>Action</th></tr>");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    out.println("<tr>");

                    out.println("<td>" +
                        HtmlUtil.escape(rs.getString("title")) +
                        "<br>" +
                        HtmlUtil.escape(rs.getString("description")) +
                        "</td>");

                    out.println("<td>" +
                        HtmlUtil.escape(rs.getString("category_name")) +
                        "</td>");

                    out.println("<td>" +
                        rs.getTimestamp("published_date") +
                        "</td>");

                    out.println("<td><a class='danger' href='notice-delete?id=" +
                        rs.getInt("notice_id") +
                        "' onclick=\"return confirm('Delete this notice?')\">Delete</a></td>");

                    out.println("</tr>");
                }
            }

            out.println("</table></div>");
            out.println("</section></main></body></html>");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

    private void deleteNotice(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        String id = request.getParameter("id");

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM notices WHERE notice_id=?"
            )
        ) {

            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/notices"
            );

        } catch (SQLException | NumberFormatException e) {

            throw new ServletException(e);
        }
    }
}