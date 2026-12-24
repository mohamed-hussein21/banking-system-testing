package com.bank.ui;

import com.bank.Account;
import com.bank.AccountService;
import com.bank.ClientController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Section C - UI Testing of Page 2: Client Dashboard (guidelines, section 2).
 *
 * Required elements:
 *   Account Summary Card : Client Name, Account Number, Current Balance,
 *                          Status Label (Green = Verified, Orange = Suspended, Red = Closed)
 *   Transaction Panel    : Amount input, Deposit, Withdraw, Transfer + Target Account input
 *   Notification Box
 *
 * State-dependent behaviour:
 *   Verified   -> all buttons enabled
 *   Suspended  -> Withdraw and Transfer disabled, direct (automated) invocation must fail
 *   Closed     -> all transaction buttons disabled
 *   Unverified -> no deposits or withdrawals (state description) -> all disabled
 *
 * Input validation: negative, zero or non-numeric amounts show an inline error and
 * are NOT submitted. Successful transactions update the balance and show a success message.
 *
 * No GUI files are provided, so the dashboard is built here with Swing (no extra
 * dependency) and wired to the real ClientController -> AccountService -> Account.
 * JButton.doClick() plays the role of Selenium's click().
 *
 * Tests assert the CORRECT behaviour, so a bug makes a test fail.
 * Expected failures (documented defects): DEFECT-UI-1, DEFECT-UI-2.
 * DEFECT-UI-3 passes: it records an observation about the current messages.
 */
@DisplayName("Client dashboard UI tests")
class DashboardUiTest {

    static final Color GREEN = new Color(0, 128, 0);
    static final Color ORANGE = new Color(255, 140, 0);
    static final Color RED = new Color(200, 0, 0);

    /** Simulated Client Dashboard (Page 2). */
    static class ClientDashboard extends JPanel {
        final JLabel clientNameLabel = new JLabel();
        final JLabel accountNumberLabel = new JLabel();
        final JLabel balanceLabel = new JLabel();
        final JLabel statusLabel = new JLabel();
        final JTextField amountField = new JTextField();
        final JTextField targetAccountField = new JTextField();
        final JButton depositButton = new JButton("Deposit");
        final JButton withdrawButton = new JButton("Withdraw");
        final JButton transferButton = new JButton("Transfer");
        final JLabel amountErrorLabel = new JLabel(" ");   // inline validation error
        final JLabel notificationLabel = new JLabel(" ");  // notification box / toast

        private final ClientController controller;
        private final Account account;

        ClientDashboard(String clientName, Account account, ClientController controller) {
            super(new GridLayout(0, 2));
            this.account = account;
            this.controller = controller;

            clientNameLabel.setText(clientName);
            accountNumberLabel.setText(account.getAccountNumber());

            add(new JLabel("Client Name")); add(clientNameLabel);
            add(new JLabel("Account Number")); add(accountNumberLabel);
            add(new JLabel("Balance")); add(balanceLabel);
            add(new JLabel("Status")); add(statusLabel);
            add(new JLabel("Amount")); add(amountField);
            add(new JLabel("")); add(amountErrorLabel);
            add(new JLabel("Target Account")); add(targetAccountField);
            add(depositButton); add(withdrawButton);
            add(transferButton); add(notificationLabel);

            depositButton.addActionListener(e -> submit("Deposit"));
            withdrawButton.addActionListener(e -> submit("Withdraw"));
            transferButton.addActionListener(e -> submit("Transfer"));

            refresh();
        }

        /** Re-reads the account and applies the state rules (real-time refresh). */
        void refresh() {
            String status = account.getStatus();
            statusLabel.setText(status);
            statusLabel.setForeground(switch (status) {
                case "Verified" -> GREEN;
                case "Suspended" -> ORANGE;
                case "Closed" -> RED;
                default -> Color.GRAY;
            });
            balanceLabel.setText(String.format(Locale.US, "%.2f", account.getBalance()));

            boolean verified = status.equals("Verified");
            boolean suspended = status.equals("Suspended");
            depositButton.setEnabled(verified || suspended);
            withdrawButton.setEnabled(verified);
            transferButton.setEnabled(verified);
        }

