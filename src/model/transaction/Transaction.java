package model.transaction;

import java.time.LocalDateTime;

import java.io.Serializable;

public class Transaction implements Serializable {
    private String transactionId;
    private LocalDateTime timestamp;
    private TransactionType type;
    private double amount;
    private String description;

    public Transaction(String transactionId, TransactionType type, double amount, String description) {
        this.transactionId = transactionId;
        this.timestamp = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.description = description;
    }

    public String getTransactionId() {return transactionId;}
    public LocalDateTime getTimestamp() {return timestamp;}
    public TransactionType getType() {return type;}
    public double getAmount() {return amount;}
    public String getDescription() {return description;}
}
