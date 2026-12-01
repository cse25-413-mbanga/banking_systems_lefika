package com.bank.model;

public abstract class Account {
    private String accountNumber;
    private double balance;
    private int customerId;

    public Account(String accountNumber, double balance, int customerId) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.customerId = customerId;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public int getCustomerId() { return customerId;}
    protected void setBalance(double balance) {
        this.balance = balance;
       
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be more than 0");
        balance += amount;
    }
    public void deposit(double amount, String note) {
        deposit(amount);
        System.out.println("Deposit note: " + note);
    }
    public abstract void withdraw(double amount);
    public abstract String getType();
}