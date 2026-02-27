package service;

import model.account.Account;
import exception.InsufficientFundsException;
import exception.InvalidAmountException;

public interface IBankingService {
    void deposit(Account account, double amount) throws InvalidAmountException;
    boolean withdraw(Account account, double amount) throws InsufficientFundsException, InvalidAmountException;
    void transfer(Account fromAccount, Account toAccount, double amount) throws InsufficientFundsException, InvalidAmountException;
}