        private void submit(String action) {
            Double amount = validateAmount();
            if (amount == null) return;   // prevent submission
            String accNo = account.getAccountNumber();
            String result;
            switch (action) {
                case "Deposit" -> result = controller.handleDeposit(accNo, amount);
                case "Withdraw" -> result = controller.handleWithdrawal(accNo, amount);
                default -> {
                    String target = targetAccountField.getText().trim();
                    if (target.isEmpty()) {
                        amountErrorLabel.setText("Target account number is required.");
                        return;
                    }
                    result = controller.handleTransfer(accNo, target, amount);
                }
            }
            notificationLabel.setText(result);
            refresh();
        }

        private Double validateAmount() {
            amountErrorLabel.setText(" ");
            String text = amountField.getText().trim();
            if (text.isEmpty()) {
                amountErrorLabel.setText("Amount is required.");
                return null;
            }
            double value;
            try {
                value = Double.parseDouble(text);
            } catch (NumberFormatException ex) {
                amountErrorLabel.setText("Amount must be a number.");
                return null;
            }
            if (value <= 0) {
                amountErrorLabel.setText("Amount must be greater than zero.");
                return null;
            }
            return value;
        }
    }

    private Account account;
    private Account target;
    private ClientController controller;
    private ClientDashboard dashboard;

    @BeforeEach
    void openDashboard() {
        AccountService service = new AccountService();
        account = new Account("ACC-1001", 1000.0, "Verified");
        target = new Account("ACC-2002", 500.0, "Verified");
        service.addAccount(account);
        service.addAccount(target);
        controller = new ClientController(service);
        dashboard = new ClientDashboard("Ahmed Ali", account, controller);
    }

    private void setStatus(String trigger) {
        account.updateStatus(trigger);
        dashboard.refresh();
    }

    private void enter(String amount) {
        dashboard.amountField.setText(amount);
    }

    // ---------------------------------------------------------------
    // 1. Rendering of the Account Summary Card
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("1. Rendering")
    class Rendering {

        @Test
        @DisplayName("UI01 Summary card shows name, account number, balance and status")
        void summaryCard() {
            assertEquals("Ahmed Ali", dashboard.clientNameLabel.getText());
            assertEquals("ACC-1001", dashboard.accountNumberLabel.getText());
            assertEquals("1000.00", dashboard.balanceLabel.getText());
            assertEquals("Verified", dashboard.statusLabel.getText());
        }

        @Test
        @DisplayName("UI02 All transaction controls are visible")
        void controlsVisible() {
            assertTrue(dashboard.amountField.isVisible());
            assertTrue(dashboard.targetAccountField.isVisible());
            assertEquals("Deposit", dashboard.depositButton.getText());
            assertEquals("Withdraw", dashboard.withdrawButton.getText());
            assertEquals("Transfer", dashboard.transferButton.getText());
        }

        @ParameterizedTest(name = "UI03 after {0} the label shows {1}")
        @CsvSource({
                "None,        Verified",
                "Violation,   Suspended",
                "AdminAction, Closed"
        })
        void statusLabelText(String trigger, String expected) {
            setStatus(trigger);
            assertEquals(expected, dashboard.statusLabel.getText());
        }

        @Test
        @DisplayName("UI04 Status label colour: Green / Orange / Red")
        void statusLabelColour() {
            assertEquals(GREEN, dashboard.statusLabel.getForeground());
            setStatus("Violation");
            assertEquals(ORANGE, dashboard.statusLabel.getForeground());
            setStatus("AdminAction");
            assertEquals(RED, dashboard.statusLabel.getForeground());
        }

        @Test
        @DisplayName("UI05 Notification box and inline error are empty on open")
        void emptyOnOpen() {
            assertTrue(dashboard.notificationLabel.getText().isBlank());
            assertTrue(dashboard.amountErrorLabel.getText().isBlank());
        }
    }

    // ---------------------------------------------------------------
    // 2. State-dependent buttons
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("2. Buttons by state")
    class ButtonsByState {

