
package org.example.service;

import org.example.database.DatabaseManager;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class SalesChart {

    private final DatabaseManager databaseManager;

    public SalesChart(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void showSalesByRegion() throws Exception {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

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

            while (rs.next()) {
                dataset.addValue(
                        rs.getInt("total_units"),
                        "Продажи",
                        rs.getString("name")
                );
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Количество проданных товаров по регионам",
                "Регион",
                "Количество товаров",
                dataset
        );

        ChartFrame frame = new ChartFrame(
                "Анализ продаж",
                chart
        );

        frame.setSize(1000, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
