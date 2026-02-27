package service;

import exception.SuspiciousTransactionException;

public class FraudDetectionService {
    private static final double LARGE_TRANSACTION_LIMIT = 100000.00;

    public static void checkFraud(double amount) throws SuspiciousTransactionException {
        if (amount >= LARGE_TRANSACTION_LIMIT) {
            throw new SuspiciousTransactionException("Transaction flagged as suspicious: Amount exceeds " + LARGE_TRANSACTION_LIMIT);
        }
    }

    public void checkForFraud(double amount) throws SuspiciousTransactionException {
        checkFraud(amount);
    }
}
