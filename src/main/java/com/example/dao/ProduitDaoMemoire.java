
package com.example.dao;

import com.example.model.Produit;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong compteur = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit("Laptop", "Dell XPS 13", 9500.00, 5));
        creer(new Produit("Souris", "Logitech MX Master", 650.00, 20));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, "nom");
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        List<Produit> resultat = new ArrayList<>(produits.values());

        if (motCle != null && !motCle.trim().isEmpty()) {
            String recherche = motCle.toLowerCase();

            resultat = resultat.stream()
                    .filter(p -> p.getNom().toLowerCase().contains(recherche)
                            || (p.getDescription() != null
                            && p.getDescription().toLowerCase().contains(recherche)))
                    .collect(Collectors.toList());
        }

        Comparator<Produit> comparateur;

        switch (tri == null ? "nom" : tri) {
            case "prix":
                comparateur = Comparator.comparing(Produit::getPrix);
                break;
            case "prix_desc":
                comparateur = Comparator.comparing(Produit::getPrix).reversed();
                break;
            case "stock":
                comparateur = Comparator.comparingInt(Produit::getStock);
                break;
            default:
                comparateur = Comparator.comparing(
                        Produit::getNom,
                        String.CASE_INSENSITIVE_ORDER
                );
        }

        resultat.sort(comparateur);
        return resultat;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        long id = compteur.incrementAndGet();
        produit.setId(id);
        produits.put(id, produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        if (produits.containsKey(produit.getId())) {
            produits.put(produit.getId(), produit);
        }
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}
