package com.bank.mutation;

import com.bank.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountMutationTest {

    // 1: Valid Deposit
    @Test
    public void testValidDeposit() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(500);

        assertTrue(result);
        assertEquals(1500, account.getBalance(), 0.001);
    }

    // 2: Zero Deposit
    @Test
    public void testZeroDeposit() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(0);

        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    // 3: Negative Deposit
    @Test
    public void testNegativeDeposit() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(-100);

        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    // 4: Closed Account Deposit
    @Test
    public void testClosedAccountDeposit() {
        Account account = new Account("ACC-1001", 1000, "Closed");

        boolean result = account.deposit(200);

        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    // 5: Valid Withdrawal
    @Test
    public void testValidWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(300);

        assertTrue(result);
        assertEquals(700, account.getBalance(), 0.001);
    }

    // 6: Overdraft Withdrawal
    @Test
    public void testOverdraftWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(1200);

        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    // 7: Suspended Account Withdrawal
    @Test
    public void testSuspendedAccountWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Suspended");

        boolean result = account.withdraw(200);

        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    // 8: Closed Account Withdrawal
    @Test
    public void testClosedAccountWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Closed");

        boolean result = account.withdraw(200);

        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    // 9: Withdrawal Equal to Balance
    @Test
    public void testWithdrawalEqualBalance() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(1000);

        assertTrue(result);
        assertEquals(0, account.getBalance(), 0.001);
    }

    // 10: Zero Withdrawal
    @Test
    public void testZeroWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(0);

        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    // 11: Negative Withdrawal
    @Test
    public void testNegativeWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(-100);

        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }
}