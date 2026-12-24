package com.bank.ui;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.function.BiConsumer;

/**
 * Page 1: Login and role selection (guidelines, section 2).
 * On a valid login it calls onLogin with the role and the client ID,
 * so the caller can open the right dashboard.
 */
public class LoginPage extends JPanel {

    public static final String ROLE_CLIENT = "Client";
    public static final String ROLE_ADMIN = "Administrator";

    public final JTextField clientIdField = new JTextField(15);
    public final JPasswordField passwordField = new JPasswordField(15);
    public final JRadioButton clientRadio = new JRadioButton(ROLE_CLIENT);
    public final JRadioButton adminRadio = new JRadioButton(ROLE_ADMIN);
    public final ButtonGroup roleGroup = new ButtonGroup();
    public final JButton loginButton = new JButton("Login");
    public final JLabel messageLabel = new JLabel(" ");

    private final BiConsumer<String, String> onLogin;

    public LoginPage(BiConsumer<String, String> onLogin) {
        super(new BorderLayout(8, 12));
        this.onLogin = onLogin;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        roleGroup.add(clientRadio);
        roleGroup.add(adminRadio);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Client ID"));
        form.add(clientIdField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(clientRadio);
        form.add(adminRadio);
        form.add(new JLabel(""));
        form.add(loginButton);
        add(form, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> login());
    }

    private void login() {
        String clientId = clientIdField.getText();
        String error = validateInput(clientId, new String(passwordField.getPassword()));
        if (error != null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(error);
            return;
        }
        String role = clientRadio.isSelected() ? ROLE_CLIENT : ROLE_ADMIN;
        messageLabel.setForeground(new Color(0, 128, 0));
        messageLabel.setText("Login successful");
        onLogin.accept(role, clientId);
    }

    /** Returns the first error message, or null when the input is valid. */
    private String validateInput(String clientId, String password) {
        if (clientId.isBlank()) {
            return "Client ID cannot be blank.";
        }
        if (!clientId.matches("ACC-[0-9]{4}")) {
            return "Invalid format. Expected format: ACC-XXXX.";
        }
        if (password.length() < 4) {
            return "Password must be at least 4 characters long.";
        }
        if (password.length() > 8) {
            return "Password cannot exceed 8 characters.";
        }
        if (!password.matches("[A-Za-z0-9]+")) {
            return "Password must contain alphanumeric characters only.";
        }
        if (!clientRadio.isSelected() && !adminRadio.isSelected()) {
            return "Please select a user role.";
        }
        return null;
    }

    /** Opens the page on its own, for manual checks and screenshots. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Login");
            frame.add(new LoginPage((role, id) -> { }));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(420, 260);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
