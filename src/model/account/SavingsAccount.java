package model.account;

import java.util.UUID;
import model.transaction.Transaction;
import model.transaction.TransactionType;
import exception.InsufficientFundsException;
import exception.InvalidAmountException;

public class SavingsAccount extends Account {

    private double minimumBalance;
    private double interestRate;

    public SavingsAccount(String accountId, String customerId, double startingBalance, String currency) {
        super(accountId, customerId, startingBalance, currency);
        this.minimumBalance = 500.00;
        this.interestRate = 0.04;
    }

    @Override
    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        
        this.balance += amount;

        String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
        Transaction depositTx = new Transaction(txId, TransactionType.DEPOSIT, amount, "Deposit to Savings");
        this.addTransaction(depositTx);
        
        System.out.println("Deposited: " + amount + ". New Balance: " + this.balance);
    }

    @Override
    public boolean withdraw(double amount) throws InsufficientFundsException, InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }

        if ((this.balance - amount) < minimumBalance) {
            throw new InsufficientFundsException("Withdrawal failed. Must maintain a minimum balance of " + minimumBalance);
        }

        this.balance -= amount;

        String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
        Transaction withdrawTx = new Transaction(txId, TransactionType.WITHDRAWAL, amount, "Withdrawal from Savings");
        this.addTransaction(withdrawTx);
        
        System.out.println("Withdrew: " + amount + ". New Balance: " + this.balance);
        return true;
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }

    public double getInterestRate() {
        return interestRate;
    }
}