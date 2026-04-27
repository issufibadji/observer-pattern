package no_pattern;

class StockData {
    public void updateStock(String stockName, double stockPrice) {
        System.out.println("Console Notification - Stock: " + stockName + ", Price: " + stockPrice);
        System.out.println("Email Notification - Stock: " + stockName + ", Price: " + stockPrice);
        System.out.println("SMS Notification - Stock: " + stockName + ", Price: " + stockPrice);
    }
}

public class Main {
    public static void main(String[] args) {
        var stockData = new StockData();

        stockData.updateStock("AAPL", 150.0);
        stockData.updateStock("GOOGL", 2800.0);
    }
}
