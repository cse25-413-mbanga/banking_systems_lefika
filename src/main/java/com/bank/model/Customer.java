package com.bank.model;

public class Customer {
    private int id;
    private String firstName;
    private String surname;
    private String address;
    private String employer;
    private String employerAddress;

    public Customer(int id, String firstName, String surname, String address,
                    String employer, String employerAddress) {
        this.id = id;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.employer = employer;
        this.employerAddress = employerAddress;
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
    public String getEmployer() { return employer; }
    public String getEmployerAddress() { return employerAddress; }

    public boolean isWorking() {
        return employer != null && !employer.isBlank();
    }

    @Override
    public String toString() {
        return id + " | " + firstName + " " + surname + " | " + address;
    }
}