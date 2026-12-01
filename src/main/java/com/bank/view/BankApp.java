package com.bank.view;

import com.bank.controller.BankController;
import com.bank.model.Account;
import com.bank.model.Customer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

    public class BankApp extends Application {

        private static final String NAVY = "#12263f";
        private static final String TEAL = "#1abc9c";
        private static final String RED = "#e74c3c";
        private static final String GOLD = "#f39c12";

        private final BankController bank = new BankController();
        private final TextArea output = new TextArea();

        @Override
        public void start(Stage stage) {
            bank.seedIfEmpty();

            Label title = new Label("PULA BANK");
            title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
            Label subtitle = new Label("Customer and Account Management");
            subtitle.setStyle("-fx-text-fill: #bdc3c7;");
            VBox header = new VBox(2, title, subtitle);
            header.setPadding(new Insets(15));
            header.setStyle("-fx-background-color: " + NAVY + ";");

            output.setEditable(false);
            output.setPrefHeight(200);
            output.setStyle("-fx-font-family: 'Monospaced'; -fx-control-inner-background: #f4f6f7;");

            TabPane tabs = new TabPane(customerTab(), accountTab(), transactionTab());
            tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

            Label logLabel = new Label("Activity log");
            logLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + NAVY + ";");

            VBox body = new VBox(10, tabs, logLabel, output);
            body.setPadding(new Insets(12));

            BorderPane root = new BorderPane();
            root.setTop(header);
            root.setCenter(body);
            root.setStyle("-fx-background-color: #ecf0f1;");

            stage.setScene(new Scene(root, 560, 660));
            stage.setTitle("Pula Bank");
            stage.show();
        }

        private Tab customerTab() {
            TextField first = new TextField();
            TextField surname = new TextField();
            TextField address = new TextField();
            TextField employer = new TextField();
            TextField empAddress = new TextField();
            employer.setPromptText("leave blank if not working");

            Button register = button("Register customer", TEAL);
            Button view = button("View customers", NAVY);

            register.setOnAction(e -> run(() -> {
                int id = bank.registerCustomer(first.getText(), surname.getText(),
                        address.getText(), employer.getText(), empAddress.getText());
                show("Registered. Customer ID: " + id);
            }));
            view.setOnAction(e -> run(() -> {
                output.clear();
                for (Customer c : bank.getCustomers()) show(c.toString());
            }));

            GridPane g = form();
            g.addRow(0, new Label("First name"), first);
            g.addRow(1, new Label("Surname"), surname);
            g.addRow(2, new Label("Address"), address);
            g.addRow(3, new Label("Employer"), employer);
            g.addRow(4, new Label("Employer address"), empAddress);
            g.add(new HBox(10, register, view), 0, 5, 2, 1);
            return new Tab("Customers", g);
        }

        private Tab accountTab() {
            TextField customerId = new TextField();
            ComboBox<String> type = new ComboBox<>();
            type.getItems().addAll("SAVINGS", "INVESTMENT", "CHEQUE");
            type.setValue("SAVINGS");
            TextField initial = new TextField();

            Button open = button("Open account", TEAL);
            Button view = button("View accounts", NAVY);

            open.setOnAction(e -> run(() -> {
                Account a = bank.openAccount(Integer.parseInt(customerId.getText().trim()),
                        type.getValue(), Double.parseDouble(initial.getText().trim()));
                show("Opened " + a.getType() + " account " + a.getAccountNumber());
            }));
            view.setOnAction(e -> run(() -> {
                output.clear();
                for (Account a : bank.getAccounts())
                    show(String.format("%s | %-10s | BWP %.2f | Customer %d",
                            a.getAccountNumber(), a.getType(), a.getBalance(), a.getCustomerId()));
            }));

            GridPane g = form();
            g.addRow(0, new Label("Customer ID"), customerId);
            g.addRow(1, new Label("Account type"), type);
            g.addRow(2, new Label("Initial deposit"), initial);
            g.add(new HBox(10, open, view), 0, 3, 2, 1);
            return new Tab("Accounts", g);
        }

        private Tab transactionTab() {
            TextField accountNo = new TextField();
            TextField amount = new TextField();

            Button deposit = button("Deposit", TEAL);
            Button withdraw = button("Withdraw", RED);
            Button interest = button("Pay monthly interest", GOLD);

            deposit.setOnAction(e -> run(() -> {
                bank.deposit(accountNo.getText(), Double.parseDouble(amount.getText().trim()));
                show("Deposit successful.");
            }));
            withdraw.setOnAction(e -> run(() -> {
                bank.withdraw(accountNo.getText(), Double.parseDouble(amount.getText().trim()));
                show("Withdrawal successful.");
            }));
            interest.setOnAction(e -> run(() ->
                    show("Interest paid to " + bank.payInterest() + " account(s).")));

            GridPane g = form();
            g.addRow(0, new Label("Account number"), accountNo);
            g.addRow(1, new Label("Amount"), amount);
            g.add(new HBox(10, deposit, withdraw), 0, 2, 2, 1);
            g.add(interest, 0, 3, 2, 1);
            return new Tab("Transactions", g);
        }

        private Button button(String text, String color) {
            Button b = new Button(text);
            b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; "
                    + "-fx-font-weight: bold; -fx-cursor: hand;");
            b.setPadding(new Insets(8, 16, 8, 16));
            return b;
        }

        private GridPane form() {
            GridPane g = new GridPane();
            g.setHgap(10);
            g.setVgap(10);
            g.setPadding(new Insets(15));
            return g;
        }

        private void show(String message) {
            output.appendText(message + "\n");
        }

        private void run(Runnable action) {
            try {
                action.run();
            } catch (NumberFormatException ex) {
                show("Error: please enter valid numbers.");
            } catch (Exception ex) {
                show("Error: " + ex.getMessage());
            }
        }
    }

