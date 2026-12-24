package com.bank.state;

import com.bank.Account;
import com.bank.AccountService;
import com.bank.ClientController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Section D - State-Based Testing of the Account lifecycle.
 *
 * Model (guidelines, section 3 - State Transition Matrix):
 *
 *   [Initial] --Register--> Unverified
 *   Unverified --AdminVerify--> Verified        (code trigger: "Verify")
 *   Unverified --AdminReject--> Closed          (code trigger: "AdminAction")
 *   Verified   --Violation----> Suspended
 *   Verified   --AdminClose---> Closed          (code trigger: "AdminAction")
 *   Suspended  --Appeal-------> Verified
 *   Suspended  --AdminClose---> Closed          (code trigger: "AdminAction")
 *   Closed     : terminal, every transition and operation blocked
 *
 * Allowed operations per state (guidelines):
 *   Unverified : no deposits or withdrawals
 *   Verified   : everything
 *   Suspended  : withdraw + transfer locked (deposit button stays enabled in the UI spec)
 *   Closed     : everything blocked
 *
 * Code under test: Account.updateStatus(trigger), deposit, withdraw,
 * transfer(target, amount, limit) and ClientController messages.
 *
 * Tests assert the CORRECT behaviour from the guidelines, so a test fails when
 * the code has a bug. Expected failures (documented defects):
 *   DEFECT-1, DEFECT-2, DEFECT-3 (Unverified account can deposit / withdraw / transfer)
 * DEFECT-4, DEFECT-5 and DEFECT-6 pass: they record observations about the current code.
 */
@DisplayName("Account state transition tests")
class AccountStateTransitionTest {

    private static final double START = 1000.0;
    private static final double LIMIT = 1000.0;
    private static final double DELTA = 0.0001;

    private static Account account(String status) {
        return new Account("ACC-1001", START, status);
    }

    // ---------------------------------------------------------------
    // 1. Valid transitions - one test per arrow in the diagram
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("1. Valid transitions")
    class ValidTransitions {

        @Test
        @DisplayName("ST01 Unverified --Verify--> Verified")
        void unverified_verify_toVerified() {
            Account a = account("Unverified");
            a.updateStatus("Verify");
            assertEquals("Verified", a.getStatus());
        }

        @Test
        @DisplayName("ST02 Unverified --AdminAction (AdminReject)--> Closed")
        void unverified_adminReject_toClosed() {
            Account a = account("Unverified");
            a.updateStatus("AdminAction");
            assertEquals("Closed", a.getStatus());
        }

        @Test
        @DisplayName("ST03 Verified --Violation--> Suspended")
        void verified_violation_toSuspended() {
            Account a = account("Verified");
            a.updateStatus("Violation");
            assertEquals("Suspended", a.getStatus());
        }

        @Test
        @DisplayName("ST04 Verified --AdminAction (AdminClose)--> Closed")
        void verified_adminClose_toClosed() {
            Account a = account("Verified");
            a.updateStatus("AdminAction");
            assertEquals("Closed", a.getStatus());
        }

        @Test
        @DisplayName("ST05 Suspended --Appeal--> Verified")
        void suspended_appeal_toVerified() {
            Account a = account("Suspended");
            a.updateStatus("Appeal");
            assertEquals("Verified", a.getStatus());
        }

        @Test
        @DisplayName("ST06 Suspended --AdminAction (AdminClose)--> Closed")
        void suspended_adminClose_toClosed() {
            Account a = account("Suspended");
            a.updateStatus("AdminAction");
            assertEquals("Closed", a.getStatus());
        }
    }

    // ---------------------------------------------------------------
    // 2. Full transition matrix: 4 states x 5 triggers
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("2. State transition matrix")
    class TransitionMatrix {

        @ParameterizedTest(name = "ST-M {0} + {1} -> {2}")
        @CsvSource({
                // current,    trigger,     expected
                "Unverified,  Verify,      Verified",
                "Unverified,  Violation,   Unverified",   // illegal -> no change
                "Unverified,  AdminAction, Closed",
                "Unverified,  Appeal,      Unverified",   // illegal -> no change
                "Unverified,  Unknown,     Unverified",
                "Verified,    Verify,      Verified",     // illegal -> no change
                "Verified,    Violation,   Suspended",
                "Verified,    AdminAction, Closed",
                "Verified,    Appeal,      Verified",     // illegal -> no change
                "Verified,    Unknown,     Verified",
                "Suspended,   Verify,      Suspended",    // illegal -> no change
                "Suspended,   Violation,   Suspended",    // illegal -> no change
                "Suspended,   AdminAction, Closed",
                "Suspended,   Appeal,      Verified",
                "Suspended,   Unknown,     Suspended",
                "Closed,      Verify,      Closed",       // terminal
                "Closed,      Violation,   Closed",       // terminal
                "Closed,      AdminAction, Closed",       // terminal
                "Closed,      Appeal,      Closed",       // terminal (guideline example)
                "Closed,      Unknown,     Closed"
        })
        void transitionMatrix(String current, String trigger, String expected) {
            Account a = account(current);
            a.updateStatus(trigger);
            assertEquals(expected, a.getStatus());
        }

