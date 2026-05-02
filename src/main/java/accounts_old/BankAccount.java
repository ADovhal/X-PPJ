package accounts_old;

import exceptions.InsufficientFundsException;
import interfaces.Transactable;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public abstract class BankAccount implements Transactable {
    String owner;
    double balance;
    int accountNumber;

    BankAccount(String owner, int accountNumber) {
        this.owner = owner;
        this.accountNumber = accountNumber;
        this.balance = 0.0;
    }

//    protected BankAccount() {
//    }

    public void deposit(double amount){
        balance += amount;
    }

    public double getBalance(){ return balance;}

    public abstract void withdraw(double amount) throws InsufficientFundsException;

    public abstract String getAccountType();

    protected void logTransaction(String entry){
        String fileName = "historia_" + accountNumber + ".txt";
        try( BufferedWriter bw = new BufferedWriter(new FileWriter(fileName, true))){
            bw.write(entry);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Blad zapisu historii: " + e.getMessage());
        }
    }
}
