
package com.example;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        // Récupérer la session existante
        HttpSession session = req.getSession(false);

        // Récupérer le nom de l'utilisateur
        String user = (String) session.getAttribute("user");

        // Envoyer le nom à la JSP
        req.setAttribute("user", user);

        // Afficher le dashboard
        req.getRequestDispatcher(
                "/WEB-INF/views/dashboard.jsp"
        ).forward(req, resp);
    }
}