        @ParameterizedTest(name = "UI06 {0} -> deposit={1}, withdraw={2}, transfer={3}")
        @CsvSource({
                "Verified,   true,  true,  true",
                "Suspended,  true,  false, false",
                "Closed,     false, false, false",
                "Unverified, false, false, false"
        })
        void buttonsFollowState(String state, boolean deposit, boolean withdraw, boolean transfer) {
            Account a = new Account("ACC-3003", 100, state);
            ClientDashboard d = new ClientDashboard("Sara", a, controller);
            assertEquals(deposit, d.depositButton.isEnabled(), "Deposit");
            assertEquals(withdraw, d.withdrawButton.isEnabled(), "Withdraw");
            assertEquals(transfer, d.transferButton.isEnabled(), "Transfer");
        }

        @Test
        @DisplayName("UI07 Suspend locks Withdraw and Transfer immediately (real-time refresh)")
        void suspendLocksImmediately() {
            assertTrue(dashboard.withdrawButton.isEnabled());
            setStatus("Violation");
            assertFalse(dashboard.withdrawButton.isEnabled());
            assertFalse(dashboard.transferButton.isEnabled());
        }

        @Test
        @DisplayName("UI08 Suspended: automated invocation of withdraw / transfer still fails")
        void suspendedAutomatedInvocationFails() {
            setStatus("Violation");
            assertTrue(controller.handleWithdrawal("ACC-1001", 100).startsWith("Withdrawal failed"));
            assertTrue(controller.handleTransfer("ACC-1001", "ACC-2002", 100).startsWith("Transfer failed"));
            assertEquals(1000.0, account.getBalance(), 0.0001);
        }

        @Test
        @DisplayName("UI09 Clicking a disabled button does nothing")
        void disabledClickDoesNothing() {
            setStatus("AdminAction");
            enter("100");
            dashboard.withdrawButton.doClick();
            dashboard.depositButton.doClick();
            assertEquals("1000.00", dashboard.balanceLabel.getText());
            assertTrue(dashboard.notificationLabel.getText().isBlank());
        }

        @Test
        @DisplayName("UI10 Appeal re-enables the buttons")
        void appealReEnables() {
            setStatus("Violation");
            setStatus("Appeal");
            assertTrue(dashboard.withdrawButton.isEnabled());
            assertTrue(dashboard.transferButton.isEnabled());
        }
    }

    // ---------------------------------------------------------------
    // 3. Input validation
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("3. Input validation")
    class InputValidation {

        @ParameterizedTest(name = "UI11 amount \"{0}\" -> \"{1}\"")
        @CsvSource({
                "'',    Amount is required.",
                "'  ',  Amount is required.",
                "abc,   Amount must be a number.",
                "12a,   Amount must be a number.",
                "0,     Amount must be greater than zero.",
                "-50,   Amount must be greater than zero."
        })
        void invalidAmountShowsInlineError(String input, String message) {
            enter(input);
            dashboard.depositButton.doClick();
            assertEquals(message, dashboard.amountErrorLabel.getText());
            assertTrue(dashboard.notificationLabel.getText().isBlank(), "must not be submitted");
            assertEquals("1000.00", dashboard.balanceLabel.getText());
        }

        @Test
        @DisplayName("UI12 Invalid withdraw amount is not submitted")
        void invalidWithdrawNotSubmitted() {
            enter("-10");
            dashboard.withdrawButton.doClick();
            assertEquals("Amount must be greater than zero.", dashboard.amountErrorLabel.getText());
            assertTrue(dashboard.notificationLabel.getText().isBlank());
        }

        @Test
        @DisplayName("UI13 Transfer without target account shows an error")
        void transferNeedsTarget() {
            enter("100");
            dashboard.transferButton.doClick();
            assertEquals("Target account number is required.", dashboard.amountErrorLabel.getText());
            assertEquals("1000.00", dashboard.balanceLabel.getText());
        }

        @Test
        @DisplayName("UI14 Error clears after a valid entry")
        void errorClears() {
            enter("abc");
            dashboard.depositButton.doClick();
            enter("100");
            dashboard.depositButton.doClick();
            assertTrue(dashboard.amountErrorLabel.getText().isBlank());
        }
    }

    // ---------------------------------------------------------------
    // 4. Notifications and balance refresh
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("4. Notifications")
    class Notifications {

