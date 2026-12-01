package com.bank.model;

public class InvestmentAccount extends Account implements InterestEarning {

    public static final double MIN_OPENING_DEPOSIT = 500.00;

    public InvestmentAccount(String accountNumber, double balance, int customerId) {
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
        return "INVESTMENT";
    }

    @Override
    public double getInterestRate() {
        return 0.05; 
    }

    @Override
    public void payInterest() {
        double interest = getBalance() * getInterestRate();
        deposit(interest);
    }
}