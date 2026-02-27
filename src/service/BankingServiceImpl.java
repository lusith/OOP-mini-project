package service;

import model.account.Account;
import exception.InsufficientFundsException;
import exception.InvalidAmountException;

public class BankingServiceImpl implements IBankingService {
    @Override
    public void deposit(Account account, double amount) throws InvalidAmountException {
        System.out.println("--- Processing deposit ---");
        account.deposit(amount); 
    }

    @Override
    public boolean withdraw(Account account, double amount) throws InsufficientFundsException, InvalidAmountException {
        System.out.println("--- Processing withdrawal ---");
        return account.withdraw(amount);
    }

    @Override
    public void transfer(Account fromAccount, Account toAccount, double amount) throws InsufficientFundsException, InvalidAmountException {
        System.out.println("--- Processing transfer ---");

        if (amount <= 0) {
            throw new InvalidAmountException("Transfer amount must be greater than zero.");
        }

        System.out.println("Initiating transfer of " + amount + " from Account ID: " + fromAccount.getAccountId() + " to Account ID: " + toAccount.getAccountId());

        boolean withdrawn = fromAccount.withdraw(amount);
        if (!withdrawn) {
            throw new InsufficientFundsException("Transfer failed. Could not withdraw from source account.");
        }

        try {
            toAccount.deposit(amount);
            System.out.println("Transfer successful. Amount: " + amount);
        } catch (InvalidAmountException e) {
            fromAccount.deposit(amount);
            System.out.println("Transfer failed: " + e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            fromAccount.deposit(amount);
            throw e;
        }
    }

}