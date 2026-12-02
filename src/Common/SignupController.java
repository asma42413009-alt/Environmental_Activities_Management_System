
package Common;

import java.sql.*;

public class SignupController {

    // Stores the result of signup
    public static class SignupResult {

        public final boolean success;
        public final String message;
        public final String field;
        public final int userId;

        public SignupResult(boolean success, String message,
                            String field, int userId) {

            this.success = success;
            this.message = message;
            this.field = field;
            this.userId = userId;
        }
    }

    // Validates inputs and creates the account in the database
    public SignupResult createAccount(
            String name,
            String fatherName,
            String email,
            String phone,
            String address,
            String gender,
            String password,
            String confirmPassword) {

        // ---------- Validation ----------

        if (name.length() < 3) {
            return new SignupResult(false,
                    "Name must have at least 3 letters.",
                    "name", 0);
        }

        if (fatherName.length() < 3) {
            return new SignupResult(false,
                    "Father Name must have at least 3 letters.",
                    "fatherName", 0);
        }

        if (!email.matches(
                "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}")) {

            return new SignupResult(false,
                    "Enter a valid email, for example name@gmail.com",
                    "email", 0);
        }

        if (!phone.matches("03[0-9]{9}")) {
            return new SignupResult(false,
                    "Phone number must have 11 digits and start with 03.",
                    "phone", 0);
        }

        if (address.length() < 10) {
            return new SignupResult(false,
                    "Address must have at least 10 characters.",
                    "address", 0);
        }

        if (gender.isEmpty()) {
            return new SignupResult(false,
                    "Please select your gender.",
                    "gender", 0);
        }

        if (!password.matches("(?=.*[A-Za-z])(?=.*[0-9])\\S{8,20}")) {
            return new SignupResult(false,
                    "Password must have 8 to 20 characters with a letter and a number.",
                    "password", 0);
        }

        if (!password.equals(confirmPassword)) {
            return new SignupResult(false,
                    "Passwords do not match.",
                    "confirmPassword", 0);
        }

        // ---------- Database Operations ----------

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return new SignupResult(false,
                        "Database connection failed.",
                        "", 0);
            }

            // Check whether email already exists
            String checkEmail =
                    "SELECT id FROM users WHERE Email = ?";

            try (PreparedStatement check =
                         con.prepareStatement(checkEmail)) {

                check.setString(1, email);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {
                        return new SignupResult(false,
                                "An account with this email already exists.",
                                "email", 0);
                    }
                }
            }

            // Insert new user
            String insertUser =
                    "INSERT INTO users (name, father_name, Email, phone, address, gender, password) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement statement =
                         con.prepareStatement(
                                 insertUser,
                                 Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, name);
                statement.setString(2, fatherName);
                statement.setString(3, email);
                statement.setString(4, phone);
                statement.setString(5, address);
                statement.setString(6, gender);
                statement.setString(7, password);

                int rows = statement.executeUpdate();

                if (rows > 0) {

                    // Retrieve automatically generated user ID
                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (keys.next()) {

                            int userId = keys.getInt(1);

                            return new SignupResult(true,
                                    "Account created successfully.",
                                    "", userId);
                        }
                    }

                    return new SignupResult(false,
                            "Account created, but User ID could not be retrieved.",
                            "", 0);
                }
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            return new SignupResult(false,
                    "Could not create account. Please try again.\n"
                    + ex.getMessage(),
                    "", 0);
        }

        return new SignupResult(false,
                "Account could not be created.",
                "", 0);
    }
}
