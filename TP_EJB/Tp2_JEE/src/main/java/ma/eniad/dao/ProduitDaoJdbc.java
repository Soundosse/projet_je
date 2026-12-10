package ma.eniad.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import ma.eniad.app.model.Produit;

@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    // DataSource gérée par TomEE (déclarée dans WEB-INF/resources.xml)
    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    private static final String COLONNES = "id, nom, description, prix, stock";

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        // Un ? ne peut pas remplacer un nom de colonne : on choisit le tri dans une liste fixe
        String sql = "SELECT " + COLONNES + " FROM produit WHERE LOWER(nom) LIKE ? ORDER BY "
                + colonneTri(tri);
        String mot = (motCle == null) ? "" : motCle.trim().toLowerCase();
        List<Produit> liste = new ArrayList<>();
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + mot + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(versProduit(rs));
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche des produits", e);
        }
        return liste;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT " + COLONNES + " FROM produit WHERE id = ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(versProduit(rs));
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la lecture du produit " + id, e);
        }
        return Optional.empty();
    }

    @Override
    public Produit creer(Produit p) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    p.setId(cles.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la création du produit", e);
        }
        return p;
    }

    @Override
    public void modifier(Produit p) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());
            ps.setLong(5, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit", e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la suppression du produit", e);
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        // La condition stock >= ? empêche un stock négatif
        String sql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la mise à jour du stock", e);
        }
    }

    private String colonneTri(String tri) {
        if ("prix".equals(tri)) {
            return "prix ASC";
        } else if ("prix_desc".equals(tri)) {
            return "prix DESC";
        } else if ("stock".equals(tri)) {
            return "stock ASC";
        } else {
            return "nom ASC";   // valeur par défaut
        }
    }

    private Produit versProduit(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setId(rs.getLong("id"));
        p.setNom(rs.getString("nom"));
        p.setDescription(rs.getString("description"));
        p.setPrix(rs.getBigDecimal("prix"));
        p.setStock(rs.getInt("stock"));
        return p;
    }
}
