package com.bank.dao;

import java.sql.*;

public class Database {
    private static final String URL = "jdbc:sqlite:bank.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void init() {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS customers ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, first_name TEXT NOT NULL, "
                + "surname TEXT NOT NULL, address TEXT, employer TEXT, employer_address TEXT)");
            s.execute("CREATE TABLE IF NOT EXISTS accounts ("
                + "account_number TEXT PRIMARY KEY, type TEXT NOT NULL, balance REAL NOT NULL, "
                + "customer_id INTEGER NOT NULL, FOREIGN KEY(customer_id) REFERENCES customers(id))");
            s.execute("CREATE TABLE IF NOT EXISTS transactions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, account_number TEXT NOT NULL, "
                + "type TEXT NOT NULL, amount REAL NOT NULL, "
                + "created_at TEXT DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(account_number) REFERENCES accounts(account_number))");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}