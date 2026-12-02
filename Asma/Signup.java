package Common;
import Asma.DataStore;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

// Signup screen: creates a new Group Member account
public class Signup extends BaseScreen {

    // Input fields
    private final JTextField nameField = createTextField("[A-Za-z ]{0,50}");
    private final JTextField fatherNameField = createTextField("[A-Za-z ]{0,50}");
    private final JTextField emailField = createTextField("\\S{0,50}");
    private final JTextField phoneField = createTextField("[0-9]{0,11}");
    private final JPasswordField passwordField = createPasswordField();
    private final JPasswordField confirmField = createPasswordField();

    private final JTextArea addressField = new JTextArea(3, 20);
    private final JScrollPane addressScroll = new JScrollPane(addressField);

    private final JRadioButton maleButton = new JRadioButton("Male");
    private final JRadioButton femaleButton = new JRadioButton("Female");
    private final ButtonGroup genderGroup = new ButtonGroup();

    public Signup() {
        super("Signup");

        // ---------- Address box ----------
        addressField.setFont(FIELD_FONT);
        addressField.setLineWrap(true);
        addressField.setWrapStyleWord(true);
        limitInput(addressField, "[A-Za-z0-9 ,./#\\-]{0,150}");

        addressScroll.setPreferredSize(new Dimension(FIELD_SIZE.width, 60));
        addressScroll.setBorder(BorderFactory.createLineBorder(LEAF_GREEN));

        // ---------- Gender ----------
        genderGroup.add(maleButton);
        genderGroup.add(femaleButton);

        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        maleButton.setBackground(Color.WHITE);
        femaleButton.setBackground(Color.WHITE);

        genderPanel.add(maleButton);
        genderPanel.add(femaleButton);

        // ---------- Form ----------
        JPanel card = createCard("Create Account");

        addRow(card, 1, "Name:", nameField);
        addRow(card, 2, "Father Name:", fatherNameField);
        addRow(card, 3, "Email:", emailField);
        addRow(card, 4, "Phone (03XXXXXXXXX):", phoneField);
        addRow(card, 5, "Address:", addressScroll);
        addRow(card, 6, "Gender:", genderPanel);
        addRow(card, 7, "Password:", passwordField);
        addRow(card, 8, "Confirm Password:", confirmField);

        JLabel hint = new JLabel(
                "Password: 8 to 20 characters with a letter and a number");
        hint.setForeground(MEDIUM_GREEN);
        form(card).add(hint, position(1, 9));

        JButton submitButton = createButton("Submit");
        JButton clearButton = createLightButton("Clear");
        JButton backButton = createLightButton("Back to Login");

        addButtons(card, 10, submitButton, clearButton, backButton);

        contentPanel.add(card);

        // ---------- Button actions ----------
        submitButton.addActionListener(e -> submit());

        clearButton.addActionListener(e -> {
            if (confirm("Do you want to clear all fields?")) {
                clearForm();
            }
        });

        backButton.addActionListener(e -> {
            if (confirm("Go back to Login? Entered information will be lost.")) {
                openLogin();
            }
        });

        getRootPane().setDefaultButton(submitButton);
    }

    // Checks inputs and saves the account in the database
    private void submit() {

        resetBorders();

        String name = nameField.getText().trim();
        String fatherName = fatherNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmField.getPassword());

        String gender = "";

        if (maleButton.isSelected()) {
            gender = "Male";
        } else if (femaleButton.isSelected()) {
            gender = "Female";
        }

        // ---------- Validation ----------
        if (name.length() < 3) {
            fail(nameField, nameField,
                    "Name must have at least 3 letters.");

        } else if (fatherName.length() < 3) {
            fail(fatherNameField, fatherNameField,
                    "Father Name must have at least 3 letters.");

        } else if (!email.matches(
                "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}")) {
            fail(emailField, emailField,
                    "Enter a valid email, for example name@gmail.com");

        } else if (!phone.matches("03[0-9]{9}")) {
            fail(phoneField, phoneField,
                    "Phone number must have 11 digits and start with 03.");

        } else if (address.length() < 10) {
            fail(addressScroll, addressField,
                    "Address must have at least 10 characters.");

        } else if (genderGroup.getSelection() == null) {
            showError("Please select your gender.");

        } else if (!password.matches("(?=.*[A-Za-z])(?=.*[0-9])\\S{8,20}")) {
            fail(passwordField, passwordField,
                    "Password must have 8 to 20 characters with a letter and a number.");

        } else if (!password.equals(confirmPassword)) {
            fail(confirmField, confirmField,
                    "Passwords do not match.");

        } else if (confirm("Do you want to create this account?")) {

            // ---------- Database connection ----------
            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    showError("Database connection failed.");
                    return;
                }

                // Check whether email already exists
                String checkEmail = "SELECT id FROM users WHERE Email = ?";

                try (PreparedStatement check = con.prepareStatement(checkEmail)) {

                    check.setString(1, email);

                    try (ResultSet rs = check.executeQuery()) {

                        if (rs.next()) {
                            fail(emailField, emailField,
                                    "An account with this email already exists.");
                            return;
                        }
                    }
                }

                // Insert new user into database
                String insertUser =
                        "INSERT INTO users (name, father_name, Email, phone, address, gender, password) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement statement = con.prepareStatement(
                        insertUser, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, name);
                    statement.setString(2, fatherName);
                    statement.setString(3, email);
                    statement.setString(4, phone);
                    statement.setString(5, address);
                    statement.setString(6, gender);
                    statement.setString(7, password);

                    int rows = statement.executeUpdate();

                    if (rows > 0) {

                        // Get automatically generated user ID
                        try (ResultSet keys = statement.getGeneratedKeys()) {

                            if (keys.next()) {

                                int userId = keys.getInt(1);

                                // Add user to temporary application data
                                DataStore.User user = new DataStore.User(
                                        userId, name, email, password, "Group Member");

                                DataStore.users.add(user);

                                showSuccess("Account created for " + name
                                        + ". Your User ID is " + userId
                                        + ". Please log in.");

                                openLogin();

                            } else {
                                showError("Account created, but User ID could not be retrieved.");
                            }
                        }
                    }
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
                showError("Could not create account. Please try again.\n"
                        + ex.getMessage());
            }
        }
    }

    // Marks the wrong field in red
    private void fail(JComponent box, JComponent focus, String message) {
        setBorderColor(box, ERROR_RED);
        showError(message);
        focus.requestFocusInWindow();
    }

    // Changes borders back to green
    private void resetBorders() {
        for (JComponent field : new JComponent[]{
                nameField, fatherNameField, emailField,
                phoneField, passwordField, confirmField}) {

            setBorderColor(field, LEAF_GREEN);
        }

        addressScroll.setBorder(
                BorderFactory.createLineBorder(LEAF_GREEN));
    }

    // Empties all inputs
    private void clearForm() {
        nameField.setText("");
        fatherNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");
        passwordField.setText("");
        confirmField.setText("");

        genderGroup.clearSelection();

        resetBorders();
    }

    // Opens Login screen
    private void openLogin() {
        new Login().setVisible(true);
        dispose();
    }

    // Runs this screen on its own
    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new Signup().setVisible(true));
    }
}
