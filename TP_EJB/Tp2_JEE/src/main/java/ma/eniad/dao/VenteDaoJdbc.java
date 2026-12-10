package ma.eniad.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public void enregistrer(long produitId, int quantite) {
        // Le prix unitaire est copié depuis produit au moment de la vente
        String sql = "INSERT INTO vente (produit_id, quantite, prix_unitaire) "
                   + "SELECT id, ?, prix FROM produit WHERE id = ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setLong(2, produitId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'enregistrement de la vente", e);
        }
    }

    @Override
    public long compterPourProduit(long produitId) {
        String sql = "SELECT COUNT(*) FROM vente WHERE produit_id = ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors du comptage des ventes", e);
        }
    }
}
