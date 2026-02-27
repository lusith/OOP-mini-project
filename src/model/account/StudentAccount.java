package model.account;

import java.util.UUID;
import model.transaction.Transaction;
import model.transaction.TransactionType;

public class StudentAccount extends Account {
    private double withdrawalLimitPerTx;

    public StudentAccount(String accountId, String customerId, double startingBalance, String currency) {
        super(accountId, customerId, startingBalance, currency);
        this.withdrawalLimitPerTx = 20000.00;
    }

    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
            this.addTransaction(new Transaction(txId, TransactionType.DEPOSIT, amount, "Deposit to Student Account"));
            System.out.println("Deposited: " + amount + ". New Balance: " + this.balance);
        }
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount > withdrawalLimitPerTx) {
            System.out.println("Withdrawal failed. Exceeds student transaction limit of " + withdrawalLimitPerTx);
            return false;
        }
        
        if (amount > 0 && this.balance >= amount) {
            this.balance -= amount;
            String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
            this.addTransaction(new Transaction(txId, TransactionType.WITHDRAWAL, amount, "Withdrawal from Student Account"));
            System.out.println("Withdrew: " + amount + ". New Balance: " + this.balance);
            return true;
        } else {
            System.out.println("Withdrawal failed. Insufficient funds.");
            return false;
        }
    }
}