package com.bank.model;

public class ChequeAccount extends Account {

    public ChequeAccount(String accountNumber, double balance, int customerId) {
        super(accountNumber, balance, customerId);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be more than 0");
        if (amount > getBalance()) throw new IllegalArgumentException("Insufficient funds");
        setBalance(getBalance() - amount);
    }

    @Override
    public String getType() {
        return "CHEQUE";
    }
}