
package com.example.dao;

import com.example.config.FabriqueConnexion;
import com.example.exception.ContrainteException;
import com.example.exception.DonneesException;
import com.example.model.Produit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDaoJdbc implements ProduitDao {

    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock")
        );
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, "nom");
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        String colonneTri;

        switch (tri == null ? "nom" : tri) {
            case "prix":
                colonneTri = "prix ASC";
                break;
            case "prix_desc":
                colonneTri = "prix DESC";
                break;
            case "stock":
                colonneTri = "stock ASC";
                break;
            default:
                colonneTri = "nom ASC";
        }

        String sql =
                "SELECT id, nom, description, prix, stock FROM produit";

        boolean avecRecherche =
                motCle != null && !motCle.trim().isEmpty();

        if (avecRecherche) {
            sql += " WHERE nom LIKE ? OR description LIKE ?";
        }

        sql += " ORDER BY " + colonneTri;

        List<Produit> resultat = new ArrayList<>();

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            if (avecRecherche) {
                String valeur = "%" + motCle.trim() + "%";
                ps.setString(1, valeur);
                ps.setString(2, valeur);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(versProduit(rs));
                }
            }

            return resultat;

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la recherche des produits.", e
            );
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {

        String sql =
                "SELECT id, nom, description, prix, stock " +
                        "FROM produit WHERE id = ?";

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(versProduit(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la recherche du produit.", e
            );
        }
    }

    @Override
    public Produit creer(Produit produit) {

        String sql =
                "INSERT INTO produit (nom, description, prix, stock) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    produit.setId(keys.getLong(1));
                }
            }

            return produit;

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la création du produit.", e
            );
        }
    }

    @Override
    public void modifier(Produit produit) {

        String sql =
                "UPDATE produit SET nom=?, description=?, prix=?, stock=? " +
                        "WHERE id=?";

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la modification du produit.", e
            );
        }
    }

    @Override
    public void supprimer(long id) {

        String sql = "DELETE FROM produit WHERE id=?";

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                throw new ContrainteException(
                        "Impossible de supprimer ce produit : " +
                                "il possède déjà des ventes.",
                        e
                );
            }

            throw new DonneesException(
                    "Erreur lors de la suppression du produit.", e
            );
        }
    }
}
