package model.account;

import java.util.UUID;
import model.transaction.Transaction;
import model.transaction.TransactionType;

public class CheckingAccount extends Account {
    private double overdraftLimit;

    public CheckingAccount(String accountId, String customerId, double startingBalance, String currency, double overdraftLimit) {
        super(accountId, customerId, startingBalance, currency);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
            this.addTransaction(new Transaction(txId, TransactionType.DEPOSIT, amount, "Deposit to Checking"));
            System.out.println("Deposited: " + amount + ". New Balance: " + this.balance);
        }
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && (this.balance + this.overdraftLimit) >= amount) {
            this.balance -= amount;
            String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
            this.addTransaction(new Transaction(txId, TransactionType.WITHDRAWAL, amount, "Withdrawal from Checking"));
            System.out.println("Withdrew: " + amount + ". New Balance: " + this.balance);
            return true;
        } else {
            System.out.println("Withdrawal failed. Amount exceeds balance and overdraft limit of " + overdraftLimit);
            return false;
        }
    }
    
    public double getOverdraftLimit() { return overdraftLimit; }
}