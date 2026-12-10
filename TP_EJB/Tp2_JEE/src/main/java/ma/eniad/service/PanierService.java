package ma.eniad.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;
import ma.eniad.model.LignePanier;
import ma.eniad.model.Produit;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Stateful
@StatefulTimeout(value = 20, unit = TimeUnit.MINUTES)   // bonus : un panier inactif expire
public class PanierService implements Serializable {
    private static final long serialVersionUID = 1L;

    @EJB
    private CatalogueService catalogue;

    @EJB
    private VenteService venteService;

    // produitId -> quantité : c'est l'ÉTAT conservé entre les requêtes
    private final Map<Long, Integer> quantites = new LinkedHashMap<>();

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être strictement positive.");
        }
        if (catalogue.trouver(produitId).isEmpty()) {
            throw new RegleMetierException("Produit introuvable : " + produitId);
        }
        quantites.merge(produitId, quantite, Integer::sum);
    }

    public void retirer(long produitId) {
        quantites.remove(produitId);
    }

    public List<LignePanier> getLignes() {
        List<LignePanier> lignes = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : quantites.entrySet()) {
            Optional<Produit> p = catalogue.trouver(e.getKey());
            if (p.isPresent()) {
                lignes.add(new LignePanier(p.get(), e.getValue()));
            }
        }
        return lignes;
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LignePanier l : getLignes()) {
            total = total.add(l.getSousTotal());
        }
        return total;
    }

    /** Vend toutes les lignes en UNE seule transaction, puis détruit le panier. */
    @Remove(retainIfException = true)
    public void commander() {
        if (quantites.isEmpty()) {
            throw new RegleMetierException("Le panier est vide.");
        }
        for (Map.Entry<Long, Integer> e : quantites.entrySet()) {
            venteService.vendre(e.getKey(), e.getValue());
        }
    }
}