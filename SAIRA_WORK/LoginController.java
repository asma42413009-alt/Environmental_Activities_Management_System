// LoginController (Controller)
// Contains all validation and logic of the Login screen.
// The Login screen only shows the fields and buttons and asks this class what to do.
public class LoginController {

    // Names of the fields. The screen uses them to know which field to mark red.
    public static final String EMAIL = "email";
    public static final String PASSWORD = "password";

    // Typing rule: no spaces and at most 50 characters in the email field
    public static final String EMAIL_TYPING = "\\S{0,50}";

    // Checks the email and password. If both are correct, the user is logged in.
    public ValidationResult login(String email, String password) {

        // Check 1: email must not be empty
        if (email.trim().isEmpty()) {
            return ValidationResult.error(EMAIL, "Please enter your email.");
        }

        // Check 2: password must not be empty
        if (password.isEmpty()) {
            return ValidationResult.error(PASSWORD, "Please enter your password.");
        }

        // Check 3: the account must exist and the password must match
        DataStore.User user = DataStore.findByEmail(email.trim());
        if (user == null || !user.password.equals(password)) {
            return ValidationResult.error(PASSWORD, "Incorrect email or password.");
        }

        DataStore.currentUser = user; // Remembers who is logged in
        return ValidationResult.ok();
    }
}
