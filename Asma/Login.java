package Common;
import Asma.DataStore;
import Asma.NeighborhoodData;

import javax.swing.*;
import java.sql.*;

// Login screen: checks the email and password, then opens the Home screen
public class Login extends BaseScreen {

    public Login() {
        super("Login");
        NeighborhoodData.initializeSampleData();
        // ---------- Form ----------
        JPanel card = createCard("Login");

        JTextField emailField = createTextField("\\S{0,50}"); // No spaces, max 50
        addRow(card, 1, "Email:", emailField);

        JPasswordField passwordField = createPasswordField();
        addRow(card, 2, "Password:", passwordField);

        JButton loginButton = createButton("Login");
        JButton signupButton = createButton("Create Account");
        JButton exitButton = createLightButton("Exit");

        addButtons(card, 3, loginButton, signupButton);
        addButtons(card, 4, exitButton);

        contentPanel.add(card);

        // ---------- Login button ----------
        loginButton.addActionListener(e -> {

            // Removes old red borders
            setBorderColor(emailField, LEAF_GREEN);
            setBorderColor(passwordField, LEAF_GREEN);

            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            // Check 1: email is not empty
            if (email.isEmpty()) {
                fail(emailField, "Please enter your email.");
                return;
            }

            // Check 2: password is not empty
            if (password.isEmpty()) {
                fail(passwordField, "Please enter your password.");
                return;
            }

            // Check 3: verify email and password from database
            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    showError("Unable to connect to the database.");
                    return;
                }

                String sql = "SELECT id, name, Email, password, role "
                           + "FROM users WHERE Email = ? AND password = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, email);
                    ps.setString(2, password);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            // Get the logged-in user's information
                            DataStore.User user = new DataStore.User(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("Email"),
                                rs.getString("password"),
                                rs.getString("role")
                            );

                            // Remember who logged in
                            DataStore.currentUser = user;

                            // Open Home screen
                            new HomeScreen().setVisible(true);
                            dispose();

                        } else {
                            passwordField.setText("");
                            fail(passwordField, "Incorrect email or password.");
                        }
                    }
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
                showError("Unable to connect to the database.");
            }
        });

        // ---------- Create Account button ----------
        signupButton.addActionListener(e -> {
            new Signup().setVisible(true);
            dispose();
        });

        // ---------- Exit button ----------
        exitButton.addActionListener(e -> {
            if (confirm("Do you want to exit the application?")) {
                dispose();
            }
        });

        getRootPane().setDefaultButton(loginButton); // Enter key = Login
    }

    // Marks the wrong field in red and shows the error message
    private void fail(JComponent field, String message) {
        setBorderColor(field, ERROR_RED);
        showError(message);
        field.requestFocusInWindow();
    }

    // Runs this screen on its own
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}
