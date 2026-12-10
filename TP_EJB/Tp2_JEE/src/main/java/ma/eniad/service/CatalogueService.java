package ma.eniad.service;

public class StockInsuffisantException extends RegleMetierException {
    public StockInsuffisantException(String message) {
        super(message);
    }
}
