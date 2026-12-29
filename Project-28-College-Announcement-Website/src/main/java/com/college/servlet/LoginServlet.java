package com.college.servlet;

import com.college.dao.AdminDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");

        String password = request.getParameter("password");

        try {

            AdminDAO dao = new AdminDAO();

            boolean result = dao.login(username, password);

            if (result) {

                request.getSession(true)
                       .setAttribute("adminUser", username);

                response.sendRedirect(
                    request.getContextPath() + "/admin/dashboard"
                );

            } else {

                request.setAttribute(
                    "error",
                    "Invalid username or password"
                );

                request.getRequestDispatcher(
                    "/login.jsp"
                ).forward(request, response);
            }

        } catch (Exception e) {

            throw new ServletException(e);
        }
    }
}