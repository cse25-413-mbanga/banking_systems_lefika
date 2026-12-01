package com.bank.dao;

import com.bank.model.*;
import java.sql.*;
import java.util.*;

public class BankDAO {

    public int saveCustomer(Customer cu) {
        String sql = "INSERT INTO customers(first_name, surname, address, employer, employer_address) VALUES(?,?,?,?,?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cu.getFirstName());
            ps.setString(2, cu.getSurname());
            ps.setString(3, cu.getAddress());
            ps.setString(4, cu.getEmployer());
            ps.setString(5, cu.getEmployerAddress());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveAccount(Account a) {
        String sql = "INSERT INTO accounts(account_number, type, balance, customer_id) VALUES(?,?,?,?)";
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getAccountNumber());
            ps.setString(2, a.getType());
            ps.setDouble(3, a.getBalance());
            ps.setInt(4, a.getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveTransaction(String accountNumber, String type, double amount) {
        String sql = "INSERT INTO transactions(account_number, type, amount) VALUES(?,?,?)";
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Customer findCustomer(int id) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM customers WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toCustomer(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Customer> listCustomers() {
        List<Customer> list = new ArrayList<>();
        try (Connection c = Database.connect(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM customers ORDER BY id")) {
            while (rs.next()) list.add(toCustomer(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Account findAccount(String number) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM accounts WHERE account_number=?")) {
            ps.setString(1, number);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toAccount(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Account> listAccounts() {
        List<Account> list = new ArrayList<>();
        try (Connection c = Database.connect(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM accounts ORDER BY account_number")) {
            while (rs.next()) list.add(toAccount(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public int countAccounts() {
        try (Connection c = Database.connect(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM accounts")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateBalance(Account a) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance=? WHERE account_number=?")) {
            ps.setDouble(1, a.getBalance());
            ps.setString(2, a.getAccountNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Customer toCustomer(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("id"), rs.getString("first_name"), rs.getString("surname"),
                rs.getString("address"), rs.getString("employer"), rs.getString("employer_address"));
    }

    private Account toAccount(ResultSet rs) throws SQLException {
        String number = rs.getString("account_number");
        String type = rs.getString("type");
        double balance = rs.getDouble("balance");
        int customerId = rs.getInt("customer_id");
        if (type.equals("SAVINGS")) return new SavingsAccount(number, balance, customerId);
        if (type.equals("INVESTMENT")) return new InvestmentAccount(number, balance, customerId);
        return new ChequeAccount(number, balance, customerId);
    }
}
