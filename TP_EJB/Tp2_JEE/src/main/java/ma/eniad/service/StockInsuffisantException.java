package ma.eniad.service;

public class StockInsuffisantException extends RegleMetierException {
    public StockInsuffisantException(String produit, int disponible, int demande) {
        super("Stock insuffisant pour « " + produit + " » : " + disponible
                + " disponible(s), " + demande + " demandé(s).");
    }
}