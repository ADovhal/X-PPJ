package accounts;

import exceptions.InsufficientFundsException;

public class CreditAccount extends BankAccount {

    private double creditLimit;

    public CreditAccount(String owner, int accountNumber, double creditLimit) {
        super(owner, accountNumber);
        this.creditLimit = creditLimit;
    }

    @Override
    public String getAccountType() {
        return "Konto kredytowe";
    }

    @Override
    public void withdraw(double amt) throws InsufficientFundsException {
        if (amt > balance + creditLimit) {
            throw new InsufficientFundsException(amt - balance - creditLimit);
        }
        balance -= amt;
        logTransaction("Wyplata: -" + String.format("%.2f", amt) + " PLN | Saldo: " + String.format("%.2f", balance) + " PLN");
    }

    public double getCreditLimit() {
        return creditLimit;
    }
}