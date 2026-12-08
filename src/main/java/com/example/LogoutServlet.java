
package com.example;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws IOException {

        // Récupérer la session sans en créer une nouvelle
        HttpSession session = req.getSession(false);

        // Détruire la session
        if (session != null) {
            session.invalidate();
        }

        // Retourner vers la page login
        resp.sendRedirect(
                req.getContextPath() + "/login"
        );
    }
}
