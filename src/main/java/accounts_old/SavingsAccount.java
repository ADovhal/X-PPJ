package accounts_old;

import exceptions.InsufficientFundsException;

public class SavingsAccount extends BankAccount {

    double interestRate;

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
//        if (amt <= balance) balance -=amt;
        if(amt > balance) {
            throw new InsufficientFundsException(amt - balance);
        }
        balance -= amt;
        logTransaction("Wyplata: " + amt + "PLN | Saldo: " + balance);
    }

    @Override
    public double getBalance() {
        return balance;
    }
}
