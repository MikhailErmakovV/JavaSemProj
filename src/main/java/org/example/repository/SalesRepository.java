
package org.example.repository;

import org.example.database.DatabaseManager;
import org.example.model.Sale;

import java.sql.*;
import java.util.List;

public class SalesRepository {

    private final DatabaseManager databaseManager;

    public SalesRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void saveAll(List<Sale> sales) throws SQLException {

        try (Connection connection = databaseManager.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // Удаляем старые продажи перед новой загрузкой
                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate("DELETE FROM sales");
                }

                for (Sale sale : sales) {

                    int regionId = getId(connection,
                            "INSERT OR IGNORE INTO regions(name) VALUES(?)",
                            "SELECT id FROM regions WHERE name = ?",
                            sale.getRegion());

                    int countryId = getCountryId(connection, sale, regionId);

                    int itemTypeId = getId(connection,
                            "INSERT OR IGNORE INTO item_types(name) VALUES(?)",
                            "SELECT id FROM item_types WHERE name = ?",
                            sale.getItemType());

                    int channelId = getId(connection,
                            "INSERT OR IGNORE INTO sales_channels(name) VALUES(?)",
                            "SELECT id FROM sales_channels WHERE name = ?",
                            sale.getSalesChannel());

                    int priorityId = getId(connection,
                            "INSERT OR IGNORE INTO order_priorities(name) VALUES(?)",
                            "SELECT id FROM order_priorities WHERE name = ?",
                            sale.getOrderPriority());

                    String sql = """
                        INSERT INTO sales(
                            country_id, item_type_id, sales_channel_id,
                            priority_id, order_date, units_sold, total_profit
                        ) VALUES (?, ?, ?, ?, ?, ?, ?)
                        """;

                    try (PreparedStatement ps = connection.prepareStatement(sql)) {
                        ps.setInt(1, countryId);
                        ps.setInt(2, itemTypeId);
                        ps.setInt(3, channelId);
                        ps.setInt(4, priorityId);
                        ps.setString(5, sale.getOrderDate().toString());
                        ps.setInt(6, sale.getUnitsSold());
                        ps.setDouble(7, sale.getTotalProfit());
                        ps.executeUpdate();
                    }
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private int getId(Connection connection, String insertSql,
                      String selectSql, String value) throws SQLException {

        try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
            ps.setString(1, value);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
            ps.setString(1, value);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("id");
            }
        }
    }

    private int getCountryId(Connection connection, Sale sale,
                             int regionId) throws SQLException {

        String insert = """
            INSERT OR IGNORE INTO countries(name, region_id)
            VALUES(?, ?)
            """;

        try (PreparedStatement ps = connection.prepareStatement(insert)) {
            ps.setString(1, sale.getCountry());
            ps.setInt(2, regionId);
            ps.executeUpdate();
        }

        String select = """
            SELECT id FROM countries
            WHERE name = ? AND region_id = ?
            """;

        try (PreparedStatement ps = connection.prepareStatement(select)) {
            ps.setString(1, sale.getCountry());
            ps.setInt(2, regionId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("id");
            }
        }
    }
}
