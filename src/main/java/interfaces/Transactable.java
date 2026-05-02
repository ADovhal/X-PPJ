package interfaces;

import exceptions.InsufficientFundsException;

public interface Transactable {

    void deposit(double amount);
    void withdraw(double amount) throws InsufficientFundsException;
    double getBalance();

}
