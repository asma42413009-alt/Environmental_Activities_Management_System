import javax.swing.*; // GUI components

// Login (View)
// Shows the Login screen. It does NOT check anything itself:
// all checks are done by LoginController.
public class Login extends BaseScreen {

    // The controller that validates the input of this screen
    private final LoginController controller = new LoginController();

    private final JTextField emailField = createTextField(LoginController.EMAIL_TYPING);
    private final JPasswordField passwordField = createPasswordField();

    public Login() {
        super("Login");

        // ---------- Form ----------
        JPanel card = createCard("Login");
        addSubtitle(card, "Please enter your email and password");
        addRow(card, 1, "Email:", emailField);
        addRow(card, 2, "Password:", passwordField);

        JButton loginButton = createButton("Login");
        JButton signupButton = createButton("Create Account");
        JButton exitButton = createLightButton("Exit");
        addButtons(card, 3, loginButton, signupButton);
        addButtons(card, 4, exitButton);

        contentPanel.add(card);

        // ---------- Login button ----------
        loginButton.addActionListener(e -> {
            // Old red borders are removed first
            setBorderColor(emailField, LEAF_GREEN);
            setBorderColor(passwordField, LEAF_GREEN);

            // The controller checks the input
            ValidationResult result = controller.login(
                    emailField.getText(), new String(passwordField.getPassword()));

            if (result.valid) {
                new HomeScreen().setVisible(true); // Opens the Home screen
                dispose();                         // Closes the Login screen
            } else {
                // Shows the problem to the user
                JComponent wrongField = result.field.equals(LoginController.EMAIL)
                        ? emailField : passwordField;
                if (wrongField == passwordField) {
                    passwordField.setText(""); // Clears a wrong password
                }
                setBorderColor(wrongField, ERROR_RED);
                showError(result.message);
                wrongField.requestFocusInWindow();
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

    // Runs this screen on its own
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}
