package com.bank.ui;

import com.bank.Account;
import com.bank.ClientController;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Locale;

/**
 * Page 2: Client Dashboard (guidelines, section 2).
 *
 * Shows the account summary, the transaction panel and the notification box.
 * Buttons by account status:
 *   Verified   -> all enabled
 *   Suspended  -> Deposit only
 *   Closed     -> all disabled
 *   Unverified -> all disabled
 * Invalid amounts show an inline error and are not submitted.
 */
public class ClientDashboard extends JPanel {

    private static final Color GREEN = new Color(0, 128, 0);
    private static final Color ORANGE = new Color(255, 140, 0);
    private static final Color RED = new Color(200, 0, 0);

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

    public ClientDashboard(String clientName, Account account, ClientController controller) {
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
    public void refresh() {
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
