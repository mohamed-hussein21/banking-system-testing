package com.bank.blackbox;

import com.bank.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.bank.AccountService;
import com.bank.ClientController;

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

    @Test
    public void testWithdrawalJustBelowZero() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(-0.01);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testWithdrawalJustAboveZero() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(0.01);

        assertTrue(result);
        assertEquals(999.99, account.getBalance(), 0.001);
    }

    @Test
    public void testWithdrawalJustBelowBalance() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(999.99);

        assertTrue(result);
        assertEquals(0.01, account.getBalance(), 0.001);
    }

    @Test
    public void testWithdrawalJustAboveBalance() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        boolean result = account.withdraw(1000.01);

        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    public void testValidTransfer() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 300, 1000);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(1700.0, source.getBalance(), 0.001),
                () -> assertEquals(800.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testNegativeTransfer() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, -100, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testZeroTransfer() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 0, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferExceedingLimit() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 1200, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferInsufficientBalance() {
        Account source = new Account("ACC-1001", 500, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 600, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(500.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferJustBelowZero() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, -0.01, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferJustAboveZero() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 0.01, 1000);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(1999.99, source.getBalance(), 0.001),
                () -> assertEquals(500.01, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferJustBelowLimit() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 999.99, 1000);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(1000.01, source.getBalance(), 0.001),
                () -> assertEquals(1499.99, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferEqualLimit() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 1000, 1000);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(1000.0, source.getBalance(), 0.001),
                () -> assertEquals(1500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferJustAboveLimit() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 1000.01, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferJustBelowBalance() {
        Account source = new Account("ACC-1001", 500, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 499.99, 1000);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(0.01, source.getBalance(), 0.001),
                () -> assertEquals(999.99, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferEqualBalance() {
        Account source = new Account("ACC-1001", 500, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 500, 1000);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(0.0, source.getBalance(), 0.001),
                () -> assertEquals(1000.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferJustAboveBalance() {
        Account source = new Account("ACC-1001", 500, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 500.01, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(500.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferFromSuspendedAccount() {
        Account source = new Account("ACC-1001", 2000, "Suspended");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 300, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferFromClosedAccount() {
        Account source = new Account("ACC-1001", 2000, "Closed");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 300, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferFromUnverifiedAccount() {
        Account source = new Account("ACC-1001", 2000, "Unverified");
        Account target = new Account("ACC-1002", 500, "Verified");

        boolean result = source.transfer(target, 300, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testTransferToClosedAccount() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Closed");

        boolean result = source.transfer(target, 300, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000.0, source.getBalance(), 0.001),
                () -> assertEquals(500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testDailyTransferEqualLimit() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        AccountService service = new AccountService();
        service.addAccount(source);
        service.addAccount(target);

        ClientController controller = new ClientController(service);

        String firstResult = controller.handleTransfer(
                "ACC-1001", "ACC-1002", 600);

        assertAll(
                () -> assertEquals("Transfer successful", firstResult),
                () -> assertEquals(1400.0, source.getBalance(), 0.001),
                () -> assertEquals(1100.0, target.getBalance(), 0.001)
        );

        String secondResult = controller.handleTransfer(
                "ACC-1001", "ACC-1002", 400);

        assertAll(
                () -> assertEquals("Transfer successful", secondResult),
                () -> assertEquals(1000.0, source.getBalance(), 0.001),
                () -> assertEquals(1500.0, target.getBalance(), 0.001)
        );
    }

    @Test
    public void testExceedingDailyTransferLimit() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 500, "Verified");

        AccountService service = new AccountService();
        service.addAccount(source);
        service.addAccount(target);

        ClientController controller = new ClientController(service);

        String firstResult = controller.handleTransfer(
                "ACC-1001", "ACC-1002", 600);

        assertAll(
                () -> assertEquals("Transfer successful", firstResult),
                () -> assertEquals(1400.0, source.getBalance(), 0.001),
                () -> assertEquals(1100.0, target.getBalance(), 0.001)
        );

        String secondResult = controller.handleTransfer(
                "ACC-1001", "ACC-1002", 500);

        assertAll(
                () -> assertTrue(secondResult.startsWith("Transfer failed")),
                () -> assertEquals(1400.0, source.getBalance(), 0.001),
                () -> assertEquals(1100.0, target.getBalance(), 0.001)
        );
    }
}