        @Test
        @DisplayName("ST07 Illegal transition does not change the balance")
        void illegalTransition_keepsBalance() {
            Account a = account("Closed");
            a.updateStatus("Appeal");
            assertEquals("Closed", a.getStatus());
            assertEquals(START, a.getBalance(), DELTA);
        }
    }

    // ---------------------------------------------------------------
    // 3. State-dependent operations (Account level)
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("3. Operations allowed in each state")
    class OperationsPerState {

        @ParameterizedTest(name = "{0} + deposit(200) -> {1}, balance {2}")
        @CsvSource({
                "Verified,   true,  1200",
                "Suspended,  true,  1200",   // deposit not locked in Suspended
                "Closed,     false, 1000"    // illegal: deposit in Closed
        })
        void depositPerState(String state, boolean expected, double balanceAfter) {
            Account a = account(state);
            assertEquals(expected, a.deposit(200));
            assertEquals(balanceAfter, a.getBalance(), DELTA);
        }

        @ParameterizedTest(name = "{0} + withdraw(300) -> {1}, balance {2}")
        @CsvSource({
                "Verified,   true,  700",
                "Suspended,  false, 1000",   // illegal: withdraw in Suspended
                "Closed,     false, 1000"    // illegal: withdraw in Closed
        })
        void withdrawPerState(String state, boolean expected, double balanceAfter) {
            Account a = account(state);
            assertEquals(expected, a.withdraw(300));
            assertEquals(balanceAfter, a.getBalance(), DELTA);
        }

        @ParameterizedTest(name = "source {0} -> target {1}: transfer(200) -> {2}")
        @CsvSource({
                // source,    target,     expected, sourceAfter, targetAfter
                "Verified,   Verified,   true,     800,         1200",
                "Suspended,  Verified,   false,    1000,        1000",  // source suspended
                "Closed,     Verified,   false,    1000,        1000",  // source closed
                "Verified,   Closed,     false,    1000,        1000",  // target closed
                "Verified,   Suspended,  true,     800,         1200"   // suspended target can receive
        })
        void transferPerState(String src, String tgt, boolean expected, double srcAfter, double tgtAfter) {
            Account source = new Account("ACC-1001", START, src);
            Account target = new Account("ACC-2002", START, tgt);
            assertEquals(expected, source.transfer(target, 200, LIMIT));
            assertEquals(srcAfter, source.getBalance(), DELTA);
            assertEquals(tgtAfter, target.getBalance(), DELTA);
        }

        @ParameterizedTest(name = "Verified transfer({0}) with $1000 limit -> {1}")
        @CsvSource({
                "1000,    true",    // boundary: exactly the limit
                "1000.01, false",   // just above the limit
                "0,       false",
                "-50,     false"
        })
        void transferLimitInVerified(double amount, boolean expected) {
            Account source = new Account("ACC-1001", 5000, "Verified");
            Account target = account("Verified");
            assertEquals(expected, source.transfer(target, amount, LIMIT));
        }

        @Test
        @DisplayName("ST08 Transfer to null target fails")
        void transferToNullTarget_fails() {
            Account a = account("Verified");
            assertFalse(a.transfer(null, 100, LIMIT));
            assertEquals(START, a.getBalance(), DELTA);
        }
    }

    // ---------------------------------------------------------------
    // 4. Scenarios through the controller (GUI -> Controller -> Account)
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("4. State scenarios through ClientController")
    class ControllerScenarios {

        private Account acc;
        private Account other;
        private ClientController controller;

        @BeforeEach
        void setUp() {
            AccountService service = new AccountService();
            acc = new Account("ACC-1001", START, "Verified");
            other = new Account("ACC-2002", START, "Verified");
            service.addAccount(acc);
            service.addAccount(other);
            controller = new ClientController(service);
        }

        @Test
        @DisplayName("ST09 Suspended account tries a withdrawal -> failure message")
        void suspendedWithdrawal_fails() {
            acc.updateStatus("Violation");
            assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    controller.handleWithdrawal("ACC-1001", 100));
            assertEquals(START, acc.getBalance(), DELTA);
        }

        @Test
        @DisplayName("ST10 Suspended account tries a transfer -> failure message")
        void suspendedTransfer_fails() {
            acc.updateStatus("Violation");
            assertTrue(controller.handleTransfer("ACC-1001", "ACC-2002", 100).startsWith("Transfer failed"));
            assertEquals(START, other.getBalance(), DELTA);
        }

        @Test
        @DisplayName("ST11 Closed account tries a deposit -> failure message")
        void closedDeposit_fails() {
            acc.updateStatus("AdminAction");
            assertEquals("Deposit failed: Invalid amount or account closed",
                    controller.handleDeposit("ACC-1001", 100));
        }

