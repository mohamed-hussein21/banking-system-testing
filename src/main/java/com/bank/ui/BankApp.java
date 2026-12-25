package com.bank.ui;

import com.bank.Account;
import com.bank.AccountService;
import com.bank.ClientController;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Starts the banking system: opens the login page (page 1), then the client
 * dashboard (page 2) or the admin dashboard (page 3), depending on the role.
 * All pages share the same accounts, so an admin action shows up immediately
 * on a client dashboard that is already open.
 */
public class BankApp {

    private final AccountService accountService = new AccountService();
    private final ClientController controller = new ClientController(accountService);
    private final AdminDashboard adminDashboard = new AdminDashboard(accountService);
    private final LoginPage loginPage = new LoginPage(this::openDashboard);

    private final Map<String, String> ownerNames = new LinkedHashMap<>();
    private final Map<String, ClientDashboard> clientDashboards = new LinkedHashMap<>();
    private final Map<String, JFrame> windows = new LinkedHashMap<>();

    public BankApp() {
        addClient("Ahmed Ali", new Account("ACC-1001", 1000, "Unverified"));
        addClient("Sara Hassan", new Account("ACC-1002", 2500, "Verified"));
        addClient("Omar Adel", new Account("ACC-1003", 300, "Suspended"));
        addClient("Mona Samir", new Account("ACC-1004", 0, "Closed"));
        adminDashboard.setStatusChangeListener(
                () -> clientDashboards.values().forEach(ClientDashboard::refresh));
    }

    private void addClient(String ownerName, Account account) {
        accountService.addAccount(account);
        ownerNames.put(account.getAccountNumber(), ownerName);
        adminDashboard.addClient(ownerName, account.getAccountNumber());
    }

    /** Called by the login page after a valid login. */
    private void openDashboard(String role, String clientId) {
        loginPage.passwordField.setText("");
        if (role.equals(LoginPage.ROLE_ADMIN)) {
            showWindow("Admin Dashboard", adminDashboard);
            return;
        }
        Account account = accountService.findAccount(clientId);
        if (account == null) {
            loginPage.messageLabel.setForeground(Color.RED);
            loginPage.messageLabel.setText("Account not found: " + clientId);
            return;
        }
        ClientDashboard dashboard = clientDashboards.computeIfAbsent(clientId,
                id -> new ClientDashboard(ownerNames.get(id), account, controller));
        dashboard.refresh();
        showWindow("Client Dashboard - " + clientId, dashboard);
    }

    /** Opens a page in its own window, or shows its window again if it was opened before. */
    private void showWindow(String title, JComponent page) {
        JFrame window = windows.computeIfAbsent(title, t -> {
            JFrame frame = new JFrame(t);
            frame.add(page);
            frame.pack();
            frame.setSize(Math.max(frame.getWidth(), 640), Math.max(frame.getHeight(), 320));
            frame.setLocationByPlatform(true);
            return frame;
        });
        window.setVisible(true);
        window.toFront();
    }

    private void start() {
        JFrame frame = new JFrame("Login");
        frame.add(loginPage);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 260);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankApp().start());
    }
}
