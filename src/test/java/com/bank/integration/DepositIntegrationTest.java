package com.bank.integration;

import com.bank.Account;
import com.bank.AccountService;
import com.bank.ClientController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.*;

/**
 * Integration testing of the deposit flow:
 * GUI -> ClientController -> AccountService -> Account.deposit()
 *
 * Part 1 uses the real classes together.
 * Part 2 replaces one layer with a mock to check the calls between layers.
 *
 * Tests assert the behaviour required by the guidelines.
 * Expected failure (documented defect): IT06, Unverified account can deposit.
 */
@DisplayName("Deposit integration tests")
class DepositIntegrationTest {

    private static final String ACC = "ACC-1001";
    private static final String SUCCESS = "Deposit successful";
    private static final String FAILURE = "Deposit failed: Invalid amount or account closed";
    private static final double DELTA = 0.0001;

    /** Minimal deposit form: amount field, button and notification label. */
    static class DepositForm {
        final JTextField amountField = new JTextField();
        final JButton depositButton = new JButton("Deposit");
        final JLabel notification = new JLabel("");

        DepositForm(ClientController controller, String accountNumber) {
            depositButton.addActionListener(e -> notification.setText(
                    controller.handleDeposit(accountNumber, Double.parseDouble(amountField.getText()))));
        }

        String deposit(double amount) {
            amountField.setText(String.valueOf(amount));
            depositButton.doClick();
            return notification.getText();
        }
    }

    @Nested
    @DisplayName("1. Full flow with the real classes")
    class FullFlow {

        private AccountService service;

        @BeforeEach
        void setUp() {
            service = new AccountService();
        }

        private Account register(String status) {
            Account account = new Account(ACC, 1000.0, status);
            service.addAccount(account);
            return account;
        }

        private DepositForm openForm(String accountNumber) {
            return new DepositForm(new ClientController(service), accountNumber);
        }

        @Test
        @DisplayName("IT01 Valid deposit shows success and updates the balance")
        void validDeposit() {
            Account account = register("Verified");
            assertEquals(SUCCESS, openForm(ACC).deposit(200));
            assertEquals(1200.0, account.getBalance(), DELTA);
        }

        @ParameterizedTest(name = "IT02 Deposit of {0} is rejected")
        @ValueSource(doubles = {0, -50})
        void invalidAmount(double amount) {
            Account account = register("Verified");
            assertEquals(FAILURE, openForm(ACC).deposit(amount));
            assertEquals(1000.0, account.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT03 Deposit in a Closed account is rejected")
        void closedAccount() {
            Account account = register("Closed");
            assertEquals(FAILURE, openForm(ACC).deposit(200));
            assertEquals(1000.0, account.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT04 Suspended account can still deposit")
        void suspendedAccount() {
            Account account = register("Suspended");
            assertEquals(SUCCESS, openForm(ACC).deposit(200));
            assertEquals(1200.0, account.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT05 Unknown account number is rejected")
        void unknownAccount() {
            Account account = register("Verified");
            assertEquals(FAILURE, openForm("ACC-9999").deposit(200));
            assertEquals(1000.0, account.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT06 DEFECT Unverified account must not deposit")
        void unverifiedAccount() {
            // Guidelines: no deposits before verification. Current code accepts it -> this test fails.
            Account account = register("Unverified");
            String message = openForm(ACC).deposit(200);
            assertAll(
                    () -> assertEquals(FAILURE, message),
                    () -> assertEquals(1000.0, account.getBalance(), DELTA)
            );
        }

        @Test
        @DisplayName("IT07 Two deposits in a row are both added")
        void twoDeposits() {
            Account account = register("Verified");
            DepositForm form = openForm(ACC);
            assertEquals(SUCCESS, form.deposit(200));
            assertEquals(SUCCESS, form.deposit(50.5));
            assertEquals(1250.5, account.getBalance(), DELTA);
        }
    }

    @Nested
    @DisplayName("2. Calls between layers with mocks")
    @ExtendWith(MockitoExtension.class)
    class WithMocks {

        @Mock
        private AccountService mockService;

        @Mock
        private Account mockAccount;

        @Test
        @DisplayName("IT08 Controller calls the service once and reports success")
        void controllerReportsSuccess() {
            when(mockService.processDeposit(ACC, 200)).thenReturn(true);
            DepositForm form = new DepositForm(new ClientController(mockService), ACC);
            assertEquals(SUCCESS, form.deposit(200));
            verify(mockService, times(1)).processDeposit(ACC, 200);
            verifyNoMoreInteractions(mockService);
        }

        @Test
        @DisplayName("IT09 Controller reports failure when the service rejects")
        void controllerReportsFailure() {
            when(mockService.processDeposit(ACC, 200)).thenReturn(false);
            DepositForm form = new DepositForm(new ClientController(mockService), ACC);
            assertEquals(FAILURE, form.deposit(200));
            verify(mockService, times(1)).processDeposit(ACC, 200);
        }

        @Test
        @DisplayName("IT10 Service forwards the amount to Account.deposit() once")
        void serviceCallsAccountDeposit() {
            when(mockAccount.getAccountNumber()).thenReturn(ACC);
            when(mockAccount.deposit(200)).thenReturn(true);
            AccountService service = new AccountService();
            service.addAccount(mockAccount);
            assertTrue(service.processDeposit(ACC, 200));
            verify(mockAccount, times(1)).deposit(200);
        }

        @Test
        @DisplayName("IT11 Account.deposit() is never called for another account number")
        void serviceSkipsOtherAccounts() {
            when(mockAccount.getAccountNumber()).thenReturn(ACC);
            AccountService service = new AccountService();
            service.addAccount(mockAccount);
            assertFalse(service.processDeposit("ACC-9999", 200));
            verify(mockAccount, never()).deposit(anyDouble());
        }
    }
}
