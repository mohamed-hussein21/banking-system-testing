package com.bank.ui;

import com.bank.Account;
import com.bank.AccountService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Page 3: Admin Approval and Account Management (guidelines, section 2).
 *
 * Shows one table row per client (account number, owner name, status) with four
 * action buttons, and an audit log. Only the transitions of the guidelines state
 * matrix (section 3) are allowed:
 *   Unverified -> Verify, Close (AdminReject)
 *   Verified   -> Suspend, Close
 *   Suspended  -> Appeal, Close
 *   Closed     -> nothing (terminal state)
 *
 * The guard conditions (KYC documents, appeal fee) are not stored in Account, so the
 * admin is expected to check them before clicking.
 */
public class AdminDashboard extends JPanel {

    static final Color GREEN = new Color(0, 128, 0);
    static final Color ORANGE = new Color(255, 140, 0);
    static final Color RED = new Color(200, 0, 0);

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    /** The labels and buttons of one client in the table. */
    static class Row {
        final JLabel accountNumberLabel = new JLabel();
        final JLabel ownerNameLabel = new JLabel();
        final JLabel statusLabel = new JLabel();
        final JButton verifyButton = new JButton("Verify");
        final JButton suspendButton = new JButton("Suspend");
        final JButton closeButton = new JButton("Close");
        final JButton appealButton = new JButton("Appeal");
    }

    final JTextArea auditLog = new JTextArea(8, 60);

    private final AccountService accountService;
    private final JPanel table = new JPanel(new GridLayout(0, 7, 8, 6));
    private final Map<String, Row> rows = new LinkedHashMap<>();
    private Runnable statusChangeListener = () -> { };

    public AdminDashboard(AccountService accountService) {
        super(new BorderLayout(10, 10));
        this.accountService = accountService;

        for (String title : new String[]{"Account Number", "Owner Name", "Current Status",
                "", "", "", ""}) {
            table.add(new JLabel(title));
        }
        auditLog.setEditable(false);
        JScrollPane logPane = new JScrollPane(auditLog);
        logPane.setBorder(BorderFactory.createTitledBorder("Audit Log"));

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(table, BorderLayout.NORTH);
        add(logPane, BorderLayout.CENTER);
    }

    /** Adds a table row for an account that already exists in the AccountService. */
    public void addClient(String ownerName, String accountNumber) {
        if (accountService.findAccount(accountNumber) == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }
        if (rows.containsKey(accountNumber)) {
            throw new IllegalArgumentException("Account already listed: " + accountNumber);
        }
        Row row = new Row();
        row.accountNumberLabel.setText(accountNumber);
        row.ownerNameLabel.setText(ownerName);
        row.verifyButton.addActionListener(e -> applyTrigger(accountNumber, "Verify"));
        row.suspendButton.addActionListener(e -> applyTrigger(accountNumber, "Violation"));
        row.closeButton.addActionListener(e -> applyTrigger(accountNumber, "AdminAction"));
        row.appealButton.addActionListener(e -> applyTrigger(accountNumber, "Appeal"));

        table.add(row.accountNumberLabel);
        table.add(row.ownerNameLabel);
        table.add(row.statusLabel);
        table.add(row.verifyButton);
        table.add(row.suspendButton);
        table.add(row.closeButton);
        table.add(row.appealButton);
        rows.put(accountNumber, row);
        refresh();
    }

    /** Called after every status change, so an open client dashboard can refresh itself. */
    public void setStatusChangeListener(Runnable listener) {
        this.statusChangeListener = listener;
    }

    /**
     * Applies a trigger if the state diagram allows it. The check is repeated here and
     * not only on the buttons, so an automated call cannot run an illegal transition.
     */
    public boolean applyTrigger(String accountNumber, String trigger) {
        Account account = accountService.findAccount(accountNumber);
        if (account == null) {
            log(accountNumber + ": BLOCKED " + trigger + " (account not found)");
            return false;
        }
        String oldStatus = account.getStatus();
        if (!isAllowed(oldStatus, trigger)) {
            log(accountNumber + ": BLOCKED " + trigger + " (account is " + oldStatus + ")");
            refresh();
            return false;
        }
        account.updateStatus(trigger);
        log(accountNumber + ": " + oldStatus + " -> " + account.getStatus() + " (" + trigger + ")");
        refresh();
        statusChangeListener.run();
        return true;
    }

    /** Re-reads every account and updates the status labels and the buttons. */
    public void refresh() {
        rows.forEach((accountNumber, row) -> {
            String status = accountService.findAccount(accountNumber).getStatus();
            row.statusLabel.setText(status);
            row.statusLabel.setForeground(switch (status) {
                case "Verified" -> GREEN;
                case "Suspended" -> ORANGE;
                case "Closed" -> RED;
                default -> Color.GRAY;
            });
            row.verifyButton.setEnabled(isAllowed(status, "Verify"));
            row.suspendButton.setEnabled(isAllowed(status, "Violation"));
            row.closeButton.setEnabled(isAllowed(status, "AdminAction"));
            row.appealButton.setEnabled(isAllowed(status, "Appeal"));
        });
    }

    Row row(String accountNumber) {
        return rows.get(accountNumber);
    }

    private static boolean isAllowed(String status, String trigger) {
        return switch (trigger) {
            case "Verify" -> status.equals("Unverified");
            case "Violation" -> status.equals("Verified");
            case "Appeal" -> status.equals("Suspended");
            case "AdminAction" -> !status.equals("Closed");
            default -> false;
        };
    }

    private void log(String message) {
        auditLog.append("[" + LocalTime.now().format(TIME) + "] " + message + "\n");
    }

    /** Opens the page with sample data (for the demo and the report screenshots). */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AccountService service = new AccountService();
            service.addAccount(new Account("ACC-1001", 1000, "Unverified"));
            service.addAccount(new Account("ACC-1002", 2500, "Verified"));
            service.addAccount(new Account("ACC-1003", 300, "Suspended"));
            service.addAccount(new Account("ACC-1004", 0, "Closed"));

            AdminDashboard page = new AdminDashboard(service);
            page.addClient("Ahmed Ali", "ACC-1001");
            page.addClient("Sara Hassan", "ACC-1002");
            page.addClient("Omar Adel", "ACC-1003");
            page.addClient("Mona Samir", "ACC-1004");

            JFrame frame = new JFrame("Admin Dashboard");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(page);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
