
package com.example;

import com.example.dao.VenteDao;
import com.example.exception.StockInsuffisantException;
import com.example.exception.DonneesException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao dao;

    @Override
    public void init() {
        dao = (VenteDao) getServletContext()
                .getAttribute("venteDao");
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws IOException {

        req.setCharacterEncoding("UTF-8");

        try {

            long produitId =
                    Long.parseLong(req.getParameter("produitId"));

            int quantite =
                    Integer.parseInt(req.getParameter("quantite"));

            if (quantite <= 0) {
                throw new IllegalArgumentException();
            }

            dao.vendre(produitId, quantite);

            req.getSession().setAttribute(
                    "flash",
                    "Vente enregistrée avec succès."
            );

        } catch (StockInsuffisantException e) {

            req.getSession().setAttribute(
                    "flash",
                    "Stock insuffisant : vente impossible."
            );

        } catch (IllegalArgumentException e) {

            req.getSession().setAttribute(
                    "flash",
                    "Quantité ou identifiant invalide."
            );

        } catch (DonneesException e) {
            throw e;
        }

        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
