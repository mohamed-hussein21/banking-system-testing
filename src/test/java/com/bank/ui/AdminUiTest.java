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

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Section C - UI Testing of Page 3: Admin Approval and Account Management
 * (guidelines, section 2, with the state matrix of section 3).
 *
 * Runs against the real AdminDashboard -> AccountService -> Account.
 * JButton.doClick() plays the role of Selenium's click(); like a real user it does
 * nothing on a disabled button. applyTrigger() plays the role of an automated call.
 *
 * Trigger names in the code vs. the guidelines:
 *   Verify = AdminVerify, AdminAction = AdminReject / AdminClose.
 */
@DisplayName("Admin dashboard UI tests")
class AdminUiTest {

    private AccountService service;
    private Account ahmed;
    private Account sara;
    private AdminDashboard admin;

    @BeforeEach
    void openAdminPage() {
        service = new AccountService();
        ahmed = new Account("ACC-1001", 1000, "Verified");
        sara = new Account("ACC-1002", 500, "Unverified");
        service.addAccount(ahmed);
        service.addAccount(sara);
        admin = new AdminDashboard(service);
        admin.addClient("Ahmed Ali", "ACC-1001");
        admin.addClient("Sara Hassan", "ACC-1002");
    }

    /** Opens an admin page that lists one account in the given state. */
    private AdminDashboard pageWithAccountIn(String state) {
        AccountService s = new AccountService();
        s.addAccount(new Account("ACC-3003", 100, state));
        AdminDashboard page = new AdminDashboard(s);
        page.addClient("Omar Adel", "ACC-3003");
        return page;
    }

    // ---------------------------------------------------------------
    // 1. Rendering of the table and the audit log
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("1. Rendering")
    class Rendering {

        @Test
        @DisplayName("AD01 Each row shows account number, owner name and status")
        void rowsShowClientData() {
            assertEquals("ACC-1001", admin.row("ACC-1001").accountNumberLabel.getText());
            assertEquals("Ahmed Ali", admin.row("ACC-1001").ownerNameLabel.getText());
            assertEquals("Verified", admin.row("ACC-1001").statusLabel.getText());
            assertEquals("ACC-1002", admin.row("ACC-1002").accountNumberLabel.getText());
            assertEquals("Sara Hassan", admin.row("ACC-1002").ownerNameLabel.getText());
            assertEquals("Unverified", admin.row("ACC-1002").statusLabel.getText());
        }

        @Test
        @DisplayName("AD02 Each row has the four action buttons")
        void rowHasFourButtons() {
            AdminDashboard.Row row = admin.row("ACC-1001");
            assertEquals("Verify", row.verifyButton.getText());
            assertEquals("Suspend", row.suspendButton.getText());
            assertEquals("Close", row.closeButton.getText());
            assertEquals("Appeal", row.appealButton.getText());
        }

        @Test
        @DisplayName("AD03 Audit log is empty on open and read-only")
        void auditLogOnOpen() {
            assertTrue(admin.auditLog.getText().isEmpty());
            assertFalse(admin.auditLog.isEditable());
        }

        @Test
        @DisplayName("AD04 Status colour: Green / Orange / Red")
        void statusColours() {
            Color green = new Color(0, 128, 0);
            Color orange = new Color(255, 140, 0);
            Color red = new Color(200, 0, 0);
            assertEquals(green, admin.row("ACC-1001").statusLabel.getForeground());
            admin.row("ACC-1001").suspendButton.doClick();
            assertEquals(orange, admin.row("ACC-1001").statusLabel.getForeground());
            admin.row("ACC-1001").closeButton.doClick();
            assertEquals(red, admin.row("ACC-1001").statusLabel.getForeground());
        }

        @Test
        @DisplayName("AD05 An unknown or repeated account cannot be listed")
        void invalidRowsRejected() {
            assertThrows(IllegalArgumentException.class, () -> admin.addClient("Nobody", "ACC-9999"));
            assertThrows(IllegalArgumentException.class, () -> admin.addClient("Ahmed Ali", "ACC-1001"));
        }
    }

    // ---------------------------------------------------------------
    // 2. State transition matrix
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("2. State transition matrix")
    class TransitionMatrix {

        @ParameterizedTest(name = "AD06 {0} -> verify={1}, suspend={2}, close={3}, appeal={4}")
        @CsvSource({
                "Unverified, true,  false, true,  false",
                "Verified,   false, true,  true,  false",
                "Suspended,  false, false, true,  true",
                "Closed,     false, false, false, false"
        })
        void onlyValidActionsEnabled(String state, boolean verify, boolean suspend,
                                     boolean close, boolean appeal) {
            AdminDashboard.Row row = pageWithAccountIn(state).row("ACC-3003");
            assertEquals(verify, row.verifyButton.isEnabled(), "Verify");
            assertEquals(suspend, row.suspendButton.isEnabled(), "Suspend");
            assertEquals(close, row.closeButton.isEnabled(), "Close");
            assertEquals(appeal, row.appealButton.isEnabled(), "Appeal");
        }

