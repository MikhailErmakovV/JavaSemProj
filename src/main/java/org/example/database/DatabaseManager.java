
package org.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:data/sales.db";

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    public void createTables() throws SQLException {

        String[] queries = {
                """
            CREATE TABLE IF NOT EXISTS regions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS countries (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                region_id INTEGER NOT NULL,
                FOREIGN KEY (region_id) REFERENCES regions(id)
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS item_types (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS sales_channels (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS order_priorities (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS sales (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                country_id INTEGER NOT NULL,
                item_type_id INTEGER NOT NULL,
                sales_channel_id INTEGER NOT NULL,
                priority_id INTEGER NOT NULL,
                order_date TEXT NOT NULL,
                units_sold INTEGER NOT NULL,
                total_profit REAL NOT NULL,

                FOREIGN KEY (country_id) REFERENCES countries(id),
                FOREIGN KEY (item_type_id) REFERENCES item_types(id),
                FOREIGN KEY (sales_channel_id) REFERENCES sales_channels(id),
                FOREIGN KEY (priority_id) REFERENCES order_priorities(id)
            )
            """
        };

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            for (String query : queries) {
                statement.execute(query);
            }
        }
    }
}
