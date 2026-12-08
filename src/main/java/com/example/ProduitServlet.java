
package com.example;

import com.example.model.Produit;
import com.example.model.ProduitDAO;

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

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDAO dao;

    // Initialisation du DAO
    @Override
    public void init() {

        dao = (ProduitDAO) getServletContext()
                .getAttribute("produitDAO");

        if (dao == null) {
            throw new IllegalStateException(
                    "ProduitDAO non initialisé"
            );
        }
    }

    // GET : afficher, ajouter ou modifier
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        // Afficher le formulaire d'ajout
        if ("new".equals(action)) {

            req.setAttribute("produit", new Produit());

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

            return;
        }

        // Afficher le formulaire de modification
        if ("edit".equals(action)) {

            Long id = parseId(req.getParameter("id"));

            if (id == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            Produit produit = dao.findById(id);

            if (produit == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            req.setAttribute("produit", produit);

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

            return;
        }

        // Afficher la liste des produits
        String q = req.getParameter("q");

        if (q != null && !q.trim().isEmpty()) {
            req.setAttribute("produits", dao.searchByName(q));
            req.setAttribute("q", q);
        } else {
            req.setAttribute("produits", dao.findAll());
        }

        // Récupérer le message flash et le supprimer
        HttpSession session = req.getSession(false);

        if (session != null) {

            Object flash = session.getAttribute("flash");

            if (flash != null) {

                req.setAttribute("flash", flash);

                session.removeAttribute("flash");
            }
        }

        req.getRequestDispatcher(
                "/WEB-INF/views/produits/list.jsp"
        ).forward(req, resp);
    }

    // POST : ajouter, modifier ou supprimer
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        // SUPPRESSION
        if ("delete".equals(action)) {

            Long id = parseId(req.getParameter("id"));

            if (id == null || dao.findById(id) == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            dao.delete(id);

            req.getSession().setAttribute(
                    "flash",
                    "Produit supprimé avec succès."
            );

            resp.sendRedirect(
                    req.getContextPath() + "/produits"
            );

            return;
        }

        // Récupérer les données du formulaire
        String idStr = req.getParameter("id");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");
        String prixStr = req.getParameter("prix");
        String stockStr = req.getParameter("stock");

        // Préparer le produit
        Produit produit = new Produit();

        produit.setNom(nom);
        produit.setDescription(description);

        Map<String, String> erreurs = new HashMap<>();

        // Vérifier l'identifiant
        Long id = null;

        if (idStr != null && !idStr.trim().isEmpty()) {

            id = parseId(idStr);

            if (id == null || dao.findById(id) == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            produit.setId(id);
        }

        // VALIDATION DU NOM
        if (nom == null || nom.trim().isEmpty()) {

            erreurs.put("nom", "Le nom est obligatoire.");

        } else if (nom.trim().length() < 2 ||
                nom.trim().length() > 50) {

            erreurs.put(
                    "nom",
                    "Le nom doit contenir entre 2 et 50 caractères."
            );
        }

        // VALIDATION DESCRIPTION
        if (description != null && description.length() > 255) {

            erreurs.put(
                    "description",
                    "La description ne doit pas dépasser 255 caractères."
            );
        }

        // VALIDATION PRIX
        BigDecimal prix = null;

        try {

            if (prixStr == null || prixStr.trim().isEmpty()) {
                throw new NumberFormatException();
            }

            prix = new BigDecimal(prixStr.trim());

            if (prix.compareTo(BigDecimal.ZERO) <= 0) {

                erreurs.put(
                        "prix",
                        "Le prix doit être strictement positif."
                );
            } else {
                produit.setPrix(prix);
            }

        } catch (NumberFormatException e) {

            erreurs.put(
                    "prix",
                    "Veuillez saisir un prix décimal valide."
            );
        }

        // VALIDATION STOCK
        int stock = 0;

        try {

            if (stockStr != null && !stockStr.trim().isEmpty()) {

                stock = Integer.parseInt(stockStr.trim());
            }

            if (stock < 0) {

                erreurs.put(
                        "stock",
                        "Le stock doit être supérieur ou égal à 0."
                );
            } else {
                produit.setStock(stock);
            }

        } catch (NumberFormatException e) {

            erreurs.put(
                    "stock",
                    "Le stock doit être un entier valide."
            );
        }

        // S'il existe des erreurs
        if (!erreurs.isEmpty()) {

            req.setAttribute("erreurs", erreurs);

            req.setAttribute("produit", produit);

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

            return;
        }

        // Ajouter ou modifier
        dao.save(produit);

        // Message flash
        String message;

        if (id == null) {

            message = "Produit " + nom + " ajouté avec succès.";

        } else {

            message = "Produit " + nom + " modifié avec succès.";
        }

        req.getSession().setAttribute("flash", message);

        // Pattern PRG
        resp.sendRedirect(
                req.getContextPath() + "/produits"
        );
    }

    // Conversion sécurisée de l'identifiant
    private Long parseId(String value) {

        try {

            if (value == null || value.trim().isEmpty()) {
                return null;
            }

            long id = Long.parseLong(value);

            if (id <= 0) {
                return null;
            }

            return id;

        } catch (NumberFormatException e) {

            return null;
        }
    }
}
