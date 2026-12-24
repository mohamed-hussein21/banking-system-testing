package com.bank;

/**
 * Client Credit Score Check (Section E - TDD feature).
 */
public class CreditScoreChecker {

    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final int APPROVAL_THRESHOLD = 600;
    private static final double HIGH_VALUE_LIMIT = 500.00;

    private String lastMessage = "";

    public boolean isApproved(int creditScore, double amount, String accountStatus) {
        lastMessage = "";

        // Rule 1: only a Verified account can continue
        if (!"Verified".equals(accountStatus)) {
            return false;
        }

        // Rule 2: the score must be between 300 and 850
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException(
                    "Invalid credit score. Score must be between 300 and 850.");
        }

        if (amount <= 0) {
            return false;
        }

        // Rule 3: amounts above $500.00 need a score of at least 600
        if (amount > HIGH_VALUE_LIMIT && creditScore < APPROVAL_THRESHOLD) {
            lastMessage = "Transaction denied: Credit score below 600 threshold for high-value requests.";
            return false;
        }

        return true;
    }

    /** Reason for the last decision, or an empty string if there is none. */
    public String getLastMessage() {
        return lastMessage;
    }
}
