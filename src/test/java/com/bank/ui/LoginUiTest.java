package com.bank.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Section C - UI Testing of Page 1: Login and Role Selection (guidelines, section 2).
 *
 * Runs against the real LoginPage. On a valid login the page calls onLogin(role, clientId),
 * and the caller opens the dashboard of that role. On invalid input it does not call
 * onLogin and shows the error in messageLabel. JButton.doClick() plays the role of
 * Selenium's click().
 *
 * The guidelines give one format for the "Username / Client ID" field, so the same
 * ACC-XXXX rule is applied to both roles.
 */
@DisplayName("Login page UI tests")
class LoginUiTest {

    private LoginPage login;
    private int loginCount;       // how many times the page let the user in
    private String loggedInRole;
    private String loggedInId;

    @BeforeEach
    void openLoginPage() {
        loginCount = 0;
        loggedInRole = null;
        loggedInId = null;
        login = new LoginPage((role, id) -> {
            loginCount++;
            loggedInRole = role;
            loggedInId = id;
        });
    }

    /** Fills the form with valid data for a client; each test then changes one field. */
    private void fillValidClient() {
        login.clientIdField.setText("ACC-1001");
        login.passwordField.setText("pass1");
        login.clientRadio.setSelected(true);
    }

    private void assertLoginRejected(String message) {
        assertEquals(message, login.messageLabel.getText());
        assertEquals(0, loginCount, "login must be prevented");
    }

    private void assertLoggedIn(String role, String id) {
        assertEquals(1, loginCount, "onLogin must be called once");
        assertEquals(role, loggedInRole);
        assertEquals(id, loggedInId);
        assertEquals("Login successful", login.messageLabel.getText());
    }

    // ---------------------------------------------------------------
    // 1. Rendering
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("1. Rendering")
    class Rendering {

        @Test
        @DisplayName("LG01 Page opens empty, with no role selected and no error")
        void emptyOnOpen() {
            assertEquals("", login.clientIdField.getText());
            assertEquals(0, login.passwordField.getPassword().length);
            assertFalse(login.clientRadio.isSelected());
            assertFalse(login.adminRadio.isSelected());
            assertTrue(login.messageLabel.getText().isBlank());
            assertTrue(login.loginButton.isEnabled());
        }

        @Test
        @DisplayName("LG02 Password is masked")
        void passwordMasked() {
            assertTrue(login.passwordField.echoCharIsSet());
        }

        @Test
        @DisplayName("LG03 Only one role can be selected")
        void rolesAreExclusive() {
            login.clientRadio.doClick();
            login.adminRadio.doClick();
            assertFalse(login.clientRadio.isSelected());
            assertTrue(login.adminRadio.isSelected());
        }
    }

    // ---------------------------------------------------------------
    // 2. Client ID rules
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("2. Client ID")
    class ClientId {

        @ParameterizedTest(name = "LG04 blank ID \"{0}\"")
        @ValueSource(strings = {"", "   "})
        void blankId(String id) {
            fillValidClient();
            login.clientIdField.setText(id);
            login.loginButton.doClick();
            assertLoginRejected("Client ID cannot be blank.");
        }

        @ParameterizedTest(name = "LG05 invalid ID \"{0}\"")
        @ValueSource(strings = {
                "ACC-100",      // 3 digits
                "ACC-10011",    // 5 digits
                "ACC1001",      // no dash
                "acc-1001",     // wrong case
                "ABC-1001",     // wrong prefix
                "ACC-10A1",     // letter between the digits
                "1001"          // no prefix
        })
        void invalidFormat(String id) {
            fillValidClient();
            login.clientIdField.setText(id);
            login.loginButton.doClick();
            assertLoginRejected("Invalid format. Expected format: ACC-XXXX.");
        }
    }

    // ---------------------------------------------------------------
    // 3. Password rules
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("3. Password")
    class Password {

        @ParameterizedTest(name = "LG06 password \"{0}\" -> \"{1}\"")
        @CsvSource({
                "'',        Password must be at least 4 characters long.",
                "abc,       Password must be at least 4 characters long.",
                "abcd12345, Password cannot exceed 8 characters.",
                "pa@s1,     Password must contain alphanumeric characters only.",
                "'pa s1',   Password must contain alphanumeric characters only."
        })
        void invalidPassword(String password, String message) {
            fillValidClient();
            login.passwordField.setText(password);
            login.loginButton.doClick();
            assertLoginRejected(message);
        }

        @ParameterizedTest(name = "LG07 password \"{0}\" is accepted")
        @ValueSource(strings = {"1234", "abc1", "abcd1234"})   // 4 and 8 are the limits
        void validPassword(String password) {
            fillValidClient();
            login.passwordField.setText(password);
            login.loginButton.doClick();
            assertLoggedIn("Client", "ACC-1001");
        }
    }

    // ---------------------------------------------------------------
    // 4. Role selection and routing
    // ---------------------------------------------------------------
    @Nested
    @DisplayName("4. Role and routing")
    class RoleAndRouting {

        @Test
        @DisplayName("LG08 No role selected -> error")
        void noRole() {
            login.clientIdField.setText("ACC-1001");
            login.passwordField.setText("pass1");
            login.loginButton.doClick();
            assertLoginRejected("Please select a user role.");
        }

        @Test
        @DisplayName("LG09 Client logs in with the Client role")
        void clientRouting() {
            fillValidClient();
            login.loginButton.doClick();
            assertLoggedIn("Client", "ACC-1001");
        }

        @Test
        @DisplayName("LG10 Administrator logs in with the Administrator role")
        void adminRouting() {
            fillValidClient();
            login.adminRadio.setSelected(true);
            login.loginButton.doClick();
            assertLoggedIn("Administrator", "ACC-1001");
        }

        @Test
        @DisplayName("LG11 Submitting an empty form shows an error and prevents login")
        void emptyForm() {
            login.loginButton.doClick();
            assertFalse(login.messageLabel.getText().isBlank());
            assertEquals(0, loginCount);
        }

        @Test
        @DisplayName("LG12 The error is replaced after a valid login")
        void errorReplaced() {
            fillValidClient();
            login.clientIdField.setText("wrong");
            login.loginButton.doClick();
            login.clientIdField.setText("ACC-1001");
            login.loginButton.doClick();
            assertLoggedIn("Client", "ACC-1001");
        }
    }
}
