package Common;

// DataStore (shared)
// Holds the user who is logged in, so every screen can use it.
// Login sets it and Logout clears it. Nothing else is stored here;
// all other data comes from the database through the Models.
public class DataStore {

    // The user who is logged in (null if nobody is logged in)
    public static User currentUser;

    // Information of a logged in user
    public static class User {

        public final int id;
        public final String name;
        public final String email;
        public final String password;
        public final String role;

        public User(int id, String name, String email,
                    String password, String role) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.password = password;
            this.role = role;
        }
    }
}
