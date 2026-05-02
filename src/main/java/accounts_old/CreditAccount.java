package accounts_old;

public class CreditAccount extends BankAccount {

    double interestRate;

    public CreditAccount(String owner, int accountNumber, double interestRate) {
        super(owner, accountNumber);
        this.interestRate = interestRate;
    }

    @Override
    public String getAccountType() {
        return "Konto kredytowe";
    }

    @Override
    public void withdraw(double amt){
        if (amt <= balance) balance -=amt;
    }

    @Override
    public double getBalance() {
        return balance;
    }
}
