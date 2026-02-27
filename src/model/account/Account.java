package model.account;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import exception.InsufficientFundsException;
import exception.InvalidAmountException;
import model.transaction.Transaction;

public abstract class Account implements Serializable {
    private String accountId;
    private String customerId;
    protected double balance;
    private String currency;

    protected List<Transaction> transactionHistory;

    public Account(String accountId, String customerId, double startingBalance, String currency) {
        this.accountId = accountId;
        this.customerId = customerId;
        this.balance = startingBalance;
        this.currency = currency;
        this.transactionHistory = new ArrayList<>();
    }

    public abstract void deposit(double amount) throws InvalidAmountException;
    public abstract boolean withdraw(double amount) throws InsufficientFundsException, InvalidAmountException;
    
    public void addTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    public double getBalance(){return balance;}
    public String getAccountId() {return accountId;}
    public String getCustomerId() {return customerId;}
    public String getCurrency() {return currency;}
}
