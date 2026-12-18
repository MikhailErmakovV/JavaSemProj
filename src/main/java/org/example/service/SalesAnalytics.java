
package org.example.service;

import org.example.database.DatabaseManager;

import java.sql.*;

public class SalesAnalytics {

    private final DatabaseManager databaseManager;

    public SalesAnalytics(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    // Общее количество проданных товаров по регионам
    public void printSalesByRegion() throws SQLException {

        String sql = """
            SELECT r.name, SUM(s.units_sold) AS total_units
            FROM sales s
            JOIN countries c ON s.country_id = c.id
            JOIN regions r ON c.region_id = r.id
            GROUP BY r.id
            ORDER BY total_units DESC
            """;

        try (Connection connection = databaseManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            System.out.println("\n=== ПРОДАЖИ ПО РЕГИОНАМ ===");

            while (rs.next()) {
                System.out.printf("%s: %d единиц%n",
                        rs.getString("name"),
                        rs.getInt("total_units"));
            }
        }
    }

    // Страна с максимальным доходом в Европе и Азии
    public void printTopCountryEuropeAsia() throws SQLException {

        String sql = """
            SELECT c.name, SUM(s.total_profit) AS total_profit
            FROM sales s
            JOIN countries c ON s.country_id = c.id
            JOIN regions r ON c.region_id = r.id
            WHERE r.name IN ('Europe', 'Asia')
            GROUP BY c.id
            ORDER BY total_profit DESC
            LIMIT 1
            """;

        try (Connection connection = databaseManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            System.out.println("\n=== МАКСИМАЛЬНЫЙ ДОХОД: ЕВРОПА И АЗИЯ ===");

            if (rs.next()) {
                System.out.printf("%s: %.2f%n",
                        rs.getString("name"),
                        rs.getDouble("total_profit"));
            }
        }
    }

    // Страна с максимальным доходом от 420 до 440 тысяч
    public void printTopAfricanCountry() throws SQLException {

        String sql = """
            SELECT c.name, SUM(s.total_profit) AS total_profit
            FROM sales s
            JOIN countries c ON s.country_id = c.id
            JOIN regions r ON c.region_id = r.id
            WHERE r.name IN (
                'Middle East and North Africa',
                'Sub-Saharan Africa'
            )
            GROUP BY c.id
            HAVING total_profit BETWEEN 420000 AND 440000
            ORDER BY total_profit DESC
            LIMIT 1
            """;

        try (Connection connection = databaseManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            System.out.println("\n=== АФРИКА: ДОХОД ОТ 420 ДО 440 ТЫСЯЧ ===");

            if (rs.next()) {
                System.out.printf("%s: %.2f%n",
                        rs.getString("name"),
                        rs.getDouble("total_profit"));
            } else {
                System.out.println("Подходящие страны не найдены.");
            }
        }
    }
}
