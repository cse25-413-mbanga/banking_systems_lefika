package com.bank.controller;

import com.bank.dao.BankDAO;
import com.bank.dao.Database;
import com.bank.model.*;
import java.util.List;

public class BankController {
    private final BankDAO dao = new BankDAO();

    public BankController() {
        Database.init();
    }

    public int registerCustomer(String first, String surname, String address,
                                String employer, String employerAddress) {
        if (first.isBlank() || surname.isBlank())
            throw new IllegalArgumentException("First name and surname are required.");
        return dao.saveCustomer(new Customer(0, first, surname, address, employer, employerAddress));
    }

    public Account openAccount(int customerId, String type, double initialDeposit) {
        Customer customer = dao.findCustomer(customerId);
        if (customer == null)
            throw new IllegalArgumentException("Customer not found. An account must belong to a customer.");
        if (initialDeposit < 0)
            throw new IllegalArgumentException("Initial deposit cannot be negative.");

        String number = "BW" + (1001 + dao.countAccounts());
        Account account;

        switch (type.toUpperCase()) {
            case "SAVINGS":
                account = new SavingsAccount(number, initialDeposit, customerId);
                break;
            case "INVESTMENT":
                if (initialDeposit < InvestmentAccount.MIN_OPENING_DEPOSIT)
                    throw new IllegalArgumentException("Investment account needs at least BWP500.00 to open.");
                account = new InvestmentAccount(number, initialDeposit, customerId);
                break;
            case "CHEQUE":
                if (!customer.isWorking())
                    throw new IllegalArgumentException("Cheque accounts are only for working customers.");
                account = new ChequeAccount(number, initialDeposit, customerId);
                break;
            default:
                throw new IllegalArgumentException("Type must be SAVINGS, INVESTMENT or CHEQUE.");
        }

        dao.saveAccount(account);
        if (initialDeposit > 0) dao.saveTransaction(number, "OPENING", initialDeposit);
        return account;
    }

    public void deposit(String accountNumber, double amount) {
        Account a = findAccount(accountNumber);
        a.deposit(amount);
        dao.updateBalance(a);
        dao.saveTransaction(accountNumber, "DEPOSIT", amount);
    }

    public void withdraw(String accountNumber, double amount) {
        Account a = findAccount(accountNumber);
        a.withdraw(amount);
        dao.updateBalance(a);
        dao.saveTransaction(accountNumber, "WITHDRAWAL", amount);
    }

    public int payInterest() {
        int count = 0;
        for (Account a : dao.listAccounts()) {
            if (a instanceof InterestEarning earner) {
                double before = a.getBalance();
                earner.payInterest();
                double paid = a.getBalance() - before;
                dao.updateBalance(a);
                dao.saveTransaction(a.getAccountNumber(), "INTEREST", paid);
                count++;
            }
        }
        return count;
    }

    public List<Customer> getCustomers() { return dao.listCustomers(); }
    public List<Account> getAccounts() { return dao.listAccounts(); }

    private Account findAccount(String accountNumber) {
        Account a = dao.findAccount(accountNumber.trim().toUpperCase());
        if (a == null) throw new IllegalArgumentException("Account not found.");
        return a;
    }

    public void seedIfEmpty() {
        if (!dao.listCustomers().isEmpty()) return;
        String[] names = {"Thabo", "Neo", "Lesedi", "Kabo", "Tshepo", "Boitumelo", "Mpho", "Onkarabile", "Gorata", "Kagiso"};
        String[] surnames = {"Molefe", "Kgosi", "Mothibi", "Seretse", "Ndlovu", "Segwabe", "Modise", "Tau", "Phiri", "Dube"};
        String[] employers = {"Choppies", "Debswana", "BTC", "FNBB", "Sefalana", "Mascom", "Stanbic", "Letshego", "BAC", "Orange"};
        for (int i = 0; i < 10; i++) {
            int id = registerCustomer(names[i], surnames[i], "Gaborone", employers[i], "Gaborone");
            openAccount(id, "SAVINGS", 1000 + i * 250);
            if (i % 2 == 0) openAccount(id, "INVESTMENT", 1000 + i * 500);
            if (i % 3 == 0) openAccount(id, "CHEQUE", 2000 + i * 100);
        }
    }
}