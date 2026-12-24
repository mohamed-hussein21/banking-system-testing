package com.bank.blackbox;

import com.bank.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountBlackBoxTest {

    @Test
    public void testValidDeposit() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(500);

        assertTrue(result);
        assertEquals(1500.0, account.getBalance(), 0.001);
    }

    @Test
    public void testDepositClosedAccount() {
        Account account = new Account("ACC-1001", 1000, "Closed");

        boolean result = account.deposit(200);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testDepositUnverifiedAccount() {
        Account account = new Account("ACC-1001", 1000, "Unverified");

        boolean result = account.deposit(200);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(1000.0, account.getBalance(), 0.001)
        );
    }

    @Test
    public void testNegativeDeposit() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(-100);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testDepositJustBelowZero() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(-0.01);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testZeroDeposit() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(0);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testDepositJustAboveZero() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.deposit(0.01);

        assertTrue(result);
        assertEquals(1000.01, account.getBalance(), 0.001);
    }

    @Test
    public void testValidWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(300);

        assertTrue(result);
        assertEquals(700.0, account.getBalance(), 0.001);
    }

    @Test
    public void testOverdraftWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(1200);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testWithdrawalEqualBalance() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(1000);

        assertTrue(result);
        assertEquals(0.0, account.getBalance(), 0.001);
    }

    @Test
    public void testSuspendedAccountWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Suspended");

        boolean result = account.withdraw(200);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testClosedAccountWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Closed");

        boolean result = account.withdraw(200);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testZeroWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(0);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testNegativeWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(-100);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testUnverifiedAccountWithdrawal() {
        Account account = new Account("ACC-1001", 1000, "Unverified");

        boolean result = account.withdraw(200);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(1000.0, account.getBalance(), 0.001)
        );
    }
}