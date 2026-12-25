package com.bank.whitebox;

import com.bank.TransactionProcessor;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TransactionProcessorWhiteBoxTest {

    // 9: A = True
    @Test
    public void testClosedAccountBranch() {
        boolean result =
                TransactionProcessor.validateTransactionMetrics(
                        300, 1000, "Closed", 700);

        assertFalse(result);
    }

    // 10: A = False, B = True
    @Test
    public void testInvalidAmountBranch() {
        boolean result =
                TransactionProcessor.validateTransactionMetrics(
                        -100, 1000, "Verified", 700);

        assertFalse(result);
    }

    // 11: A = F, B = F, C = T, D = T
    @Test
    public void testSuspendedHighAmountBranch() {
        boolean result =
                TransactionProcessor.validateTransactionMetrics(
                        200, 1000, "Suspended", 700);

        assertFalse(result);
    }

    // 12: A = F, B = F, C = T, D = F, E = F
    @Test
    public void testSuspendedLowAmountBranch() {
        boolean result =
                TransactionProcessor.validateTransactionMetrics(
                        50, 1000, "Suspended", 700);

        assertTrue(result);
    }

    // 13: A = F, B = F, C = F, E = T, F = T
    @Test
    public void testLowCreditHighAmountBranch() {
        boolean result =
                TransactionProcessor.validateTransactionMetrics(
                        600, 1000, "Verified", 550);

        assertFalse(result);
    }

    // 14: A = F, B = F, C = F, E = T, F = F
    @Test
    public void testLowCreditLowAmountBranch() {
        boolean result =
                TransactionProcessor.validateTransactionMetrics(
                        300, 1000, "Verified", 550);

        assertTrue(result);
    }
}