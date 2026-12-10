package ma.eniad.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import ma.eniad.app.service.RegleMetierException;
import ma.eniad.app.service.VenteService;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    @EJB
    private VenteService venteService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();

        try {
            long produitId = Long.parseLong(req.getParameter("produitId"));
            int quantite = Integer.parseInt(req.getParameter("quantite"));
            venteService.vendre(produitId, quantite);
            session.setAttribute("flash", "Vente enregistrée.");
        } catch (NumberFormatException e) {
            session.setAttribute("flashErreur", "Quantité invalide.");
        } catch (RegleMetierException e) {      // inclut StockInsuffisantException
            session.setAttribute("flashErreur", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
