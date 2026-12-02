import javax.swing.*; // GUI components
import java.awt.*;    // Layouts

// Signup (View)
// Shows the Signup screen. All checks are done by SignupController.
public class Signup extends BaseScreen {

    // The controller that validates the input of this screen
    private final SignupController controller = new SignupController();

    // Input fields (declared here so that every method can use them)
    private final JTextField nameField = createTextField(SignupController.NAME_TYPING);
    private final JTextField fatherNameField = createTextField(SignupController.NAME_TYPING);
    private final JTextField emailField = createTextField(SignupController.EMAIL_TYPING);
    private final JTextField phoneField = createTextField(SignupController.PHONE_TYPING);
    private final JPasswordField passwordField = createPasswordField();
    private final JPasswordField confirmField = createPasswordField();
    private final JTextArea addressField = new JTextArea(3, 20);
    private final JScrollPane addressScroll = new JScrollPane(addressField);
    private final JRadioButton maleButton = new JRadioButton("Male");
    private final JRadioButton femaleButton = new JRadioButton("Female");
    private final ButtonGroup genderGroup = new ButtonGroup(); // Only one can be selected
    private final JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));

    public Signup() {
        super("Signup");

        // ---------- Address box ----------
        addressField.setFont(FIELD_FONT);
        addressField.setLineWrap(true);
        addressField.setWrapStyleWord(true);
        limitInput(addressField, SignupController.ADDRESS_TYPING);
        addressScroll.setPreferredSize(new Dimension(FIELD_SIZE.width, 60));
        addressScroll.setBorder(BorderFactory.createLineBorder(LEAF_GREEN));

        // ---------- Gender radio buttons ----------
        genderGroup.add(maleButton);
        genderGroup.add(femaleButton);
        genderPanel.setBackground(Color.WHITE);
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

        JLabel hint = new JLabel("Password: 8 to 20 characters with a letter and a number");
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

    // Sends the entered values to the controller. If all are correct, creates the account.
    private void submit() {
        resetBorders();

        // The controller checks every input
        ValidationResult result = controller.validate(
                nameField.getText(), fatherNameField.getText(), emailField.getText(),
                phoneField.getText(), addressField.getText(),
                genderGroup.getSelection() != null,
                new String(passwordField.getPassword()),
                new String(confirmField.getPassword()));

        if (!result.valid) {
            showProblem(result);
            return;
        }

        // Asks for confirmation, then asks the controller to create the account
        if (confirm("Do you want to create this account?")) {
            DataStore.User user = controller.createAccount(
                    nameField.getText(), emailField.getText(),
                    new String(passwordField.getPassword()));
            showSuccess("Account created for " + user.name + ". Your User ID is "
                    + user.id + ". Please log in.");
            openLogin();
        }
    }

    // Marks the wrong field in red, shows the message, and moves the cursor to the field
    private void showProblem(ValidationResult result) {
        JComponent box = null;   // Component whose border turns red
        JComponent focus = null; // Component that receives the cursor

        switch (result.field) {
            case SignupController.NAME -> { box = nameField; focus = nameField; }
            case SignupController.FATHER_NAME -> { box = fatherNameField; focus = fatherNameField; }
            case SignupController.EMAIL -> { box = emailField; focus = emailField; }
            case SignupController.PHONE -> { box = phoneField; focus = phoneField; }
            case SignupController.ADDRESS -> { box = addressScroll; focus = addressField; }
            case SignupController.GENDER -> { focus = maleButton; } // Radio buttons have no border
            case SignupController.PASSWORD -> { box = passwordField; focus = passwordField; }
            case SignupController.CONFIRM -> { box = confirmField; focus = confirmField; }
            default -> { }
        }

        if (box == addressScroll) {
            addressScroll.setBorder(BorderFactory.createLineBorder(ERROR_RED));
        } else if (box != null) {
            setBorderColor(box, ERROR_RED);
        }
        showError(result.message);
        if (focus != null) {
            focus.requestFocusInWindow();
        }
    }

    // Changes all borders back to green
    private void resetBorders() {
        for (JComponent field : new JComponent[]{nameField, fatherNameField, emailField,
                phoneField, passwordField, confirmField}) {
            setBorderColor(field, LEAF_GREEN);
        }
        addressScroll.setBorder(BorderFactory.createLineBorder(LEAF_GREEN));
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

    // Opens the Login screen and closes this one
    private void openLogin() {
        new Login().setVisible(true);
        dispose();
    }

    // Runs this screen on its own
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Signup().setVisible(true));
    }
}
