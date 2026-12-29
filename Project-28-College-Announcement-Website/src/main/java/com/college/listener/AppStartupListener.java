package com.college.listener;

import com.college.dao.AdminDAO;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppStartupListener
        implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {

        try {

            AdminDAO dao = new AdminDAO();

            dao.createDefaultAdminIfMissing();

            System.out.println("Admin initialized successfully");

        } catch (Exception e) {

            event.getServletContext().log(
                "Admin initialization failed", e
            );
        }
    }
}