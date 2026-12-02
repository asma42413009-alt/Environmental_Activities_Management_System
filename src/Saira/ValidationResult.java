package Saira;
// ValidationResult is the answer a controller gives to a screen (view).
// It tells the screen two things: was the input correct, and if not,
// which field is wrong and which message should be shown to the user.
public class ValidationResult {

    public final boolean valid;   // true = everything is correct
    public final String field;    // name of the wrong field (null if valid)
    public final String message;  // message for the user (null if valid)

    // Private constructor: use ok() or error() to create a result
    private ValidationResult(boolean valid, String field, String message) {
        this.valid = valid;
        this.field = field;
        this.message = message;
    }

    // Returns a result that says "all inputs are correct"
    public static ValidationResult ok() {
        return new ValidationResult(true, null, null);
    }

    // Returns a result that says "this field is wrong, show this message"
    public static ValidationResult error(String field, String message) {
        return new ValidationResult(false, field, message);
    }
}
