
package Common;

import Asma.DataStore;
import Asma.NeighborhoodData;

import javax.swing.*;

// Login screen (View): displays the form and handles user interaction
public class Login extends BaseScreen {

    private LoginController controller;

    private JTextField emailField;
    private JPasswordField passwordField;

    public Login() {

        super("Login");

        // Create controller
        controller = new LoginController();

        // Initialize neighborhood data
        NeighborhoodData.initializeSampleData();

        // ---------- Form ----------
        JPanel card = createCard("Login");

        emailField = createTextField("\\S{0,50}");
        addRow(card, 1, "Email:", emailField);

        passwordField = createPasswordField();
        addRow(card, 2, "Password:", passwordField);

        // ---------- Buttons ----------
        JButton loginButton = createButton("Login");
        JButton signupButton = createButton("Create Account");
        JButton exitButton = createLightButton("Exit");

        addButtons(card, 3, loginButton, signupButton);
        addButtons(card, 4, exitButton);

        contentPanel.add(card);

        // ---------- Login Button ----------
        loginButton.addActionListener(e -> login());

        // ---------- Create Account Button ----------
        signupButton.addActionListener(e -> {
            new Signup().setVisible(true);
            dispose();
        });

        // ---------- Exit Button ----------
        exitButton.addActionListener(e -> {

            if (confirm("Do you want to exit the application?")) {
                dispose();
            }
        });

        // Enter key = Login
        getRootPane().setDefaultButton(loginButton);
    }

    // Handles login
    private void login() {

        // Remove old red borders
        setBorderColor(emailField, LEAF_GREEN);
        setBorderColor(passwordField, LEAF_GREEN);

        String email = emailField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        // Check empty email
        if (email.isEmpty()) {
            fail(emailField, "Please enter your email.");
            return;
        }

        // Check empty password
        if (password.isEmpty()) {
            fail(passwordField, "Please enter your password.");
            return;
        }

        // Send login details to controller
        LoginController.LoginResult result =
                controller.login(email, password);

        // Check login result
        if (result.success) {

            // Store currently logged-in user
            DataStore.currentUser = result.user;

            // Open Home screen
            new HomeScreen().setVisible(true);

            dispose();

        } else {

            // Clear password after unsuccessful login
            passwordField.setText("");

            fail(passwordField, result.message);
        }
    }

    // Marks the incorrect field in red
    private void fail(JComponent field, String message) {

        setBorderColor(field, ERROR_RED);

        showError(message);

        field.requestFocusInWindow();
    }

    // Runs this screen independently
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new Login().setVisible(true)
        );
    }
}
