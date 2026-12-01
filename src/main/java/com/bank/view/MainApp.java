package com.bank.view;

import com.bank.controller.BankController;
import com.bank.model.Account;
import com.bank.model.Customer;
import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        BankController bank = new BankController();
        bank.seedIfEmpty();
        Scanner in = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== BANKING SYSTEM =====");
            System.out.println("1. Register customer");
            System.out.println("2. Open account");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Pay monthly interest");
            System.out.println("6. View customers");
            System.out.println("7. View accounts");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            String choice = in.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        System.out.print("First name: ");
                        String first = in.nextLine();
                        System.out.print("Surname: ");
                        String surname = in.nextLine();
                        System.out.print("Address: ");
                        String address = in.nextLine();
                        System.out.print("Employer (blank if none): ");
                        String employer = in.nextLine();
                        System.out.print("Employer address (blank if none): ");
                        String empAddress = in.nextLine();
                        int id = bank.registerCustomer(first, surname, address, employer, empAddress);
                        System.out.println("Registered. Customer ID: " + id);
                        break;
                    case "2":
                        System.out.print("Customer ID: ");
                        int cid = Integer.parseInt(in.nextLine().trim());
                        System.out.print("Type (SAVINGS / INVESTMENT / CHEQUE): ");
                        String type = in.nextLine();
                        System.out.print("Initial deposit: ");
                        double initial = Double.parseDouble(in.nextLine().trim());
                        Account a = bank.openAccount(cid, type, initial);
                        System.out.println("Opened: " + a.getAccountNumber() + " (" + a.getType() + ")");
                        break;
                    case "3":
                        System.out.print("Account number: ");
                        String dn = in.nextLine();
                        System.out.print("Amount: ");
                        bank.deposit(dn, Double.parseDouble(in.nextLine().trim()));
                        System.out.println("Deposit successful.");
                        break;
                    case "4":
                        System.out.print("Account number: ");
                        String wn = in.nextLine();
                        System.out.print("Amount: ");
                        bank.withdraw(wn, Double.parseDouble(in.nextLine().trim()));
                        System.out.println("Withdrawal successful.");
                        break;
                    case "5":
                        System.out.println("Interest paid to " + bank.payInterest() + " account(s).");
                        break;
                    case "6":
                        for (Customer c : bank.getCustomers()) System.out.println(c);
                        break;
                    case "7":
                        for (Account ac : bank.getAccounts())
                            System.out.printf("%s | %-10s | BWP %.2f | Customer %d%n",
                                ac.getAccountNumber(), ac.getType(), ac.getBalance(), ac.getCustomerId());
                        break;
                    case "0":
                        System.out.println("Goodbye.");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}