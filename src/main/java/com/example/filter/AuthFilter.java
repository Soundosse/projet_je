
package com.example.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {
        "/dashboard",
        "/produits",
        "/ventes",
        "/produits/*"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;

        HttpServletResponse resp = (HttpServletResponse) response;

        // Récupérer la session existante
        HttpSession session = req.getSession(false);

        // Vérifier si l'utilisateur est connecté
        boolean authentifie = session != null &&
                session.getAttribute("user") != null;

        if (authentifie) {

            // Autoriser l'accès
            chain.doFilter(request, response);

        } else {

            // Rediriger vers login
            resp.sendRedirect(
                    req.getContextPath() + "/login"
            );
        }
    }
}
