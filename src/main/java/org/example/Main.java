
package org.example;

import org.example.database.DatabaseManager;
import org.example.parser.CsvParser;
import org.example.repository.SalesRepository;
import org.example.service.SalesAnalytics;
import org.example.service.SalesChart;

import java.util.List;
import org.example.model.Sale;

public class Main {

    public static void main(String[] args) {

        try {
            DatabaseManager database = new DatabaseManager();

            database.createTables();

            CsvParser parser = new CsvParser();
            List<Sale> sales = parser.parse("data/Продажа продуктов в мире.csv");

            System.out.println("Прочитано записей: " + sales.size());

            SalesRepository repository = new SalesRepository(database);
            repository.saveAll(sales);

            System.out.println("Данные успешно сохранены в SQLite!");

            SalesAnalytics analytics = new SalesAnalytics(database);

            analytics.printSalesByRegion();
            analytics.printTopCountryEuropeAsia();
            analytics.printTopAfricanCountry();

            SalesChart chart = new SalesChart(database);
            chart.showSalesByRegion();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
