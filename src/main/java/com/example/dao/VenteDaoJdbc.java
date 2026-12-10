
package com.example.dao;

import com.example.config.FabriqueConnexion;
import com.example.exception.DonneesException;
import com.example.exception.StockInsuffisantException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        if (quantite <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être positive."
            );
        }

        String selectSql =
                "SELECT prix, stock FROM produit WHERE id=? FOR UPDATE";

        String updateSql =
                "UPDATE produit SET stock = stock - ? " +
                        "WHERE id=? AND stock >= ?";

        String insertSql =
                "INSERT INTO vente (produit_id, quantite, prix_unitaire) " +
                        "VALUES (?, ?, ?)";

        try (Connection cn = FabriqueConnexion.obtenirConnexion()) {

            cn.setAutoCommit(false);

            try {

                BigDecimal prix;

                // 1. Récupérer le prix et verrouiller le produit
                try (PreparedStatement ps =
                             cn.prepareStatement(selectSql)) {

                    ps.setLong(1, produitId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                    "Produit introuvable."
                            );
                        }

                        prix = rs.getBigDecimal("prix");
                    }
                }

                // 2. Diminuer le stock uniquement s'il est suffisant
                try (PreparedStatement ps =
                             cn.prepareStatement(updateSql)) {

                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);

                    int lignes = ps.executeUpdate();

                    if (lignes == 0) {
                        throw new StockInsuffisantException(
                                "Stock insuffisant."
                        );
                    }
                }

                // 3. Insérer la vente
                try (PreparedStatement ps =
                             cn.prepareStatement(insertSql)) {

                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);

                    ps.executeUpdate();
                }

                // 4. Valider les deux opérations
                cn.commit();

            } catch (RuntimeException | SQLException e) {

                try {
                    cn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new DonneesException(
                        "Erreur pendant l'enregistrement de la vente.", e
                );
            }

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur de connexion pendant la vente.", e
            );
        }
    }
}
