package modern_pattern;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class ModernObserver {
  public static void main(String[] args) {
    var stockData = new StockData();

    stockData.addObserver((stockName, stockPrice) -> System.out
        .println("Console Notification - Stock: " + stockName + " Price: " + stockPrice));
    stockData.addObserver((stockName, stockPrice) -> System.out
        .println("Email Notification - Stock: " + stockName + " Price: " + stockPrice));
    stockData.addObserver(NotificationMethods::smsNotification);

    stockData.newStockData("AAPL", 150.0);
    stockData.newStockData("GOOGL", 2500.0);
  }
}

class NotificationMethods {
  public static void smsNotification(String stockName, double stockPrice) {
    System.out.println("SMS Notification - Stock: " + stockName + " Price: " + stockPrice);
  }
}

class StockData {
  private final List<BiConsumer<String, Double>> observers = new ArrayList<>();

  public void addObserver(BiConsumer<String, Double> observer) {
    observers.add(observer);
  }

  public void removeObserver(BiConsumer<String, Double> observer) {
    observers.remove(observer);
  }

  public void newStockData(String sockName, Double stockPrice) {
    observers.forEach(observer -> observer.accept(sockName, stockPrice));
  }
}
