package com.bank.tdd;

import com.bank.CreditScoreChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Section E - TDD tests for the Client Credit Score Check.
 * Written before the implementation, from the guidelines (sections 4 and 7).
 */
@DisplayName("Client credit score check")
class CreditScoreCheckTest {

    private CreditScoreChecker checker;

    @BeforeEach
    void setUp() {
        checker = new CreditScoreChecker();
    }

    // Rule 1: account state is checked first
    @ParameterizedTest(name = "CS01 {0} account is rejected")
    @ValueSource(strings = {"Closed", "Suspended", "Unverified"})
    void notVerifiedAccountIsRejected(String status) {
        assertFalse(checker.isApproved(700, 100, status));
    }

    @ParameterizedTest(name = "CS02 {0} account is rejected before the score is validated")
    @ValueSource(strings = {"Closed", "Suspended"})
    void stateIsCheckedBeforeScoreRange(String status) {
        assertFalse(checker.isApproved(200, 100, status));
    }

    // Rule 2: valid score range is 300 to 850 inclusive
    @ParameterizedTest(name = "CS03 score {0} is invalid")
    @ValueSource(ints = {299, 851, 0, -1})
    void scoreOutsideRangeThrows(int score) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> checker.isApproved(score, 100, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    // Rule 3: score threshold for amounts above $500.00
    @ParameterizedTest(name = "CS04 score {0}, amount {1} -> {2}")
    @CsvSource({
            "300, 500.00, true",    // lowest valid score, highest low-value amount
            "599, 500.00, true",
            "300, 500.01, false",
            "599, 500.01, false",   // just below the threshold
            "600, 500.01, true",    // exactly the threshold
            "601, 500.01, true",
            "850, 1000.00, true"    // highest valid score
    })
    void thresholdRule(int score, double amount, boolean expected) {
        assertEquals(expected, checker.isApproved(score, amount, "Verified"));
    }

    @Test
    @DisplayName("CS05 Low score on a high-value request gives the denial message")
    void lowScoreMessage() {
        assertFalse(checker.isApproved(599, 500.01, "Verified"));
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                checker.getLastMessage());
    }

    @Test
    @DisplayName("CS06 An approved request clears the previous denial message")
    void approvalClearsMessage() {
        checker.isApproved(599, 500.01, "Verified");
        assertTrue(checker.isApproved(600, 500.01, "Verified"));
        assertEquals("", checker.getLastMessage());
    }

    @ParameterizedTest(name = "CS07 amount {0} is rejected")
    @ValueSource(doubles = {0, -50})
    void nonPositiveAmountIsRejected(double amount) {
        assertFalse(checker.isApproved(700, amount, "Verified"));
    }
}
