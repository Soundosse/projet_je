
package com.example;

import com.example.dao.ProduitDao;
import com.example.exception.ContrainteException;
import com.example.model.Produit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDao dao;

    @Override
    public void init() {
        dao = (ProduitDao) getServletContext()
                .getAttribute("produitDao");
    }

    private void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    private void redirigerListe(HttpServletRequest req,
                                HttpServletResponse resp)
            throws IOException {

        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("ajouter".equals(action)) {
            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);
            return;
        }

        if ("modifier".equals(action)) {
            try {
                long id = Long.parseLong(req.getParameter("id"));

                Produit produit = dao.trouverParId(id).orElse(null);

                if (produit == null) {
                    flash(req, "Produit introuvable.");
                    redirigerListe(req, resp);
                    return;
                }

                req.setAttribute("produit", produit);
                req.getRequestDispatcher(
                        "/WEB-INF/views/produits/form.jsp"
                ).forward(req, resp);
                return;

            } catch (NumberFormatException e) {
                flash(req, "Identifiant invalide.");
                redirigerListe(req, resp);
                return;
            }
        }

        String recherche = req.getParameter("q");
        String tri = req.getParameter("tri");

        List<Produit> produits = dao.rechercher(recherche, tri);

        req.setAttribute("produits", produits);
        req.setAttribute("q", recherche == null ? "" : recherche);
        req.setAttribute("tri", tri == null ? "nom" : tri);

        req.getRequestDispatcher(
                "/WEB-INF/views/produits/list.jsp"
        ).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        try {

            if ("supprimer".equals(action)) {

                long id = Long.parseLong(req.getParameter("id"));
                dao.supprimer(id);
                flash(req, "Produit supprimé avec succès.");

            } else if ("enregistrer".equals(action)) {

                String nom = req.getParameter("nom");
                String description = req.getParameter("description");
                BigDecimal prix = new BigDecimal(req.getParameter("prix"));
                int stock = Integer.parseInt(req.getParameter("stock"));

                if (nom == null || nom.trim().isEmpty()
                        || prix.compareTo(BigDecimal.ZERO) <= 0
                        || stock < 0) {
                    throw new IllegalArgumentException(
                            "Vérifiez les informations du produit."
                    );
                }

                String idParam = req.getParameter("id");

                Produit produit = new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5);
                produit.setNom(nom.trim());
                produit.setDescription(description);
                produit.setPrix(prix);
                produit.setStock(stock);

                if (idParam == null || idParam.isBlank()) {
                    dao.creer(produit);
                    flash(req, "Produit ajouté avec succès. ID : "
                            + produit.getId());
                } else {
                    produit.setId(Long.parseLong(idParam));
                    dao.modifier(produit);
                    flash(req, "Produit modifié avec succès.");
                }
            }

        } catch (ContrainteException e) {
            flash(req, e.getMessage());

        } catch (IllegalArgumentException e) {
            flash(req, "Données invalides : vérifiez les champs.");

        }

        redirigerListe(req, resp);
    }
}
