// SignupController (Controller)
// Contains all validation and logic of the Signup screen.
public class SignupController {

    // Names of the fields. The screen uses them to know which field to mark red.
    public static final String NAME = "name";
    public static final String FATHER_NAME = "fatherName";
    public static final String EMAIL = "email";
    public static final String PHONE = "phone";
    public static final String ADDRESS = "address";
    public static final String GENDER = "gender";
    public static final String PASSWORD = "password";
    public static final String CONFIRM = "confirm";

    // Typing rules: the screen blocks every character that does not match
    public static final String NAME_TYPING = "[A-Za-z ]{0,50}";                // Letters and spaces
    public static final String EMAIL_TYPING = "\\S{0,50}";                     // No spaces
    public static final String PHONE_TYPING = "[0-9]{0,11}";                   // Digits, max 11
    public static final String ADDRESS_TYPING = "[A-Za-z0-9 ,./#\\-]{0,150}";  // Max 150 characters

    // Final rules, checked when the Submit button is clicked
    private static final String EMAIL_RULE =
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}";
    private static final String PHONE_RULE = "03[0-9]{9}";                     // 11 digits, starts with 03
    private static final String PASSWORD_RULE = "(?=.*[A-Za-z])(?=.*[0-9])\\S{8,20}"; // Letter + number

    // Checks all inputs one by one. Stops at the first mistake.
    public ValidationResult validate(String name, String fatherName, String email,
                                     String phone, String address, boolean genderSelected,
                                     String password, String confirmPassword) {

        if (name.trim().length() < 3) {
            return ValidationResult.error(NAME, "Name must have at least 3 letters.");
        }
        if (fatherName.trim().length() < 3) {
            return ValidationResult.error(FATHER_NAME, "Father Name must have at least 3 letters.");
        }
        if (!email.trim().matches(EMAIL_RULE)) {
            return ValidationResult.error(EMAIL, "Enter a valid email, for example name@gmail.com");
        }
        if (DataStore.findByEmail(email.trim()) != null) {
            return ValidationResult.error(EMAIL, "An account with this email already exists.");
        }
        if (!phone.trim().matches(PHONE_RULE)) {
            return ValidationResult.error(PHONE, "Phone number must have 11 digits and start with 03.");
        }
        if (address.trim().length() < 10) {
            return ValidationResult.error(ADDRESS, "Address must have at least 10 characters.");
        }
        if (!genderSelected) {
            return ValidationResult.error(GENDER, "Please select your gender.");
        }
        if (!password.matches(PASSWORD_RULE)) {
            return ValidationResult.error(PASSWORD,
                    "Password must have 8 to 20 characters with a letter and a number.");
        }
        if (!password.equals(confirmPassword)) {
            return ValidationResult.error(CONFIRM, "Passwords do not match.");
        }
        return ValidationResult.ok(); // Everything is correct
    }

    // Creates the account. Every new user becomes a Group Member.
    // Call this only after validate() returned ok.
    public DataStore.User createAccount(String name, String email, String password) {
        return DataStore.addMember(name.trim(), email.trim(), password);
    }
}
