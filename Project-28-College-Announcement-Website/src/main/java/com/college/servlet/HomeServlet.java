package com.college.servlet;

import com.college.dao.AnnouncementDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;

import java.io.IOException;

@WebServlet("/")
public class HomeServlet extends HttpServlet {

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
                "/index.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            throw new ServletException(e);
        }
    }
}