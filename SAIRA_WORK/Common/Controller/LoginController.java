
package Common.Controller;

import Asma.DataStore;
import Common.Model.LoginModel;

import java.sql.SQLException;

// Login Controller
public class LoginController {

    private LoginModel model;

    public LoginController() {
        model = new LoginModel();
    }

    // Stores the result of login
    public static class LoginResult {

        public final boolean success;
        public final String message;
        public final DataStore.User user;

        public LoginResult(
                boolean success,
                String message,
                DataStore.User user) {

            this.success = success;
            this.message = message;
            this.user = user;
        }
    }

    // Handles login authentication
    public LoginResult login(String email, String password) {

        try {

            // Ask Model to authenticate user
            DataStore.User user = model.authenticate(email, password);

            if (user != null) {

                return new LoginResult(
                        true,
                        "Login successful.",
                        user
                );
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
