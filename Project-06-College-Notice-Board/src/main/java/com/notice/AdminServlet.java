package com.notice;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("adminUsername") == null) {

            response.sendRedirect(
                request.getContextPath() + "/index.html"
            );

            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (
            PrintWriter out = response.getWriter();
            Connection con = DBConnection.getConnection()
        ) {

            int count = 0;

            try (
                PreparedStatement ps =
                    con.prepareStatement("SELECT COUNT(*) FROM notices");
                ResultSet rs = ps.executeQuery()
            ) {

                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }

            out.println("<!DOCTYPE html>");
            out.println("<html><head>");
            out.println("<title>Admin Dashboard</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<header>");
            out.println("<h1>College Notice Board</h1>");
            out.println("<nav>");
            out.println("<a href='admin'>Dashboard</a>");
            out.println("<a href='notices'>Manage Notices</a>");
            out.println("<a href='notice-form'>Add Notice</a>");
            out.println("<a href='logout'>Logout</a>");
            out.println("</nav></header>");

            out.println("<main class='container'>");
            out.println("<section class='card'>");

            out.println("<h2>Welcome, " +
                HtmlUtil.escape(
                    (String) session.getAttribute("adminUsername")
                ) +
                "</h2>");

            out.println("<h3>Total Published Notices: " +
                count + "</h3>");

            out.println("<a class='button' href='notice-form'>");
            out.println("Publish New Notice</a>");

            out.println("</section></main>");

            out.println("</body></html>");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}