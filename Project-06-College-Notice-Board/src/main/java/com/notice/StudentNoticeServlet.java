package com.notice;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/public-notices")
public class StudentNoticeServlet extends HttpServlet {

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String search = request.getParameter("q");

        String sql =
            "SELECT n.*, c.category_name " +
            "FROM notices n LEFT JOIN categories c " +
            "ON n.category_id=c.category_id " +
            "WHERE n.status='ACTIVE' " +
            "AND (n.expiry_date IS NULL OR n.expiry_date>=CURDATE()) " +
            "AND (? IS NULL OR n.title LIKE ? OR n.description LIKE ?) " +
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
            out.println("<title>Student Notice Board</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<header><h1>College Notice Board</h1>");
            out.println("<nav><a href='index.html'>Admin Login</a></nav>");
            out.println("</header>");

            out.println("<main class='container'>");
            out.println("<section class='card'>");
            out.println("<h2>Latest College Notices</h2>");

            out.println("<form class='search' method='get' action='public-notices'>");
            out.println("<input name='q' placeholder='Search notices' value='" +
                HtmlUtil.escape(search) + "'>");
            out.println("<button>Search</button></form>");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    out.println("<article class='notice'>");

                    out.println("<span class='badge'>" +
                        HtmlUtil.escape(rs.getString("category_name")) +
                        "</span>");

                    out.println("<h3>" +
                        HtmlUtil.escape(rs.getString("title")) +
                        "</h3>");

                    out.println("<p>" +
                        HtmlUtil.escape(rs.getString("description")) +
                        "</p>");

                    out.println("<small>Published: " +
                        rs.getTimestamp("published_date") +
                        " | Expiry: " +
                        rs.getDate("expiry_date") +
                        "</small>");

                    out.println("</article>");
                }
            }

            out.println("</section></main></body></html>");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}