
package com.example.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDAO {

    // Stockage des produits
    private final Map<Long, Produit> produits =
            new ConcurrentHashMap<>();

    // Génération automatique des identifiants
    private final AtomicLong sequence = new AtomicLong(0);

    // Constructeur : insertion de deux produits
    public ProduitDAO() {

        save(new Produit(
                null,
                "Laptop",
                "Dell XPS 13",
                new BigDecimal("9500.00"),
                5
        ));

        save(new Produit(
                null,
                "Souris",
                "Logitech MX Master",
                new BigDecimal("650.00"),
                20
        ));
    }

    // Retourner tous les produits triés par ID
    public List<Produit> findAll() {

        List<Produit> liste = new ArrayList<>(produits.values());

        liste.sort(Comparator.comparing(Produit::getId));

        return liste;
    }

    // Rechercher un produit par ID
    public Produit findById(Long id) {

        return produits.get(id);
    }

    // Ajouter ou modifier un produit
    public void save(Produit p) {

        if (p.getId() == null) {

            Long id = sequence.incrementAndGet();

            p.setId(id);
        }

        produits.put(p.getId(), p);
    }

    // Supprimer un produit
    public void delete(Long id) {

        produits.remove(id);
    }

    // Recherche par nom (bonus)
    public List<Produit> searchByName(String q) {

        if (q == null || q.trim().isEmpty()) {
            return findAll();
        }

        String recherche = q.trim().toLowerCase();

        List<Produit> resultat = new ArrayList<>();

        for (Produit p : findAll()) {

            if (p.getNom().toLowerCase().contains(recherche)) {
                resultat.add(p);
            }
        }

        return resultat;
    }
}
