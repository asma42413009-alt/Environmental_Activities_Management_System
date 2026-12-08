
package Common.Model;

import Asma.DataStore;

import java.sql.*;

// Login Model
public class LoginModel {

    // Authenticate user using database
    public DataStore.User authenticate(
            String email,
            String password) throws SQLException {

        String sql = "SELECT id, name, Email, password, role "
                   + "FROM users WHERE Email = ? AND password = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        // Get user information
                        return new DataStore.User(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("Email"),
                                rs.getString("password"),
                                rs.getString("role")
                        );
                    }
                }
            }
        }

        // No matching user found
        return null;
    }
}
