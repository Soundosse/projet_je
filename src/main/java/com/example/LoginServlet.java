
package com.example;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    // GET : afficher le formulaire de connexion
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        req.getRequestDispatcher("/WEB-INF/views/login.jsp")
                .forward(req, resp);
    }

    // POST : traiter la connexion
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        // Vérifier les identifiants
        if ("admin".equals(username) &&
                "password".equals(password)) {

            // Créer la session
            HttpSession session = req.getSession();

            session.setAttribute("user", username);

            // Durée de session : 30 minutes
            session.setMaxInactiveInterval(30 * 60);

            // Redirection vers dashboard
            resp.sendRedirect(
                    req.getContextPath() + "/dashboard"
            );

        } else {

            // Identifiants incorrects
            req.setAttribute(
                    "erreur",
                    "Nom d'utilisateur ou mot de passe incorrect."
            );

            // Conserver le login saisi
            req.setAttribute("username", username);

            // Réafficher le formulaire
            req.getRequestDispatcher(
                    "/WEB-INF/views/login.jsp"
            ).forward(req, resp);
        }
    }
}
