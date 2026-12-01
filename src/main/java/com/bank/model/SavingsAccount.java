package com.bank.model;

public class SavingsAccount extends Account implements InterestEarning {

    public SavingsAccount(String accountNumber, double balance, int customerId) {
        super(accountNumber, balance, customerId);
    }

    @Override
    public void withdraw(double amount) {
        throw new UnsupportedOperationException("Savings accounts do not allow withdrawals.");
    }

    @Override
    public String getType() {
        return "SAVINGS";
    }

    @Override
    public double getInterestRate() {
        return 0.0005; // 0.05% monthly
    }

    @Override
    public void payInterest() {
        double interest = getBalance() * getInterestRate();
        deposit(interest);
    }
}