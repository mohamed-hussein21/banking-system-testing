package com.bank.whitebox;

import com.bank.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountWhiteBoxTest {

    // 1: A = True, B = Not evaluated
    @Test
    public void testDepositClosedBranch() {
        Account account = new Account("ACC-1001", 1000, "Closed");

        boolean result = account.deposit(500);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // 2: A = False, B = False
    @Test
    public void testDepositSuccessBranch() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(500);

        assertTrue(result);
        assertEquals(1500.0, account.getBalance(), 0.001);
    }

    // 3: A = False, B = True
    @Test
    public void testDepositInvalidAmountBranch() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(-100);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // 4: A = True
    @Test
    public void testWithdrawalClosedBranch() {
        Account account = new Account("ACC-1001", 1000, "Closed");

        boolean result = account.withdraw(300);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // 5: A = False, B = True
    @Test
    public void testWithdrawalSuspendedBranch() {
        Account account = new Account("ACC-1001", 1000, "Suspended");

        boolean result = account.withdraw(300);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // 6: A = False, B = False, C = True
    @Test
    public void testWithdrawalInvalidAmountBranch() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(-100);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // 7: A = False, B = False, C = False, D = True
    @Test
    public void testWithdrawalInsufficientBalanceBranch() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(1200);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // 8: A = False, B = False, C = False, D = False
    @Test
    public void testWithdrawalSuccessBranch() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(300);

        assertTrue(result);
        assertEquals(700.0, account.getBalance(), 0.001);
    }


}