        @Test
        @DisplayName("ST12 After Appeal the client can withdraw again")
        void appealRestoresWithdrawal() {
            acc.updateStatus("Violation");
            assertTrue(controller.handleWithdrawal("ACC-1001", 100).startsWith("Withdrawal failed"));
            acc.updateStatus("Appeal");
            assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 100));
            assertEquals(900.0, acc.getBalance(), DELTA);
        }
    }

    // ---------------------------------------------------------------
    // 5. Lifecycle paths
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("5. Lifecycle paths")
    class LifecyclePaths {

        @Test
        @DisplayName("ST13 Unverified -> Verified -> Suspended -> Verified -> Closed")
        void fullLifecycle() {
            Account a = account("Unverified");

            a.updateStatus("Verify");
            assertEquals("Verified", a.getStatus());
            assertTrue(a.deposit(500));          // 1500
            assertTrue(a.withdraw(200));         // 1300

            a.updateStatus("Violation");
            assertEquals("Suspended", a.getStatus());
            assertFalse(a.withdraw(100));

            a.updateStatus("Appeal");
            assertEquals("Verified", a.getStatus());
            assertTrue(a.withdraw(300));         // 1000

            a.updateStatus("AdminAction");
            assertEquals("Closed", a.getStatus());
            assertFalse(a.deposit(100));
            assertFalse(a.withdraw(100));

            a.updateStatus("Appeal");            // cannot leave Closed
            a.updateStatus("Verify");
            assertEquals("Closed", a.getStatus());
            assertEquals(1000.0, a.getBalance(), DELTA);
        }

        @Test
        @DisplayName("ST14 Suspend / Appeal loop three times")
        void suspendAppealLoop() {
            Account a = account("Verified");
            for (int i = 0; i < 3; i++) {
                a.updateStatus("Violation");
                assertFalse(a.withdraw(100));
                a.updateStatus("Appeal");
                assertTrue(a.withdraw(100));
            }
            assertEquals("Verified", a.getStatus());
            assertEquals(700.0, a.getBalance(), DELTA);
        }

        @Test
        @DisplayName("ST15 Unverified --AdminAction--> Closed is terminal")
        void rejectedRegistration_isTerminal() {
            Account a = account("Unverified");
            a.updateStatus("AdminAction");
            a.updateStatus("Verify");
            assertEquals("Closed", a.getStatus());
            assertFalse(a.deposit(100));
        }
    }

    // ---------------------------------------------------------------
    // 6. Defects found: code vs. guidelines
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("6. Defects found (code vs. guidelines)")
    class Defects {

        @Test
        @DisplayName("DEFECT-1 Unverified account must not deposit (guideline: no deposits)")
        void DEFECT_unverifiedCanDeposit() {
            // Expected by guidelines: false. Current code returns true -> this test fails.
            Account a = account("Unverified");
            assertFalse(a.deposit(100));
        }

        @Test
        @DisplayName("DEFECT-2 Unverified account must not withdraw (guideline: no withdrawals)")
        void DEFECT_unverifiedCanWithdraw() {
            // Expected by guidelines: false. Current code returns true -> this test fails.
            Account a = account("Unverified");
            assertFalse(a.withdraw(100));
        }

        @Test
        @DisplayName("DEFECT-3 Unverified account must not transfer")
        void DEFECT_unverifiedCanTransfer() {
            // Expected: false (no operations before verification). Current code returns true -> fails.
            Account a = account("Unverified");
            assertFalse(a.transfer(account("Verified"), 100, LIMIT));
        }

        @Test
        @DisplayName("DEFECT-4 Guideline trigger names AdminVerify / AdminClose are ignored")
        void DEFECT_guidelineTriggerNamesIgnored() {
            // Guidelines name the events AdminVerify, AdminReject, AdminClose.
            // Code only understands Verify / AdminAction, so these do nothing.
            Account a = account("Unverified");
            a.updateStatus("AdminVerify");
            assertEquals("Unverified", a.getStatus());
            Account b = account("Verified");
            b.updateStatus("AdminClose");
            assertEquals("Verified", b.getStatus());
        }

        @Test
        @DisplayName("DEFECT-5 updateStatus(null) throws NullPointerException")
        void DEFECT_nullTriggerThrows() {
            // Expected: invalid trigger is ignored. Actual: NPE from switch on null.
            Account a = account("Verified");
            assertThrows(NullPointerException.class, () -> a.updateStatus(null));
        }

        @Test
        @DisplayName("DEFECT-6 setStatus() bypasses the state machine (Closed -> Verified)")
        void DEFECT_setStatusBypassesStateMachine() {
            // Guidelines: Closed is terminal. setStatus is public and has no guard.
            Account a = account("Closed");
            a.setStatus("Verified");
            assertEquals("Verified", a.getStatus());
            assertTrue(a.deposit(100));
        }
    }
}
