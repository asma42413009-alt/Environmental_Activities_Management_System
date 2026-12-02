
package Common;

import Asma.DataStore;
import java.sql.*;

public class LoginController {

    // Stores the result of login
    public static class LoginResult {

        public final boolean success;
        public final String message;
        public final DataStore.User user;

        public LoginResult(boolean success, String message,
                           DataStore.User user) {

            this.success = success;
            this.message = message;
            this.user = user;
        }
    }

    // Checks login details against the database
    public LoginResult login(String email, String password) {

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return new LoginResult(
                        false,
                        "Unable to connect to the database.",
                        null
                );
            }

            String sql = "SELECT id, name, Email, password, role "
                       + "FROM users WHERE Email = ? AND password = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        // Get user information from database
                        DataStore.User user = new DataStore.User(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("Email"),
                                rs.getString("password"),
                                rs.getString("role")
                        );

                        return new LoginResult(
                                true,
                                "Login successful.",
                                user
                        );
                    }
                }
            }

            return new LoginResult(
                    false,
                    "Incorrect email or password.",
                    null
            );

        } catch (SQLException ex) {

            ex.printStackTrace();

            return new LoginResult(
                    false,
                    "Unable to connect to the database.",
                    null
            );
        }
    }
}