        @ParameterizedTest(name = "AD07 {0} + click {1} -> {2}")
        @CsvSource({
                "Unverified, Verify,  Verified",
                "Unverified, Close,   Closed",
                "Verified,   Suspend, Suspended",
                "Verified,   Close,   Closed",
                "Suspended,  Appeal,  Verified",
                "Suspended,  Close,   Closed"
        })
        void validClickChangesStatus(String from, String button, String to) {
            AdminDashboard.Row row = pageWithAccountIn(from).row("ACC-3003");
            switch (button) {
                case "Verify" -> row.verifyButton.doClick();
                case "Suspend" -> row.suspendButton.doClick();
                case "Close" -> row.closeButton.doClick();
                default -> row.appealButton.doClick();
            }
            assertEquals(to, row.statusLabel.getText());
        }

        @ParameterizedTest(name = "AD08 {0} + automated {1} -> blocked")
        @CsvSource({
                "Unverified, Violation",
                "Unverified, Appeal",
                "Verified,   Verify",
                "Verified,   Appeal",
                "Suspended,  Verify",
                "Suspended,  Violation",
                "Closed,     Verify",
                "Closed,     Violation",
                "Closed,     AdminAction",
                "Closed,     Appeal"
        })
        void illegalTriggerBlocked(String state, String trigger) {
            AdminDashboard page = pageWithAccountIn(state);
            assertFalse(page.applyTrigger("ACC-3003", trigger));
            assertEquals(state, page.row("ACC-3003").statusLabel.getText());
            assertTrue(page.auditLog.getText().contains(
                    "ACC-3003: BLOCKED " + trigger + " (account is " + state + ")"));
        }

        @Test
        @DisplayName("AD09 Clicking Appeal on a Closed account does nothing")
        void appealOnClosedDoesNothing() {
            AdminDashboard page = pageWithAccountIn("Closed");
            page.row("ACC-3003").appealButton.doClick();
            assertEquals("Closed", page.row("ACC-3003").statusLabel.getText());
            assertTrue(page.auditLog.getText().isEmpty());
        }

        @Test
        @DisplayName("AD10 Unknown trigger or unknown account is blocked")
        void unknownInputBlocked() {
            assertFalse(admin.applyTrigger("ACC-1001", "Reopen"));
            assertFalse(admin.applyTrigger("ACC-9999", "Verify"));
            assertEquals("Verified", ahmed.getStatus());
        }
    }

    // ---------------------------------------------------------------
    // 3. Real-time refresh
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("3. Real-time refresh")
    class RealTimeRefresh {

        private DashboardUiTest.ClientDashboard client;

        @BeforeEach
        void openClientDashboard() {
            client = new DashboardUiTest.ClientDashboard("Ahmed Ali", ahmed, new ClientController(service));
            admin.setStatusChangeListener(client::refresh);
        }

        @Test
        @DisplayName("AD11 Suspend updates the row and its buttons immediately")
        void suspendUpdatesRow() {
            AdminDashboard.Row row = admin.row("ACC-1001");
            row.suspendButton.doClick();
            assertEquals("Suspended", row.statusLabel.getText());
            assertFalse(row.suspendButton.isEnabled());
            assertTrue(row.appealButton.isEnabled());
        }

        @Test
        @DisplayName("AD12 Suspend locks Withdraw and Transfer on the client dashboard")
        void suspendLocksClientDashboard() {
            assertTrue(client.withdrawButton.isEnabled());
            admin.row("ACC-1001").suspendButton.doClick();
            assertEquals("Suspended", client.statusLabel.getText());
            assertFalse(client.withdrawButton.isEnabled());
            assertFalse(client.transferButton.isEnabled());
        }

        @Test
        @DisplayName("AD13 Appeal unlocks the client dashboard again")
        void appealUnlocksClientDashboard() {
            admin.row("ACC-1001").suspendButton.doClick();
            admin.row("ACC-1001").appealButton.doClick();
            assertTrue(client.withdrawButton.isEnabled());
            assertTrue(client.transferButton.isEnabled());
        }

        @Test
        @DisplayName("AD14 Close disables all client transaction buttons")
        void closeLocksClientDashboard() {
            admin.row("ACC-1001").closeButton.doClick();
            assertFalse(client.depositButton.isEnabled());
            assertFalse(client.withdrawButton.isEnabled());
            assertFalse(client.transferButton.isEnabled());
        }

        @Test
        @DisplayName("AD15 An action on one client does not change another client")
        void otherClientsNotAffected() {
            admin.row("ACC-1002").verifyButton.doClick();
            assertEquals("Verified", sara.getStatus());
            admin.row("ACC-1002").suspendButton.doClick();
            assertEquals("Suspended", admin.row("ACC-1002").statusLabel.getText());
            assertEquals("Verified", admin.row("ACC-1001").statusLabel.getText());
            assertTrue(client.withdrawButton.isEnabled());
        }
    }

    // ---------------------------------------------------------------
    // 4. Audit log
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("4. Audit log")
    class AuditLog {

        @Test
        @DisplayName("AD16 Every action is logged in order")
        void actionsLoggedInOrder() {
            admin.row("ACC-1001").suspendButton.doClick();
            admin.row("ACC-1001").appealButton.doClick();
            String[] lines = admin.auditLog.getText().split("\n");
            assertEquals(2, lines.length);
            assertTrue(lines[0].endsWith("ACC-1001: Verified -> Suspended (Violation)"), lines[0]);
            assertTrue(lines[1].endsWith("ACC-1001: Suspended -> Verified (Appeal)"), lines[1]);
        }
    }
}
