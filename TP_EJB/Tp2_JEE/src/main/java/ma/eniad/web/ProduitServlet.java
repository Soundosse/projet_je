package ma.eniad.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import ma.eniad.model.Produit;
import ma.eniad.service.CatalogueService;
import ma.eniad.service.RegleMetierException;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final String LISTE = "/WEB-INF/views/produits/list.jsp";
    private static final String FORM = "/WEB-INF/views/produits/form.jsp";

    @EJB
    private CatalogueService catalogue;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("new".equals(action)) {
            req.getRequestDispatcher(FORM).forward(req, resp);

        } else if ("edit".equals(action)) {
            Long id = lireId(req.getParameter("id"));
            Optional<Produit> p = (id == null) ? Optional.empty() : catalogue.trouver(id);
            if (p.isEmpty()) {
                resp.sendError(404);
                return;
            }
            req.setAttribute("produit", p.get());
            req.getRequestDispatcher(FORM).forward(req, resp);

        } else {
            req.setAttribute("produits",
                    catalogue.lister(req.getParameter("q"), req.getParameter("tri")));
            req.getRequestDispatcher(LISTE).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        // ----- Suppression -----
        if ("delete".equals(action)) {
            Long id = lireId(req.getParameter("id"));
            try {
                if (id != null) {
                    catalogue.supprimer(id);
                    session.setAttribute("flash", "Produit supprimé.");
                }
            } catch (RegleMetierException e) {
                session.setAttribute("flashErreur", e.getMessage());
            }
            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        // ----- Création / modification : lecture des champs -----
        String nom = lire(req, "nom");
        String description = lire(req, "description");
        String prixTxt = lire(req, "prix");
        String stockTxt = lire(req, "stock");

        // ----- Validation -----
        Map<String, String> erreurs = new HashMap<>();

        if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom", "Le nom est obligatoire (2 à 50 caractères).");
        }

        BigDecimal prix = null;
        if (prixTxt.isEmpty()) {
            erreurs.put("prix", "Le prix est obligatoire.");
        } else {
            try {
                prix = new BigDecimal(prixTxt.replace(',', '.'));
                if (prix.signum() <= 0) {
                    erreurs.put("prix", "Le prix doit être strictement positif.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("prix", "Le prix doit être un nombre.");
            }
        }

        int stock = 0;   // vide = 0
        if (!stockTxt.isEmpty()) {
            try {
                stock = Integer.parseInt(stockTxt);
                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être supérieur ou égal à 0.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("stock", "Le stock doit être un nombre entier.");
            }
        }

        if (description.length() > 255) {
            erreurs.put("description", "La description est limitée à 255 caractères.");
        }

        Produit p = new Produit();
        p.setId(lireId(req.getParameter("id")));
        p.setNom(nom);
        p.setDescription(description);
        p.setPrix(prix);
        p.setStock(stock);

        // ----- Erreurs : on ré-affiche le formulaire (forward) -----
        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", p);
            req.getRequestDispatcher(FORM).forward(req, resp);
            return;
        }

        // ----- OK : on enregistre puis redirect (pattern PRG) -----
        catalogue.enregistrer(p);
        session.setAttribute("flash", "Produit « " + nom + " » enregistré.");
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    private String lire(HttpServletRequest req, String nom) {
        String v = req.getParameter(nom);
        return (v == null) ? "" : v.trim();
    }

    private Long lireId(String texte) {
        try {
            return Long.valueOf(texte);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
