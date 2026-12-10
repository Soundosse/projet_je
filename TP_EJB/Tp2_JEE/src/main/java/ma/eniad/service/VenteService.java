package ma.eniad.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.model.Produit;

@Stateless
public class VenteService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    // Pas de commit ni rollback : le conteneur gère la transaction (REQUIRED par défaut)
    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être positive.");
        }
        Produit p = produitDao.trouverParId(produitId)
                .orElseThrow(() -> new RegleMetierException("Produit introuvable."));

        boolean ok = produitDao.diminuerStock(produitId, quantite);
        if (!ok) {
            throw new StockInsuffisantException("Stock insuffisant pour « " + p.getNom() + " ».");
        }
        venteDao.enregistrer(produitId, quantite);
    }
}
