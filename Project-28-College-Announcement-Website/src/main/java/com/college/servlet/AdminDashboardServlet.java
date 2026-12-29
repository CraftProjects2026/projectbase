package com.college.servlet;

import com.college.dao.AnnouncementDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;

import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {

            AnnouncementDAO dao = new AnnouncementDAO();

            request.setAttribute(
                "announcements",
                dao.getAllAnnouncements()
            );

            request.getRequestDispatcher(
                "/admin/dashboard.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            throw new ServletException(e);
        }
    }
}