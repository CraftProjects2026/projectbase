package com.college.servlet;

import com.college.dao.AnnouncementDAO;
import com.college.model.Announcement;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;

import java.io.IOException;
import java.sql.Date;

@WebServlet(urlPatterns = {
    "/admin/add",
    "/admin/update",
    "/admin/delete"
})
public class AnnouncementServlet extends HttpServlet {

    private final AnnouncementDAO dao =
        new AnnouncementDAO();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {

            request.setCharacterEncoding("UTF-8");

            String path = request.getServletPath();

            if (path.equals("/admin/delete")) {

                int id = Integer.parseInt(
                    request.getParameter("id")
                );

                dao.deleteAnnouncement(id);

            } else {

                Announcement a = new Announcement();

                a.setTitle(request.getParameter("title").trim());

                a.setDescription(
                    request.getParameter("description").trim()
                );

                a.setCategory(request.getParameter("category"));

                a.setPostedBy(
                    (String) request.getSession()
                    .getAttribute("adminUser")
                );

                String expiry =
                    request.getParameter("expiryDate");

                if (expiry == null || expiry.isBlank()) {
                    a.setExpiryDate(null);
                } else {
                    a.setExpiryDate(Date.valueOf(expiry));
                }

                if (a.getTitle().isBlank() ||
                    a.getDescription().isBlank()) {

                    response.sendError(
                        400,
                        "Title and description are required"
                    );

                    return;
                }

                if (path.equals("/admin/update")) {

                    int id = Integer.parseInt(
                        request.getParameter("id")
                    );

                    a.setId(id);

                    dao.updateAnnouncement(a);

                } else {

                    dao.addAnnouncement(a);
                }
            }

            response.sendRedirect(
                request.getContextPath() +
                "/admin/dashboard"
            );

        } catch (Exception e) {

            throw new ServletException(e);
        }
    }
}