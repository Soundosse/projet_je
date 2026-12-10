package ma.eniad.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.eniad.service.PanierService;
import ma.eniad.service.RegleMetierException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.io.IOException;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private static final String CLE = "panier";

    // Obtenu par JNDI une seule fois par utilisateur, puis gardé dans la session HTTP
    private PanierService panier(HttpSession session) throws ServletException {
        PanierService panier = (PanierService) session.getAttribute(CLE);
        if (panier == null) {
            try {
                panier = (PanierService) new InitialContext().lookup("java:module/PanierService");
            } catch (NamingException e) {
                throw new ServletException("Impossible de créer le panier", e);
            }
            session.setAttribute(CLE, panier);
        }
        return panier;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PanierService panier = panier(req.getSession());
        req.setAttribute("lignes", panier.getLignes());
        req.setAttribute("total", panier.getTotal());
        req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        PanierService panier = panier(session);
        String action = val(req.getParameter("action"));
        String message = null;

        try {
            switch (action) {
                case "ajouter": {
                    panier.ajouter(Long.parseLong(val(req.getParameter("produitId"))),
                                   Integer.parseInt(val(req.getParameter("quantite"))));
                    message = "Produit ajouté au panier.";
                    break;
                }
                case "retirer": {
                    panier.retirer(Long.parseLong(val(req.getParameter("produitId"))));
                    message = "Produit retiré du panier.";
                    break;
                }
                case "commander": {
                    panier.commander();
                    session.removeAttribute(CLE);      // le bean @Remove est détruit
                    message = "Commande validée.";
                    break;
                }
                default:
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
            }
        } catch (NumberFormatException e) {
            message = "Valeur invalide.";
        } catch (RegleMetierException e) {
            message = e.getMessage();                  // le panier est conservé
        }

        session.setAttribute("flash", message);
        resp.sendRedirect(req.getContextPath() + "/panier");   // PRG
    }

    private String val(String s) {
        return (s == null) ? "" : s.trim();
    }
}