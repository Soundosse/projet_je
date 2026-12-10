package ma.eniad.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import ma.eniad.app.service.PanierService;
import ma.eniad.app.service.RegleMetierException;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PanierService panier = obtenirPanier(req);
        req.setAttribute("lignes", panier.getLignes());
        req.setAttribute("total", panier.getTotal());
        req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        PanierService panier = obtenirPanier(req);

        try {
            if ("ajouter".equals(action)) {
                long id = Long.parseLong(req.getParameter("produitId"));
                int quantite = Integer.parseInt(req.getParameter("quantite"));
                panier.ajouter(id, quantite);
                session.setAttribute("flash", "Produit ajouté au panier.");

            } else if ("retirer".equals(action)) {
                panier.retirer(Long.parseLong(req.getParameter("produitId")));
                session.setAttribute("flash", "Produit retiré du panier.");

            } else if ("commander".equals(action)) {
                panier.commander();
                session.removeAttribute("panier");   // le bean @Remove est détruit
                session.setAttribute("flash", "Commande validée.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashErreur", "Valeurs invalides.");
        } catch (RegleMetierException e) {
            session.setAttribute("flashErreur", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/panier");   // PRG
    }

    // Recherche JNDI une seule fois par utilisateur, puis rangé dans la session HTTP
    private PanierService obtenirPanier(HttpServletRequest req) throws ServletException {
        HttpSession session = req.getSession();
        PanierService panier = (PanierService) session.getAttribute("panier");
        if (panier == null) {
            try {
                panier = (PanierService) new InitialContext().lookup("java:module/PanierService");
            } catch (NamingException e) {
                throw new ServletException("Impossible de créer le panier", e);
            }
            session.setAttribute("panier", panier);
        }
        return panier;
    }
}
