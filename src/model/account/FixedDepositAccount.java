package model.account;

import java.util.UUID;
import model.transaction.Transaction;
import model.transaction.TransactionType;

public class FixedDepositAccount extends Account {
    private double interestRate;
    private int durationInMonths;
    private boolean isMatured;

    public FixedDepositAccount(String accountId, String customerId, double startingBalance, String currency, int durationInMonths) {
        super(accountId, customerId, startingBalance, currency);
        this.interestRate = 0.08;
        this.durationInMonths = durationInMonths;
        this.isMatured = false;
    }

    @Override
    public void deposit(double amount) {
        System.out.println("Deposits are not allowed on existing Fixed Deposit accounts.");
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > this.balance) {
            System.out.println("Invalid withdrawal amount.");
            return false;
        }

        if (!isMatured) {
            double penalty = amount * 0.05;
            System.out.println("Warning: Early withdrawal penalty of " + penalty + " applied.");
            this.balance -= (amount + penalty);
        } else {
            this.balance -= amount;
        }

        String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
        this.addTransaction(new Transaction(txId, TransactionType.WITHDRAWAL, amount, "Withdrawal from Fixed Deposit"));
        System.out.println("Withdrew: " + amount + ". Remaining Balance: " + this.balance);
        return true;
    }

    public void matureAccount() {
        this.isMatured = true;
        System.out.println("Fixed Deposit Account " + getAccountId() + " has reached maturity after " + durationInMonths + " months at " + (interestRate * 100) + "% interest.");
    }

    public double getInterestRate() {
        return interestRate;
    }

    public int getDurationInMonths() {
        return durationInMonths;
    }
}