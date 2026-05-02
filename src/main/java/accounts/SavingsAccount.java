package accounts;

import exceptions.InsufficientFundsException;

public class SavingsAccount extends BankAccount {

    private double interestRate;

    public SavingsAccount(String owner, int accountNumber, double interestRate) {
        super(owner, accountNumber);
        this.interestRate = interestRate;
    }

    @Override
    public String getAccountType() {
        return "Konto oszczednosciowe";
    }

    @Override
    public void withdraw(double amt) throws InsufficientFundsException {
        if (amt > balance) {
            throw new InsufficientFundsException(amt - balance);
        }
        balance -= amt;
        logTransaction("Wyplata: -" + String.format("%.2f", amt) + " PLN | Saldo: " + String.format("%.2f", balance) + " PLN");
    }

    public double getInterestRate() {
        return interestRate;
    }
}