        @Test
        @DisplayName("UI15 Deposit -> 'Deposit successful' and balance updated")
        void depositSuccess() {
            enter("250");
            dashboard.depositButton.doClick();
            assertEquals("Deposit successful", dashboard.notificationLabel.getText());
            assertEquals("1250.00", dashboard.balanceLabel.getText());
        }

        @Test
        @DisplayName("UI16 Withdraw -> 'Withdrawal successful' and balance updated")
        void withdrawSuccess() {
            enter("400");
            dashboard.withdrawButton.doClick();
            assertEquals("Withdrawal successful", dashboard.notificationLabel.getText());
            assertEquals("600.00", dashboard.balanceLabel.getText());
        }

        @Test
        @DisplayName("UI17 Withdraw more than balance -> failure message")
        void overdraft() {
            enter("1500");
            dashboard.withdrawButton.doClick();
            assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    dashboard.notificationLabel.getText());
            assertEquals("1000.00", dashboard.balanceLabel.getText());
        }

        @Test
        @DisplayName("UI18 Transfer -> 'Transfer successful', both balances updated")
        void transferSuccess() {
            enter("300");
            dashboard.targetAccountField.setText("ACC-2002");
            dashboard.transferButton.doClick();
            assertEquals("Transfer successful", dashboard.notificationLabel.getText());
            assertEquals("700.00", dashboard.balanceLabel.getText());
            assertEquals(800.0, target.getBalance(), 0.0001);
        }

        @Test
        @DisplayName("UI19 Transfer to unknown account -> 'Account not found'")
        void transferUnknownTarget() {
            enter("100");
            dashboard.targetAccountField.setText("ACC-9999");
            dashboard.transferButton.doClick();
            assertEquals("Transfer failed: Account not found", dashboard.notificationLabel.getText());
        }

        @ParameterizedTest(name = "UI20 transfer {0} -> success={1}")
        @CsvSource({
                "1000,    true",    // exactly the $1,000 limit
                "1000.01, false"    // above the limit
        })
        void transferLimitBoundary(String amount, boolean success) {
            account.deposit(5000);
            dashboard.refresh();
            enter(amount);
            dashboard.targetAccountField.setText("ACC-2002");
            dashboard.transferButton.doClick();
            assertEquals(success, dashboard.notificationLabel.getText().equals("Transfer successful"));
        }
    }

    // ---------------------------------------------------------------
    // 5. UI defects found (code vs. guidelines)
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("5. Defects found")
    class Defects {

        @Test
        @DisplayName("DEFECT-UI-1 Transfer limit message must end with '($1,000.00)'")
        void DEFECT_limitMessageFormat() {
            // Guidelines: 'Transfer failed: Check status, balance, or transfer limit ($1,000.00)'
            account.deposit(5000);
            enter("1500");
            dashboard.targetAccountField.setText("ACC-2002");
            dashboard.transferButton.doClick();
            // Current code prints "($1000.0)" -> this test fails.
            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                    dashboard.notificationLabel.getText());
        }

        @Test
        @DisplayName("DEFECT-UI-2 Daily limit: second $600 transfer on the same day must fail")
        void DEFECT_dailyLimitNotEnforced() {
            // Guidelines: $1,000 per transaction AND per day. Second transfer must fail.
            // Current code has no per-day total, so it succeeds -> this test fails.
            account.deposit(5000);
            dashboard.targetAccountField.setText("ACC-2002");
            enter("600");
            dashboard.transferButton.doClick();
            assertEquals("Transfer successful", dashboard.notificationLabel.getText());
            enter("600");
            dashboard.transferButton.doClick();
            assertTrue(dashboard.notificationLabel.getText().startsWith("Transfer failed"),
                    "second transfer exceeds the $1,000 daily limit");
        }

        @Test
        @DisplayName("DEFECT-UI-3 Deposit failure message says 'account closed' even for a bad amount")
        void DEFECT_genericDepositMessage() {
            // A negative amount bypassing the UI gets the same message as a closed account,
            // so the user cannot tell which problem happened.
            assertEquals("Deposit failed: Invalid amount or account closed",
                    controller.handleDeposit("ACC-1001", -5));
        }
    }
}
