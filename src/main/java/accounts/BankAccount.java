package accounts;

import exceptions.InsufficientFundsException;
import interfaces.Transactable;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public abstract class BankAccount implements Transactable {
    protected String owner;
    protected double balance;
    protected int accountNumber;

    public BankAccount(String owner, int accountNumber) {
        this.owner = owner;
        this.accountNumber = accountNumber;
        this.balance = 0.0;
    }

    @Override
    public void deposit(double amount) {
        balance += amount;
        logTransaction("Wplata: +" + String.format("%.2f", amount) + " PLN | Saldo: " + String.format("%.2f", balance) + " PLN");
    }

    @Override
    public double getBalance() {
        return balance;
    }

    public String getOwner() {
        return owner;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public abstract void withdraw(double amount) throws InsufficientFundsException;

    public abstract String getAccountType();

    protected void logTransaction(String entry) {
        String fileName = "historia_" + accountNumber + ".txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName, true))) {
            bw.write(entry);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Blad zapisu historii: " + e.getMessage());
        }
    }
}